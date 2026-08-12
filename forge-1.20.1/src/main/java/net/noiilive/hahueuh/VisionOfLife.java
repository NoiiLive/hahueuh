package net.noiilive.hahueuh;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.noiilive.hahueuh.network.AbilityCooldownPacket;
import net.noiilive.hahueuh.network.BoundVisionAbility;
import net.noiilive.hahueuh.network.GreedVariant;
import net.noiilive.hahueuh.network.VisionOfLifeGlowPacket;
import net.noiilive.hahueuh.network.VisionOfLifeStatePacket;
import net.noiilive.hahueuh.network.WitchFactorAuthority;
import net.noiilive.hahueuh.snapshot.PlayerAuthorityManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.eventbus.api.SubscribeEvent;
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

public final class VisionOfLife {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String PERSIST_FILE_NAME = "hahueuh_vision_of_life.json";
    private static final Type PERSIST_TYPE = new TypeToken<Set<String>>() {}.getType();

    private static final int SCAN_INTERVAL_TICKS = 10;
    private static final double SCAN_RADIUS = 64.0;

    private final Set<UUID> active = ConcurrentHashMap.newKeySet();
    private final Set<UUID> activatedViaBookOfWisdom = ConcurrentHashMap.newKeySet();
    private final Set<UUID> persistedActive = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> cooldownUntilTick = new ConcurrentHashMap<>();
    private final Map<UUID, VisionOfLifeGlowPacket> lastSentGlow = new ConcurrentHashMap<>();
    private MinecraftServer server;
    private Path persistFilePath;

    public boolean isActive(UUID uuid) {
        return active.contains(uuid);
    }

