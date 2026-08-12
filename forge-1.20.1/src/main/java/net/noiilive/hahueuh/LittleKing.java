package net.noiilive.hahueuh;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.noiilive.hahueuh.network.AbilityCooldownPacket;
import net.noiilive.hahueuh.network.GreedVariant;
import net.noiilive.hahueuh.network.LittleKingHighlightPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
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

public final class LittleKing {
    private static final UUID HEART_DEBT_MODIFIER_ID =
            UUID.fromString("6f5c2a1e-9d3b-4f27-8a10-5c7b3e9d1a44");
    private static final UUID DEBT_PROBE_MODIFIER_ID =
            UUID.fromString("6f5c2a1e-9d3b-4f27-8a10-5c7b3e9d1a45");
    private static final String HEART_DEBT_MODIFIER_NAME = "hahueuh.little_king_heart_debt";
    private static final String FILE_NAME = "hahueuh_little_king.json";
    private static final double IMPLANT_REACH = 6.0;
    private static final double MIN_MAX_HEALTH = 1.0;
    private static final int HEARTBEAT_INTERVAL_TICKS = 60;
    private static final int HIGHLIGHT_REFRESH_INTERVAL_TICKS = 10;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type STORE_TYPE = new TypeToken<Map<String, List<String>>>() {}.getType();

    private static final class Heart {
        final UUID target;
        ResourceKey<Level> dimension;
        double x;
        double y;
        double z;
        boolean located;

        Heart(UUID target) {
            this.target = target;
        }

        void remember(Entity entity) {
            this.dimension = entity.level().dimension();
            this.x = entity.getX();
            this.y = entity.getY();
            this.z = entity.getZ();
            this.located = true;
        }

        double distanceSqTo(ServerPlayer king) {
            double dx = x - king.getX();
            double dy = y - king.getY();
            double dz = z - king.getZ();
            return dx * dx + dy * dy + dz * dz;
        }

        String serialize() {
            if (!located) return target.toString();
            return target + "|" + dimension.location() + "|" + x + "|" + y + "|" + z;
        }

        static Heart deserialize(String raw) {
            String[] parts = raw.split("\\|");
            Heart heart = new Heart(UUID.fromString(parts[0]));
            if (parts.length < 5) return heart;
            ResourceLocation dimensionId = ResourceLocation.tryParse(parts[1]);
            if (dimensionId == null) return heart;
            try {
                heart.dimension = ResourceKey.create(Registries.DIMENSION, dimensionId);
                heart.x = Double.parseDouble(parts[2]);
                heart.y = Double.parseDouble(parts[3]);
                heart.z = Double.parseDouble(parts[4]);
                heart.located = true;
            } catch (NumberFormatException ignored) {
            }
            return heart;
        }
    }

    private final Map<UUID, List<Heart>> implants = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> cooldownUntilTick = new ConcurrentHashMap<>();
    private final Map<UUID, List<Integer>> lastSentHighlight = new ConcurrentHashMap<>();
    private MinecraftServer server;
    private Path filePath;

    public int totalImplanted(UUID king) {
        List<Heart> list = implants.get(king);
        return list == null ? 0 : list.size();
    }

    public int activeHeartCount(ServerPlayer king) {
        List<Heart> list = implants.get(king.getUUID());
        if (list == null || list.isEmpty() || server == null) return 0;
        double range = ConfigGreed.LITTLE_KING_RANGE_BLOCKS.get();
        double rangeSq = range * range;
        ResourceKey<Level> kingDimension = king.level().dimension();
        int count = 0;
        for (Heart heart : list) {
            refreshPosition(heart);
            if (!heart.located || !kingDimension.equals(heart.dimension)) continue;
            if (heart.distanceSqTo(king) <= rangeSq) count++;
        }
        return count;
    }

    private void refreshPosition(Heart heart) {
        Entity entity = findEntity(heart.target);
        if (entity != null && entity.isAlive()) heart.remember(entity);
    }

    private void refreshAllPositions() {
        for (List<Heart> list : implants.values()) {
            for (Heart heart : list) refreshPosition(heart);
        }
    }

    private static boolean holds(List<Heart> list, UUID target) {
        for (Heart heart : list) {
            if (heart.target.equals(target)) return true;
        }
        return false;
    }

