package net.noiilive.hahueuh;

import net.noiilive.hahueuh.network.AbilityCooldownPayload;
import net.noiilive.hahueuh.network.LionsHeartStatePayload;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class LionsHeart {
    private static final int WARNING_LEAD_TICKS = 20;
    private static final int BURNOUT_DAMAGE_INTERVAL_TICKS = 5;
    private static final float BURNOUT_DAMAGE_MIN = 4f;
    private static final float BURNOUT_DAMAGE_MAX = 20f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String PERSIST_FILE_NAME = "hahueuh_lions_heart.json";
    private static final Type PERSIST_TYPE = new TypeToken<Map<String, PersistedActivation>>() {}.getType();

    private record ActivationState(int startTick, int durationTicks) {}
    private record PersistedActivation(int durationTicks, int elapsedTicks) {}
    private record FrozenBody(int food, float saturation, float exhaustion, int air, int fire, int frozen) {}

    private final Map<UUID, FrozenBody> frozenBodies = new ConcurrentHashMap<>();
    private final Map<UUID, java.util.List<net.minecraft.world.effect.MobEffectInstance>> frozenEffects = new ConcurrentHashMap<>();
    private final Map<UUID, ActivationState> activations = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> cooldownUntilTick = new ConcurrentHashMap<>();
    private final Set<UUID> burnoutInProgress = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> dangerAnchorTick = new ConcurrentHashMap<>();
    private final Map<UUID, PersistedActivation> persistedActivations = new ConcurrentHashMap<>();
    private MinecraftServer server;
    private Path persistFilePath;

    public boolean isActive(UUID uuid) {
        return activations.containsKey(uuid);
    }

    public boolean isFrozen(Entity entity) {
        return entity != null && activations.containsKey(entity.getUUID());
    }

    public boolean isActiveOrPersisted(UUID uuid) {
        return activations.containsKey(uuid) || persistedActivations.containsKey(uuid);
    }

    public boolean isOnCooldown(UUID uuid) {
        return cooldownRemainingTicks(uuid) > 0;
    }

    public boolean isStraining(UUID uuid) {
        return dangerAnchorTick.containsKey(uuid);
    }

    private static int rollDurationTicks() {
        int min = ConfigGreed.LIONS_HEART_DURATION_MIN_SECONDS.getAsInt();
        int max = ConfigGreed.LIONS_HEART_DURATION_MAX_SECONDS.getAsInt();
        if (max < min) max = min;
        int seconds = min == max ? min : ThreadLocalRandom.current().nextInt(min, max + 1);
        return seconds * 20;
    }

    public Map<UUID, int[]> captureActive() {
        Map<UUID, int[]> result = new HashMap<>();
        if (server == null) return result;
        int now = server.getTickCount();
        activations.forEach((uuid, state) -> result.put(uuid, new int[]{state.durationTicks(), now - state.startTick()}));
        return result;
    }

    public void restoreActiveOnRollback(Map<UUID, int[]> activeAtSnapshot) {
        if (server == null) return;
        int now = server.getTickCount();
        for (UUID uuid : new ArrayList<>(activations.keySet())) {
            if (activeAtSnapshot.containsKey(uuid)) continue;
            activations.remove(uuid);
            burnoutInProgress.remove(uuid);
            dangerAnchorTick.remove(uuid);
            frozenBodies.remove(uuid);
            frozenEffects.remove(uuid);
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player != null) PacketDistributor.sendToPlayer(player, new LionsHeartStatePayload(false));
        }
        activeAtSnapshot.forEach((uuid, durationElapsed) -> {
            int duration = durationElapsed[0];
            int elapsed = durationElapsed[1];
            activations.put(uuid, new ActivationState(now - elapsed, duration));
            burnoutInProgress.remove(uuid);
            dangerAnchorTick.remove(uuid);
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player != null && !frozenBodies.containsKey(uuid)) freezeBody(player);
            if (player != null) PacketDistributor.sendToPlayer(player, new LionsHeartStatePayload(true));
        });
    }

    public void toggle(ServerPlayer player) {
        if (server == null) return;
        UUID uuid = player.getUUID();

        if (isActive(uuid)) {
            deactivate(player, "hahueuh.message.lions_heart_deactivated");
            return;
        }

        if (!HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().canUseGreed(uuid)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.no_greed_authority")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        int remainingCooldown = PlayerExemptions.skipsCooldowns(player) ? 0 : cooldownRemainingTicks(uuid);
        if (remainingCooldown > 0) {
            int seconds = (int) Math.ceil(remainingCooldown / 20.0);
            player.displayClientMessage(Component.translatable("hahueuh.message.lions_heart_cooldown", seconds)
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        activate(player);
    }

    private void freezeBody(ServerPlayer player) {
        net.minecraft.world.food.FoodData food = player.getFoodData();
        frozenBodies.put(player.getUUID(), new FrozenBody(food.getFoodLevel(), food.getSaturationLevel(),
                food.getExhaustionLevel(), player.getAirSupply(),
                player.getRemainingFireTicks(), player.getTicksFrozen()));
    }

    private void freezeEffects(LivingEntity entity) {
        java.util.List<net.minecraft.world.effect.MobEffectInstance> saved = new ArrayList<>();
        for (net.minecraft.world.effect.MobEffectInstance instance : entity.getActiveEffects()) {
            saved.add(new net.minecraft.world.effect.MobEffectInstance(instance));
        }
        frozenEffects.remove(entity.getUUID());
        if (!saved.isEmpty()) frozenEffects.put(entity.getUUID(), saved);
        entity.removeAllEffects();
    }

    private void thawEffects(LivingEntity entity) {
        java.util.List<net.minecraft.world.effect.MobEffectInstance> saved = frozenEffects.remove(entity.getUUID());
        if (saved == null) return;
        for (net.minecraft.world.effect.MobEffectInstance instance : saved) {
            entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(instance));
        }
    }

    private void activate(ServerPlayer player) {
        activations.put(player.getUUID(), new ActivationState(server.getTickCount(), rollDurationTicks()));
        freezeBody(player);
        freezeEffects(player);
        PacketDistributor.sendToPlayer(player, new LionsHeartStatePayload(true));
        player.level().playSound(null, player, ModSounds.LIONSHEART_ACTIVATE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        player.displayClientMessage(Component.translatable("hahueuh.message.lions_heart_activated")
                .withStyle(ChatFormatting.GOLD), true);
    }

    private void deactivate(ServerPlayer player, String messageKey) {
        UUID uuid = player.getUUID();
        activations.remove(uuid);
        dangerAnchorTick.remove(uuid);
        frozenBodies.remove(uuid);
        thawEffects(player);
        PacketDistributor.sendToPlayer(player, new LionsHeartStatePayload(false));
        player.level().playSound(null, player, ModSounds.LIONSHEART_DEACTIVATE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);

        if (!PlayerExemptions.skipsCooldowns(player)) {
            int cooldownSeconds = ConfigGreed.LIONS_HEART_COOLDOWN_SECONDS.getAsInt();
            if (cooldownSeconds > 0) {
                cooldownUntilTick.put(uuid, server.getTickCount() + HahUeuh.GREED_COMPAT.scaleCooldownTicks(uuid, cooldownSeconds * 20));
                PacketDistributor.sendToPlayer(player,
                        new AbilityCooldownPayload(HahUeuhAbilities.LIONS_HEART_ABILITY, HahUeuh.GREED_COMPAT.scaleCooldownTicks(uuid, cooldownSeconds * 20)));
            }
        }

        player.displayClientMessage(Component.translatable(messageKey).withStyle(ChatFormatting.GOLD), true);
    }

    public void activateMob(Mob mob) {
        if (server == null) return;
        activations.put(mob.getUUID(), new ActivationState(server.getTickCount(), rollDurationTicks()));
        freezeEffects(mob);
        mob.level().playSound(null, mob, ModSounds.LIONSHEART_ACTIVATE.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
    }

    private void deactivateMob(Mob mob) {
        UUID uuid = mob.getUUID();
        activations.remove(uuid);
        dangerAnchorTick.remove(uuid);
        thawEffects(mob);
        mob.level().playSound(null, mob, ModSounds.LIONSHEART_DEACTIVATE.get(), SoundSource.HOSTILE, 1.0f, 1.0f);

        int cooldownSeconds = ConfigGreed.LIONS_HEART_COOLDOWN_SECONDS.getAsInt();
        if (cooldownSeconds > 0) {
            cooldownUntilTick.put(uuid, server.getTickCount() + HahUeuh.GREED_COMPAT.scaleCooldownTicks(uuid, cooldownSeconds * 20));
        }
    }

    private Entity findEntityAnywhere(UUID id) {
        if (server == null) return null;
        for (ServerLevel level : server.getAllLevels()) {
            Entity e = level.getEntity(id);
            if (e != null) return e;
        }
        return null;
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
            PacketDistributor.sendToPlayer(player, new AbilityCooldownPayload(HahUeuhAbilities.LIONS_HEART_ABILITY, remaining));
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
        activations.clear();
        cooldownUntilTick.clear();
        burnoutInProgress.clear();
        dangerAnchorTick.clear();
        frozenBodies.clear();
        frozenEffects.clear();
        this.server = null;
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || server == null) return;
        UUID uuid = player.getUUID();
        ActivationState state = activations.remove(uuid);
        dangerAnchorTick.remove(uuid);
        burnoutInProgress.remove(uuid);
        frozenBodies.remove(uuid);
        thawEffects(player);
        if (state == null) return;

        int elapsed = server.getTickCount() - state.startTick();
        persistedActivations.put(uuid, new PersistedActivation(state.durationTicks(), elapsed));
        savePersisted();
    }

    public void restoreOnLogin(ServerPlayer player) {
        if (server == null) return;
        UUID uuid = player.getUUID();
        PersistedActivation persisted = persistedActivations.remove(uuid);
        if (persisted == null) return;
        savePersisted();

        activations.put(uuid, new ActivationState(server.getTickCount() - persisted.elapsedTicks(), persisted.durationTicks()));
        freezeBody(player);
        freezeEffects(player);
        PacketDistributor.sendToPlayer(player, new LionsHeartStatePayload(true));
    }

    public void reloadPersisted() {
        loadPersisted();
    }

    private void loadPersisted() {
        persistedActivations.clear();
        if (persistFilePath == null || !Files.exists(persistFilePath)) return;
        try {
            Map<String, PersistedActivation> raw = GSON.fromJson(Files.readString(persistFilePath, StandardCharsets.UTF_8), PERSIST_TYPE);
            if (raw == null) return;
            raw.forEach((key, value) -> {
                try {
                    persistedActivations.put(UUID.fromString(key), value);
                } catch (IllegalArgumentException e) {
                    HahUeuh.LOGGER.warn("Ignoring malformed Lion's Heart persisted UUID '{}'", key);
                }
            });
        } catch (IOException e) {
            HahUeuh.LOGGER.error("Failed to load persisted Lion's Heart activations from {}", persistFilePath, e);
        }
    }

    private void savePersisted() {
        if (persistFilePath == null) return;
        try {
            Map<String, PersistedActivation> raw = new HashMap<>();
            persistedActivations.forEach((uuid, state) -> raw.put(uuid.toString(), state));
            Files.createDirectories(persistFilePath.getParent());
            Files.writeString(persistFilePath, GSON.toJson(raw, PERSIST_TYPE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            HahUeuh.LOGGER.error("Failed to save persisted Lion's Heart activations to {}", persistFilePath, e);
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (server == null || activations.isEmpty()) return;
        for (Map.Entry<UUID, ActivationState> entry : new ArrayList<>(activations.entrySet())) {
            UUID uuid = entry.getKey();
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player != null) {
                tickActive(player, entry.getValue());
                continue;
            }
            if (findEntityAnywhere(uuid) instanceof Mob mob && mob.isAlive()) {
                tickActiveMob(mob, entry.getValue());
            } else {
                activations.remove(uuid);
            }
        }
    }

    private void tickActiveMob(Mob mob, ActivationState state) {
        int warningAtElapsed = state.durationTicks() - WARNING_LEAD_TICKS;
        int elapsed = server.getTickCount() - state.startTick();
        if (elapsed >= warningAtElapsed) {
            deactivateMob(mob);
        }
    }

    private void tickActive(ServerPlayer player, ActivationState state) {
        UUID uuid = player.getUUID();

        FrozenBody body = frozenBodies.get(uuid);
        if (body != null) {
            net.minecraft.world.food.FoodData food = player.getFoodData();
            food.setFoodLevel(body.food());
            food.setSaturation(body.saturation());
            food.setExhaustion(body.exhaustion());
            player.setAirSupply(body.air());
            player.setRemainingFireTicks(body.fire());
            player.setTicksFrozen(body.frozen());
        }

        if (HahUeuh.LITTLE_KING.isIndefinite(player)) {
            dangerAnchorTick.remove(uuid);
            return;
        }

        int base = state.durationTicks();
        int effectiveDuration = base + HahUeuh.LITTLE_KING.activeHeartCount(player) * base;
        int elapsed = server.getTickCount() - state.startTick();
        int warningAtElapsed = effectiveDuration - WARNING_LEAD_TICKS;

        if (elapsed < warningAtElapsed) {
            dangerAnchorTick.remove(uuid);
            return;
        }

        Integer anchor = dangerAnchorTick.get(uuid);
        if (anchor == null) {
            dangerAnchorTick.put(uuid, server.getTickCount());
            player.displayClientMessage(Component.translatable("hahueuh.message.lions_heart_strain")
                    .withStyle(ChatFormatting.YELLOW), true);
            return;
        }

        int sinceAnchor = server.getTickCount() - anchor;
        if (sinceAnchor < WARNING_LEAD_TICKS) return;

        int burnoutElapsed = sinceAnchor - WARNING_LEAD_TICKS;
        if (burnoutElapsed % BURNOUT_DAMAGE_INTERVAL_TICKS == 0) {
            float progress = Math.min(1f, (float) burnoutElapsed / effectiveDuration);
            float damage = BURNOUT_DAMAGE_MIN + progress * (BURNOUT_DAMAGE_MAX - BURNOUT_DAMAGE_MIN);
            burnoutInProgress.add(uuid);
            player.invulnerableTime = 0;
            player.hurt(player.damageSources().indirectMagic(player, player), damage);
            burnoutInProgress.remove(uuid);
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        UUID uuid = entity.getUUID();
        if (!isActive(uuid)) return;
        activations.remove(uuid);
        burnoutInProgress.remove(uuid);
        dangerAnchorTick.remove(uuid);
        frozenBodies.remove(uuid);
        frozenEffects.remove(uuid);

        if (entity instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new LionsHeartStatePayload(false));
            player.level().playSound(null, player, ModSounds.LIONSHEART_DEACTIVATE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            if (server != null && !player.isCreative()) {
                int cooldownSeconds = ConfigGreed.LIONS_HEART_COOLDOWN_SECONDS.getAsInt();
                if (cooldownSeconds > 0) {
                    cooldownUntilTick.put(uuid, server.getTickCount() + HahUeuh.GREED_COMPAT.scaleCooldownTicks(uuid, cooldownSeconds * 20));
                    PacketDistributor.sendToPlayer(player,
                            new AbilityCooldownPayload(HahUeuhAbilities.LIONS_HEART_ABILITY, HahUeuh.GREED_COMPAT.scaleCooldownTicks(uuid, cooldownSeconds * 20)));
                }
            }
        } else {
            entity.level().playSound(null, entity, ModSounds.LIONSHEART_DEACTIVATE.get(), SoundSource.HOSTILE, 1.0f, 1.0f);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        UUID targetId = event.getEntity().getUUID();
        if (burnoutInProgress.contains(targetId)) {
            event.setCanceled(false);
            return;
        }
        if (isActive(targetId) && !isStraining(targetId)) {
            event.setCanceled(true);
            return;
        }

        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity attackingEntity && isActive(attackingEntity.getUUID())) {
            event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> 0f);
            event.addReductionModifier(DamageContainer.Reduction.ENCHANTMENTS, (container, reduction) -> 0f);
        }
    }

    @SubscribeEvent
    public void onHeal(net.neoforged.neoforge.event.entity.living.LivingHealEvent event) {
        if (isActive(event.getEntity().getUUID())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (net.noiilive.hahueuh.snapshot.PlayerSnapshot.isRestoringEffects()) return;
        if (isActive(event.getEntity().getUUID())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onShieldBlock(LivingShieldBlockEvent event) {
        Entity attacker = event.getDamageSource().getEntity();
        if (attacker instanceof LivingEntity attackingEntity && isActive(attackingEntity.getUUID())) {
            event.setBlocked(false);
        }
    }
}
