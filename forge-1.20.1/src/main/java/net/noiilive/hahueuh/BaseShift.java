package net.noiilive.hahueuh;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.noiilive.hahueuh.network.AbilityCooldownPacket;
import net.noiilive.hahueuh.network.BaseShiftStatePacket;
import net.noiilive.hahueuh.network.GreedVariant;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.event.TickEvent;
import net.noiilive.hahueuh.network.ModNetworking;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BaseShift {
    private static final int SAFETY_NET_INTERVAL_TICKS = 20;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String PERSIST_FILE_NAME = "hahueuh_base_shift.json";
    private static final Type PERSIST_TYPE = new TypeToken<Set<String>>() {}.getType();

    private final Set<UUID> active = ConcurrentHashMap.newKeySet();
    private final Set<UUID> persistedActive = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> cooldownUntilTick = new ConcurrentHashMap<>();
    private MinecraftServer server;
    private Path persistFilePath;

    public boolean isActive(UUID uuid) {
        return active.contains(uuid);
    }

    public void toggle(ServerPlayer king) {
        if (server == null) return;
        UUID uuid = king.getUUID();

        if (active.contains(uuid)) {
            deactivate(king, true);
            return;
        }

        if (!HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().canUseGreed(uuid)
                || HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().getGreedVariant(uuid) != GreedVariant.CORLEONIS) {
            king.displayClientMessage(Component.translatable("hahueuh.message.no_greed_authority")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (HahUeuh.SECOND_SHIFT.isActive(uuid)) {
            king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_conflict")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        int remainingCooldown = PlayerExemptions.skipsCooldowns(king) ? 0 : cooldownRemainingTicks(uuid);
        if (remainingCooldown > 0) {
            int seconds = (int) Math.ceil(remainingCooldown / 20.0);
            king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_cooldown", seconds)
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        active.add(uuid);
        ModNetworking.sendToPlayer(king, new BaseShiftStatePacket(true));
        king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_activated")
                .withStyle(ChatFormatting.GOLD), true);

        for (LivingEntity ally : HahUeuh.ALLY_TRACKER.getLiveAllies(uuid)) {
            syncAlly(king, ally, true);
        }
    }

    private void deactivate(ServerPlayer king, boolean startCooldown) {
        UUID uuid = king.getUUID();
        if (!active.remove(uuid)) return;
        ModNetworking.sendToPlayer(king, new BaseShiftStatePacket(false));
        if (startCooldown) {
            startCooldown(king);
        }
        king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_deactivated")
                .withStyle(ChatFormatting.GOLD), true);
    }

    public void forceResetOnRollback(ServerPlayer king) {
        if (active.remove(king.getUUID())) {
            ModNetworking.sendToPlayer(king, new BaseShiftStatePacket(false));
        }
    }

    public Set<UUID> captureActive() {
        return new HashSet<>(active);
    }

    public void restoreActiveOnRollback(Set<UUID> activeAtSnapshot) {
        if (server == null) return;
        for (ServerPlayer king : server.getPlayerList().getPlayers()) {
            UUID uuid = king.getUUID();
            boolean want = activeAtSnapshot.contains(uuid);
            if (want == active.contains(uuid)) continue;
            if (want) {
                active.add(uuid);
                ModNetworking.sendToPlayer(king, new BaseShiftStatePacket(true));
            } else {
                active.remove(uuid);
                ModNetworking.sendToPlayer(king, new BaseShiftStatePacket(false));
            }
        }
        boolean changed = false;
        for (UUID uuid : activeAtSnapshot) {
            if (server.getPlayerList().getPlayer(uuid) == null) changed |= persistedActive.add(uuid);
        }
        if (changed) savePersisted();
    }

    private ServerPlayer findShieldingKing(UUID entityUuid) {
        if (server == null || active.isEmpty()) return null;
        for (UUID kingUuid : active) {
            if (!HahUeuh.ALLY_TRACKER.isAlly(kingUuid, entityUuid)) continue;
            ServerPlayer king = server.getPlayerList().getPlayer(kingUuid);
            if (king != null) return king;
        }
        return null;
    }

    @SubscribeEvent
    public void onAllyDamage(LivingDamageEvent event) {
        float amount = event.getAmount();
        if (amount <= 0f) return;
        LivingEntity ally = event.getEntity();
        ServerPlayer king = findShieldingKing(ally.getUUID());
        if (king == null || king == ally) return;

        event.setAmount(0f);
        king.hurt(king.damageSources().indirectMagic(king, king), amount);
        king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_received_damage",
                String.format("%.1f", amount), ally.getName().getString()).withStyle(ChatFormatting.RED), true);
    }

    @SubscribeEvent
    public void onAllyEffectApplicable(MobEffectEvent.Applicable event) {
        if (net.noiilive.hahueuh.snapshot.PlayerSnapshot.isRestoringEffects()) return;
        MobEffectInstance instance = event.getEffectInstance();
        if (instance == null || isBeneficial(instance)) return;
        LivingEntity ally = event.getEntity();
        ServerPlayer king = findShieldingKing(ally.getUUID());
        if (king == null || king == ally) return;

        event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        king.addEffect(new MobEffectInstance(instance));
        king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_received_effect",
                effectDisplayName(instance), ally.getName().getString()).withStyle(ChatFormatting.RED), true);
    }

    private static boolean isBeneficial(MobEffectInstance instance) {
        return instance.getEffect().getCategory() == MobEffectCategory.BENEFICIAL;
    }

    private static Component effectDisplayName(MobEffectInstance instance) {
        Component name = Component.translatable(instance.getEffect().getDescriptionId());
        return instance.getAmplifier() > 0 ? name.copy().append(" " + (instance.getAmplifier() + 1)) : name;
    }

    private void syncAlly(ServerPlayer king, LivingEntity ally, boolean announce) {
        float missing = ally.getMaxHealth() - ally.getHealth();
        if (missing > 0.01f) {
            ally.setHealth(ally.getMaxHealth());
            king.hurt(king.damageSources().indirectMagic(king, king), missing);
            if (announce) {
                king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_received_damage",
                        String.format("%.1f", missing), ally.getName().getString()).withStyle(ChatFormatting.RED), true);
            }
        }

        for (MobEffectInstance instance : new ArrayList<>(ally.getActiveEffects())) {
            if (isBeneficial(instance)) continue;
            ally.removeEffect(instance.getEffect());
            king.addEffect(new MobEffectInstance(instance));
            if (announce) {
                king.displayClientMessage(Component.translatable("hahueuh.message.base_shift_received_effect",
                        effectDisplayName(instance), ally.getName().getString()).withStyle(ChatFormatting.RED), true);
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (server == null || active.isEmpty()) return;
        if (server.getTickCount() % SAFETY_NET_INTERVAL_TICKS != 0) return;
        for (UUID uuid : new ArrayList<>(active)) {
            ServerPlayer king = server.getPlayerList().getPlayer(uuid);
            if (king == null) {
                active.remove(uuid);
                continue;
            }
            for (LivingEntity ally : HahUeuh.ALLY_TRACKER.getLiveAllies(uuid)) {
                syncAlly(king, ally, false);
            }
        }
    }

    private void startCooldown(ServerPlayer king) {
        if (server == null || PlayerExemptions.skipsCooldowns(king)) return;
        int cooldownSeconds = ConfigGreed.BASE_SHIFT_COOLDOWN_SECONDS.get();
        if (cooldownSeconds <= 0) return;
        cooldownUntilTick.put(king.getUUID(), worldTime() + HahUeuh.GREED_COMPAT.scaleCooldownTicks(king.getUUID(), cooldownSeconds * 20));
        ModNetworking.sendToPlayer(king,
                new AbilityCooldownPacket(HahUeuhAbilities.BASE_SHIFT_ABILITY, HahUeuh.GREED_COMPAT.scaleCooldownTicks(king.getUUID(), cooldownSeconds * 20)));
    }

    private long worldTime() {
        return server == null ? 0L : server.overworld().getGameTime();
    }

    private int cooldownRemainingTicks(UUID uuid) {
        Long until = cooldownUntilTick.get(uuid);
        if (until == null || server == null) return 0;
        return (int) Math.max(0L, until - worldTime());
    }

    public Map<UUID, Integer> captureCooldownRemaining() {
        Map<UUID, Integer> result = new HashMap<>();
        if (server == null) return result;
        long tick = worldTime();
        cooldownUntilTick.forEach((uuid, until) -> {
            int remaining = (int) (until - tick);
            if (remaining > 0) result.put(uuid, remaining);
        });
        return result;
    }

    public void restoreCooldownRemaining(Map<UUID, Integer> remainingByUuid) {
        if (server == null) return;
        cooldownUntilTick.clear();
        long tick = worldTime();
        remainingByUuid.forEach((uuid, remaining) -> cooldownUntilTick.put(uuid, tick + remaining));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            int remaining = remainingByUuid.getOrDefault(player.getUUID(), 0);
            ModNetworking.sendToPlayer(player, new AbilityCooldownPacket(HahUeuhAbilities.BASE_SHIFT_ABILITY, remaining));
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        this.server = event.getServer();
        this.persistFilePath = server.getWorldPath(LevelResource.ROOT).resolve(PERSIST_FILE_NAME);
        loadPersisted();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        active.clear();
        cooldownUntilTick.clear();
        this.server = null;
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer king)) return;
        UUID uuid = king.getUUID();
        if (active.remove(uuid)) {
            persistedActive.add(uuid);
            savePersisted();
        }
    }

    public void restoreOnLogin(ServerPlayer king) {
        if (server == null) return;
        UUID uuid = king.getUUID();
        if (!persistedActive.remove(uuid)) return;
        savePersisted();

        active.add(uuid);
        ModNetworking.sendToPlayer(king, new BaseShiftStatePacket(true));
    }

    public void reloadPersisted() {
        loadPersisted();
    }

    private void loadPersisted() {
        persistedActive.clear();
        if (persistFilePath == null || !Files.exists(persistFilePath)) return;
        try {
            Set<String> raw = GSON.fromJson(Files.readString(persistFilePath, StandardCharsets.UTF_8), PERSIST_TYPE);
            if (raw == null) return;
            for (String key : raw) {
                try {
                    persistedActive.add(UUID.fromString(key));
                } catch (IllegalArgumentException e) {
                    HahUeuh.LOGGER.warn("Ignoring malformed Base Shift persisted UUID '{}'", key);
                }
            }
        } catch (IOException e) {
            HahUeuh.LOGGER.error("Failed to load persisted Base Shift state from {}", persistFilePath, e);
        }
    }

    private void savePersisted() {
        if (persistFilePath == null) return;
        try {
            Set<String> raw = new HashSet<>();
            persistedActive.forEach(uuid -> raw.add(uuid.toString()));
            Files.createDirectories(persistFilePath.getParent());
            Files.writeString(persistFilePath, GSON.toJson(raw, PERSIST_TYPE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            HahUeuh.LOGGER.error("Failed to save persisted Base Shift state to {}", persistFilePath, e);
        }
    }

}