    public void toggle(ServerPlayer player) {
        if (server == null) return;
        UUID uuid = player.getUUID();

        if (active.contains(uuid)) {
            deactivate(player, true);
            return;
        }

        if (!HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().canUseGreed(uuid)
                || HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().getGreedVariant(uuid) != GreedVariant.ECHIDNA) {
            player.displayClientMessage(Component.translatable("hahueuh.message.no_greed_authority")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (!HahUeuh.BOOK_OF_WISDOM.isHoldingCredentialFor(player, BoundVisionAbility.VISION_OF_LIFE)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.echidna_needs_book")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        int remainingCooldown = PlayerExemptions.skipsCooldowns(player) ? 0 : cooldownRemainingTicks(uuid);
        if (remainingCooldown > 0) {
            int seconds = (int) Math.ceil(remainingCooldown / 20.0);
            player.displayClientMessage(Component.translatable("hahueuh.message.vision_of_life_cooldown", seconds)
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        active.add(uuid);
        ModNetworking.sendToPlayer(player, new VisionOfLifeStatePacket(true));
        HahUeuh.FOOTPRINT_TRACKER.syncNow(player);
        player.level().playSound(null, player.blockPosition(), ModSounds.VISION_OF_LIFE.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        player.displayClientMessage(Component.translatable("hahueuh.message.vision_of_life_activated")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    public void toggleViaBookOfWisdom(ServerPlayer player) {
        if (server == null) return;
        UUID uuid = player.getUUID();

        if (active.contains(uuid)) {
            deactivate(player, true);
            return;
        }

        active.add(uuid);
        activatedViaBookOfWisdom.add(uuid);
        ModNetworking.sendToPlayer(player, new VisionOfLifeStatePacket(true));
        HahUeuh.FOOTPRINT_TRACKER.syncNow(player);
        player.level().playSound(null, player.blockPosition(), ModSounds.VISION_OF_LIFE.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        player.displayClientMessage(Component.translatable("hahueuh.message.vision_of_life_activated")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    private void deactivate(ServerPlayer player, boolean startCooldown) {
        deactivate(player, startCooldown, "hahueuh.message.vision_of_life_deactivated", ChatFormatting.LIGHT_PURPLE);
    }

    private void deactivateForLostBook(ServerPlayer player) {
        String messageKey = activatedViaBookOfWisdom.contains(player.getUUID())
                ? "hahueuh.message.book_of_wisdom_lost" : "hahueuh.message.echidna_lost_book";
        deactivate(player, true, messageKey, ChatFormatting.RED);
    }

    private void deactivate(ServerPlayer player, boolean startCooldown, String messageKey, ChatFormatting messageColor) {
        UUID uuid = player.getUUID();
        if (!active.remove(uuid)) return;
        boolean viaBook = activatedViaBookOfWisdom.remove(uuid);
        ModNetworking.sendToPlayer(player, new VisionOfLifeStatePacket(false));
        if (startCooldown) {
            if (viaBook) {
                HahUeuh.BOOK_OF_WISDOM_COPY.startCooldownForWielder(player, BoundVisionAbility.VISION_OF_LIFE);
            } else {
                startCooldown(player);
            }
        }
        lastSentGlow.remove(uuid);
        ModNetworking.sendToPlayer(player, new VisionOfLifeGlowPacket(List.of(), List.of(), List.of(), List.of(), List.of(), List.of()));
        HahUeuh.FOOTPRINT_TRACKER.clearFor(player);
        player.level().playSound(null, player.blockPosition(), ModSounds.MEMORIES_TOGGLE_OFF.get(),
                net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.0f);
        player.displayClientMessage(Component.translatable(messageKey).withStyle(messageColor), true);
    }

    public void forceResetOnRollback(ServerPlayer player) {
        if (active.remove(player.getUUID())) {
            ModNetworking.sendToPlayer(player, new VisionOfLifeStatePacket(false));
        }
        activatedViaBookOfWisdom.remove(player.getUUID());
        lastSentGlow.remove(player.getUUID());
        HahUeuh.FOOTPRINT_TRACKER.clearFor(player);
    }

    public Set<UUID> captureActive() {
        return new HashSet<>(active);
    }

    public void restoreActiveOnRollback(Set<UUID> activeAtSnapshot) {
        if (server == null) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            boolean want = activeAtSnapshot.contains(uuid);
            if (want == active.contains(uuid)) continue;
            if (want) {
                active.add(uuid);
                HahUeuh.FOOTPRINT_TRACKER.syncNow(player);
                ModNetworking.sendToPlayer(player, new VisionOfLifeStatePacket(true));
            } else {
                active.remove(uuid);
                activatedViaBookOfWisdom.remove(uuid);
                lastSentGlow.remove(uuid);
                ModNetworking.sendToPlayer(player, new VisionOfLifeStatePacket(false));
                ModNetworking.sendToPlayer(player, new VisionOfLifeGlowPacket(List.of(), List.of(), List.of(), List.of(), List.of(), List.of()));
                HahUeuh.FOOTPRINT_TRACKER.clearFor(player);
            }
        }
        boolean changed = false;
        for (UUID uuid : activeAtSnapshot) {
            if (server.getPlayerList().getPlayer(uuid) == null) changed |= persistedActive.add(uuid);
        }
        if (changed) savePersisted();
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (server == null || active.isEmpty()) return;

        boolean scanTick = server.getTickCount() % SCAN_INTERVAL_TICKS == 0;
        for (UUID uuid : new ArrayList<>(active)) {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player == null) continue;

            if (!HahUeuh.BOOK_OF_WISDOM.isHoldingCredentialFor(player, BoundVisionAbility.VISION_OF_LIFE)) {
                deactivateForLostBook(player);
                continue;
            }

            if (scanTick) {
                scanNearby(player);
            }
        }
    }

    private void scanNearby(ServerPlayer player) {
        AABB box = player.getBoundingBox().inflate(SCAN_RADIUS);
        List<LivingEntity> nearby = player.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e.isAlive() && e != player);

        List<Integer> hostile = new ArrayList<>();
        List<Integer> passive = new ArrayList<>();
        List<Integer> players = new ArrayList<>();
        List<Integer> witchFactor = new ArrayList<>();
        List<Integer> mana = new ArrayList<>();
        List<Integer> protection = new ArrayList<>();
        for (LivingEntity e : nearby) {
            if (holdsWitchFactor(e)) {
                witchFactor.add(e.getId());
            } else if (holdsProtection(e)) {
                protection.add(e.getId());
            } else if (isManaBearer(e)) {
                mana.add(e.getId());
            } else if (e instanceof Player) {
                players.add(e.getId());
            } else if (e instanceof Enemy) {
                hostile.add(e.getId());
            } else {
                passive.add(e.getId());
            }
        }

        VisionOfLifeGlowPacket payload = new VisionOfLifeGlowPacket(hostile, passive, players, witchFactor, mana, protection);
        sendManaReadings(player, nearby);
        if (payload.equals(lastSentGlow.get(player.getUUID()))) return;
        lastSentGlow.put(player.getUUID(), payload);
        ModNetworking.sendToPlayer(player, payload);
    }

    private void sendManaReadings(ServerPlayer viewer, List<LivingEntity> nearby) {
        List<Integer> ids = new ArrayList<>();
        List<Integer> current = new ArrayList<>();
        List<Integer> max = new ArrayList<>();
        for (LivingEntity e : nearby) {
            if (e instanceof Player p) {
                ids.add(p.getId());
                current.add(net.noiilive.hahueuh.capability.PlayerData.get(p).getManaCurrent());
                max.add(BookOfLifeStats.maxMana(net.noiilive.hahueuh.capability.PlayerData.get(p)));
            } else if (e instanceof net.minecraft.world.entity.Mob mob && MobMagic.isMagicUser(mob)) {
                ids.add(mob.getId());
                current.add(MobMagic.mana(mob));
                max.add(MobMagic.capacity(mob));
            }
        }
        ModNetworking.sendToPlayer(viewer,
                new net.noiilive.hahueuh.network.VisionOfLifeManaPacket(ids, current, max));
    }

    static boolean holdsProtection(LivingEntity e) {
        return !DivineProtections.heldBy(e).isEmpty();
    }

    static boolean isManaBearer(LivingEntity e) {
        if (e instanceof net.minecraft.world.entity.Mob mob && MobMagic.isMagicUser(mob)) return true;
        if (!(e instanceof Player p)) return false;
        net.noiilive.hahueuh.network.GateStatus status =
                net.noiilive.hahueuh.MagicGate.statusOf(net.noiilive.hahueuh.capability.PlayerData.get(p));
        return status == net.noiilive.hahueuh.network.GateStatus.OPEN
                || status == net.noiilive.hahueuh.network.GateStatus.DAMAGED
                || status == net.noiilive.hahueuh.network.GateStatus.DEFECTIVE;
    }

    static boolean holdsWitchFactor(LivingEntity e) {
        if (e instanceof WitchFactorEntity) return true;
        if (e instanceof Player p) {
            PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
            return am.hasWitchFactorSloth(p.getUUID()) || am.hasWitchFactorGreed(p.getUUID());
        }
        return MobWitchFactor.authorityOf(e) != WitchFactorAuthority.NONE;
    }

    private void startCooldown(ServerPlayer player) {
        if (server == null || PlayerExemptions.skipsCooldowns(player)) return;
        int cooldownSeconds = ConfigGreed.VISION_OF_LIFE_COOLDOWN_SECONDS.get();
        if (cooldownSeconds <= 0) return;
        cooldownUntilTick.put(player.getUUID(), server.getTickCount() + HahUeuh.GREED_COMPAT.scaleCooldownTicks(player.getUUID(), cooldownSeconds * 20));
        ModNetworking.sendToPlayer(player,
                new AbilityCooldownPacket(HahUeuhAbilities.VISION_OF_LIFE_ABILITY, HahUeuh.GREED_COMPAT.scaleCooldownTicks(player.getUUID(), cooldownSeconds * 20)));
    }

    private int cooldownRemainingTicks(UUID uuid) {
        Integer until = cooldownUntilTick.get(uuid);
        if (until == null || server == null) return 0;
        return Math.max(0, until - server.getTickCount());
    }

    public Map<UUID, Integer> captureCooldownRemaining() {
        Map<UUID, Integer> result = new HashMap<>();
        if (server == null) return result;
        int tick = server.getTickCount();
        cooldownUntilTick.forEach((uuid, until) -> {
            int remaining = until - tick;
            if (remaining > 0) result.put(uuid, remaining);
        });
        return result;
    }

    public void restoreCooldownRemaining(Map<UUID, Integer> remainingByUuid) {
        if (server == null) return;
        cooldownUntilTick.clear();
        int tick = server.getTickCount();
        remainingByUuid.forEach((uuid, remaining) -> cooldownUntilTick.put(uuid, tick + remaining));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            int remaining = remainingByUuid.getOrDefault(player.getUUID(), 0);
            ModNetworking.sendToPlayer(player, new AbilityCooldownPacket(HahUeuhAbilities.VISION_OF_LIFE_ABILITY, remaining));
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
        activatedViaBookOfWisdom.clear();
        cooldownUntilTick.clear();
        lastSentGlow.clear();
        this.server = null;
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        UUID uuid = player.getUUID();
        if (active.remove(uuid)) {
            persistedActive.add(uuid);
            savePersisted();
        }
        lastSentGlow.remove(uuid);
    }

    public void restoreOnLogin(ServerPlayer player) {
        if (server == null) return;
        UUID uuid = player.getUUID();
        if (!persistedActive.remove(uuid)) return;
        savePersisted();

        active.add(uuid);
        ModNetworking.sendToPlayer(player, new VisionOfLifeStatePacket(true));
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
                    HahUeuh.LOGGER.warn("Ignoring malformed Vision of Life persisted UUID '{}'", key);
                }
            }
        } catch (IOException e) {
            HahUeuh.LOGGER.error("Failed to load persisted Vision of Life state from {}", persistFilePath, e);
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
            HahUeuh.LOGGER.error("Failed to save persisted Vision of Life state to {}", persistFilePath, e);
        }
    }
}