    private static boolean removeOne(List<Heart> list, UUID target) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).target.equals(target)) {
                list.remove(i);
                return true;
            }
        }
        return false;
    }

    private static int removeAll(List<Heart> list, UUID target) {
        int before = list.size();
        list.removeIf(heart -> heart.target.equals(target));
        return before - list.size();
    }

    public boolean isIndefinite(ServerPlayer king) {
        if (!ConfigGreed.LITTLE_KING_INDEFINITE.get()) return false;
        int total = totalImplanted(king.getUUID());
        if (total == 0) return false;
        if (activeHeartCount(king) != total) return false;
        return king.getMaxHealth() - 1.0 < MIN_MAX_HEALTH;
    }

    public void implant(ServerPlayer king) {
        if (server == null) return;
        UUID uuid = king.getUUID();

        if (!HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().canUseGreed(uuid)
                || HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().getGreedVariant(uuid) != GreedVariant.LIONSHEART) {
            king.displayClientMessage(Component.translatable("hahueuh.message.no_greed_authority")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (king.isShiftKeyDown()) {
            releaseImplant(king);
            return;
        }

        int remainingCooldown = PlayerExemptions.skipsCooldowns(king) ? 0 : cooldownRemainingTicks(uuid);
        if (remainingCooldown > 0) {
            int seconds = (int) Math.ceil(remainingCooldown / 20.0);
            king.displayClientMessage(Component.translatable("hahueuh.message.little_king_cooldown", seconds)
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (king.getMaxHealth() - 1.0 < MIN_MAX_HEALTH) {
            king.displayClientMessage(Component.translatable("hahueuh.message.little_king_no_hearts")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        LivingEntity target = raycastTarget(king);
        if (target == null) {
            king.displayClientMessage(Component.translatable("hahueuh.message.little_king_no_target")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (ConfigGreed.LITTLE_KING_ONE_PIECE_PER_ENTITY.get()) {
            List<Heart> existing = implants.get(uuid);
            if (existing != null && holds(existing, target.getUUID())) {
                king.displayClientMessage(Component.translatable("hahueuh.message.little_king_already_holds")
                        .withStyle(ChatFormatting.RED), true);
                return;
            }
        }

        List<Heart> list = implants.computeIfAbsent(uuid, k -> new ArrayList<>());
        Heart heart = new Heart(target.getUUID());
        heart.remember(target);
        list.add(heart);
        reapplyHeartDebt(king);
        save();

        if (!PlayerExemptions.skipsCooldowns(king)) {
            int cooldownSeconds = ConfigGreed.LITTLE_KING_COOLDOWN_SECONDS.get();
            if (cooldownSeconds > 0) {
                cooldownUntilTick.put(uuid, server.getTickCount() + HahUeuh.GREED_COMPAT.scaleCooldownTicks(uuid, cooldownSeconds * 20));
                ModNetworking.sendToPlayer(king,
                        new AbilityCooldownPacket(HahUeuhAbilities.LITTLE_KING_ABILITY, HahUeuh.GREED_COMPAT.scaleCooldownTicks(uuid, cooldownSeconds * 20)));
            }
        }

        king.level().playSound(null, king.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.3f, 0.7f);
        king.displayClientMessage(Component.translatable("hahueuh.message.little_king_implanted", list.size())
                .withStyle(ChatFormatting.GOLD), true);
        sendHighlight(king);
    }

    private void releaseImplant(ServerPlayer king) {
        UUID uuid = king.getUUID();
        List<Heart> list = implants.get(uuid);
        LivingEntity target = raycastLiving(king, e -> true);

        if (list == null || list.isEmpty() || target == null || !removeOne(list, target.getUUID())) {
            king.displayClientMessage(Component.translatable("hahueuh.message.little_king_no_heart_here")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        reapplyHeartDebt(king);
        save();
        king.level().playSound(null, king.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.3f, 0.7f);
        king.displayClientMessage(Component.translatable("hahueuh.message.little_king_heart_returned", list.size())
                .withStyle(ChatFormatting.GOLD), true);
        sendHighlight(king);
    }

    public boolean crushImplant(Entity target) {
        if (server == null || implants.isEmpty()) return false;
        UUID targetUuid = target.getUUID();
        boolean any = false;
        for (Map.Entry<UUID, List<Heart>> entry : implants.entrySet()) {
            List<Heart> list = entry.getValue();
            if (removeAll(list, targetUuid) == 0) continue;
            any = true;
            ServerPlayer king = server.getPlayerList().getPlayer(entry.getKey());
            if (king != null) {
                reapplyHeartDebt(king);
                king.displayClientMessage(Component.translatable("hahueuh.message.little_king_heart_crushed", list.size())
                        .withStyle(ChatFormatting.RED), true);
                sendHighlight(king);
            }
        }
        if (any) save();
        return any;
    }

    private LivingEntity raycastTarget(ServerPlayer king) {
        return raycastLiving(king, LittleKing::isImplantable);
    }

    private LivingEntity raycastLiving(ServerPlayer king, java.util.function.Predicate<Entity> filter) {
        HitResult hit = ProjectileUtil.getHitResultOnViewVector(king,
                e -> e != king && e.isAlive() && !e.isSpectator() && e instanceof LivingEntity && filter.test(e), IMPLANT_REACH);
        if (hit instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    private static boolean isImplantable(Entity e) {
        if (!(e instanceof LivingEntity)) return false;
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        for (String allowed : ConfigGreed.LITTLE_KING_IMPLANTABLE_ENTITIES.get()) {
            if (typeId.equals(ResourceLocation.tryParse(allowed))) return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (server == null || implants.isEmpty()) return;
        UUID dead = event.getEntity().getUUID();
        for (Map.Entry<UUID, List<Heart>> entry : implants.entrySet()) {
            List<Heart> list = entry.getValue();
            if (removeAll(list, dead) <= 0) continue;
            ServerPlayer king = server.getPlayerList().getPlayer(entry.getKey());
            if (king != null) {
                reapplyHeartDebt(king);
                king.displayClientMessage(Component.translatable("hahueuh.message.little_king_heart_returned", list.size())
                        .withStyle(ChatFormatting.GOLD), true);
                sendHighlight(king);
            }
        }
        save();
    }

    @SubscribeEvent
    public void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (server == null || implants.isEmpty() || event.getLevel().isClientSide()) return;
        Entity entity = event.getEntity();
        Entity.RemovalReason reason = entity.getRemovalReason();
        if (reason == null) return;
        UUID target = entity.getUUID();

        if (reason == Entity.RemovalReason.UNLOADED_TO_CHUNK || reason == Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
            boolean remembered = false;
            for (List<Heart> list : implants.values()) {
                for (Heart heart : list) {
                    if (!heart.target.equals(target)) continue;
                    heart.remember(entity);
                    remembered = true;
                }
            }
            if (remembered) save();
            return;
        }

        if (reason != Entity.RemovalReason.DISCARDED) return;

        boolean any = false;
        for (Map.Entry<UUID, List<Heart>> entry : implants.entrySet()) {
            List<Heart> list = entry.getValue();
            if (removeAll(list, target) == 0) continue;
            any = true;
            ServerPlayer king = server.getPlayerList().getPlayer(entry.getKey());
            if (king != null) {
                reapplyHeartDebt(king);
                king.displayClientMessage(Component.translatable("hahueuh.message.little_king_heart_returned", list.size())
                        .withStyle(ChatFormatting.GOLD), true);
                sendHighlight(king);
            }
        }
        if (any) save();
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        this.server = event.getServer();
        this.filePath = server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME);
        load();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        refreshAllPositions();
        save();
        implants.clear();
        cooldownUntilTick.clear();
        lastSentHighlight.clear();
        this.server = null;
        this.filePath = null;
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer king) {
            reapplyHeartDebt(king);
            lastSentHighlight.remove(king.getUUID());
            sendHighlight(king);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer king) {
            reapplyHeartDebt(king);
            lastSentHighlight.remove(king.getUUID());
            sendHighlight(king);
        }
    }

    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer king) {
            lastSentHighlight.remove(king.getUUID());
            sendHighlight(king);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (server == null || implants.isEmpty()) return;
        int tick = server.getTickCount();
        boolean heartbeatPulse = tick % HEARTBEAT_INTERVAL_TICKS == 0;
        boolean refreshHighlight = tick % HIGHLIGHT_REFRESH_INTERVAL_TICKS == 0;
        Set<UUID> beatenThisPulse = heartbeatPulse ? new HashSet<>() : null;

        for (Map.Entry<UUID, List<Heart>> entry : new ArrayList<>(implants.entrySet())) {
            List<Heart> list = entry.getValue();
            if (list.isEmpty()) continue;
            if (heartbeatPulse) {
                for (Heart heart : list) {
                    if (!beatenThisPulse.add(heart.target)) continue;
                    Entity e = findEntity(heart.target);
                    if (e != null && e.isAlive()) {
                        heart.remember(e);
                        e.level().playSound(null, e.blockPosition(), SoundEvents.WARDEN_HEARTBEAT,
                                SoundSource.HOSTILE, 0.18f, 1.0f);
                    }
                }
            }
            if (refreshHighlight) {
                ServerPlayer king = server.getPlayerList().getPlayer(entry.getKey());
                if (king != null) sendHighlight(king);
            }
        }
    }

    public void releaseAllImplants(UUID kingUuid) {
        if (implants.remove(kingUuid) == null) return;
        save();
        if (server == null) return;
        ServerPlayer king = server.getPlayerList().getPlayer(kingUuid);
        if (king != null) {
            reapplyHeartDebt(king);
            lastSentHighlight.remove(kingUuid);
            sendHighlight(king);
        }
    }

    public void refreshAllOnRollback() {
        if (server == null) return;
        load();
        cooldownUntilTick.clear();
        for (ServerPlayer king : server.getPlayerList().getPlayers()) {
            reapplyHeartDebt(king);
            lastSentHighlight.remove(king.getUUID());
            sendHighlight(king);
        }
    }

    private void reapplyHeartDebt(ServerPlayer king) {
        AttributeInstance inst = king.getAttribute(Attributes.MAX_HEALTH);
        if (inst == null) return;
        int count = totalImplanted(king.getUUID());
        inst.removeModifier(HEART_DEBT_MODIFIER_ID);
        if (count > 0) {
            inst.addTransientModifier(new AttributeModifier(HEART_DEBT_MODIFIER_ID, HEART_DEBT_MODIFIER_NAME,
                    -count / additionScale(inst), AttributeModifier.Operation.ADDITION));
        }
        if (king.getHealth() > king.getMaxHealth()) {
            king.setHealth(king.getMaxHealth());
        }
    }

    private static double additionScale(AttributeInstance inst) {
        double before = inst.getValue();
        inst.addTransientModifier(new AttributeModifier(DEBT_PROBE_MODIFIER_ID, HEART_DEBT_MODIFIER_NAME,
                -1.0, AttributeModifier.Operation.ADDITION));
        double after = inst.getValue();
        inst.removeModifier(DEBT_PROBE_MODIFIER_ID);
        double scale = before - after;
        return scale <= 1.0e-6 ? 1.0 : scale;
    }

    private void sendHighlight(ServerPlayer king) {
        List<Heart> list = implants.get(king.getUUID());
        List<Integer> ids = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            Set<UUID> seen = new HashSet<>();
            for (Heart heart : list) {
                if (!seen.add(heart.target)) continue;
                Entity e = findEntity(heart.target);
                if (e == null || !e.isAlive()) continue;
                heart.remember(e);
                if (e.level() == king.level()) ids.add(e.getId());
            }
        }
        List<Integer> previous = lastSentHighlight.get(king.getUUID());
        if (ids.equals(previous)) return;
        lastSentHighlight.put(king.getUUID(), ids);
        ModNetworking.sendToPlayer(king, new LittleKingHighlightPacket(ids));
    }

    private Entity findEntity(UUID id) {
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
            ModNetworking.sendToPlayer(player, new AbilityCooldownPacket(HahUeuhAbilities.LITTLE_KING_ABILITY, remaining));
        }
    }

    private void load() {
        implants.clear();
        if (filePath == null || !Files.exists(filePath)) return;
        try {
            Map<String, List<String>> raw = GSON.fromJson(Files.readString(filePath, StandardCharsets.UTF_8), STORE_TYPE);
            if (raw == null) return;
            raw.forEach((kingStr, targets) -> {
                try {
                    UUID king = UUID.fromString(kingStr);
                    List<Heart> parsed = new ArrayList<>();
                    if (targets != null) {
                        for (String t : targets) {
                            try {
                                parsed.add(Heart.deserialize(t));
                            } catch (IllegalArgumentException ignored) {
                            }
                        }
                    }
                    if (!parsed.isEmpty()) implants.put(king, parsed);
                } catch (IllegalArgumentException e) {
                    HahUeuh.LOGGER.warn("Ignoring malformed Little King UUID '{}'", kingStr);
                }
            });
        } catch (IOException e) {
            HahUeuh.LOGGER.error("Failed to load Little King data from {}", filePath, e);
        }
    }

    private void save() {
        if (filePath == null) return;
        try {
            Map<String, List<String>> raw = new HashMap<>();
            implants.forEach((king, targets) -> {
                if (targets.isEmpty()) return;
                List<String> strs = new ArrayList<>(targets.size());
                for (Heart heart : targets) strs.add(heart.serialize());
                raw.put(king.toString(), strs);
            });
            Files.writeString(filePath, GSON.toJson(raw, STORE_TYPE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            HahUeuh.LOGGER.error("Failed to save Little King data to {}", filePath, e);
        }
    }
}
