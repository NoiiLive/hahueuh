package net.noiilive.hahueuh;

import net.noiilive.hahueuh.network.GreedVariant;
import net.noiilive.hahueuh.network.SlothVariant;
import net.noiilive.hahueuh.network.WitchFactorAuthority;
import net.noiilive.hahueuh.capability.MobWitchFactorData;
import net.noiilive.hahueuh.capability.ModCapabilities;
import net.noiilive.hahueuh.snapshot.PlayerAuthorityManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import org.slf4j.Logger;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MobWitchFactor {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type STRING_MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();
    private static final String MOB_HOLDERS_FILE = "hahueuh_mob_witch_factor_holders.json";
    private static final String WANDERING_FILE = "hahueuh_wandering_witch_factors.json";

    private final Map<UUID, WitchFactorAuthority> mobHolders = new ConcurrentHashMap<>();
    private final Map<UUID, WitchFactorAuthority> wandering = new ConcurrentHashMap<>();
    private Path mobHoldersPath;
    private Path wanderingPath;

    public boolean existsAnywhere(WitchFactorAuthority sin) {
        if (sin == WitchFactorAuthority.NONE) return false;
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        boolean playerHolds = switch (sin) {
            case SLOTH -> !am.holdersOfWitchFactorSloth().isEmpty();
            case GREED -> !am.holdersOfWitchFactorGreed().isEmpty();
            case NONE -> false;
        };
        if (playerHolds) return true;
        if (mobHolders.containsValue(sin)) return true;
        return wandering.containsValue(sin);
    }

    public void registerWandering(WitchFactorEntity entity) {
        WitchFactorAuthority sin = entity.getAssignedAuthority();
        if (sin == WitchFactorAuthority.NONE) return;
        wandering.put(entity.getUUID(), sin);
        saveWandering();
    }

    public void unregisterWandering(WitchFactorEntity entity) {
        if (wandering.remove(entity.getUUID()) != null) saveWandering();
    }

    public void registerMobHolder(UUID mobUuid, WitchFactorAuthority sin) {
        mobHolders.put(mobUuid, sin);
        saveMobHolders();
    }

    public void clearMobHolder(UUID mobUuid) {
        if (mobHolders.remove(mobUuid) != null) saveMobHolders();
    }

    public static boolean skyGateAllows(net.minecraft.world.level.LevelReader level,
                                        net.minecraft.core.BlockPos pos) {
        if (!ConfigMain.MOB_WITCH_FACTOR_NATURAL_SPAWN_SKY_ONLY.get()) return true;
        if (level.dimensionType().hasCeiling()) return true;
        return level.canSeeSky(pos);
    }

    public static boolean isEligibleMobType(Entity entity) {
        if (!(entity instanceof Mob)) return false;
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        for (String allowed : ConfigMain.MOB_WITCH_FACTOR_ELIGIBLE_ENTITIES.get()) {
            if (typeId.equals(ResourceLocation.tryParse(allowed))) return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof WitchFactorEntity wf) {
            unregisterWandering(wf);
            return;
        }
        dropWitchFactor(entity);
    }

    public void dropWitchFactor(LivingEntity entity) {
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel level)) return;

        WitchFactorAuthority sin = MobWitchFactorData.get(entity).getAuthority();
        if (sin == WitchFactorAuthority.NONE) return;

        clearMobHolder(entity.getUUID());
        entity.getCapability(ModCapabilities.MOB_WITCH_FACTOR).ifPresent(d -> d.setAuthority(WitchFactorAuthority.NONE));
        WitchFactorEntity spawned = new WitchFactorEntity(ModEntities.WITCH_FACTOR.get(), level);
        spawned.moveTo(entity.getX(), entity.getY(), entity.getZ(), 0.0f, 0.0f);
        spawned.setAssignedAuthority(sin);
        level.addFreshEntity(spawned);
        registerWandering(spawned);
    }

    /**
     * Echoes the witch factor spawn settings the server is ACTUALLY using, with the path of the file
     * they came from. Config location has moved between versions, so an admin editing a stale copy
     * sees no effect and has no way to tell -- this line makes the mismatch obvious at a glance.
     */
    private void logSpawnSettings(Path configFile) {
        LOGGER.info("Witch factor spawn settings in effect (from {}): mobWitchFactorsEnabled={}, "
                        + "naturalSpawnEnabled={}, naturalSpawnChance={}%, skyOnly={}",
                configFile.toAbsolutePath(),
                ConfigMain.MOB_WITCH_FACTORS_ENABLED.get(),
                ConfigMain.MOB_WITCH_FACTOR_NATURAL_SPAWN_ENABLED.get(),
                ConfigMain.MOB_WITCH_FACTOR_NATURAL_SPAWN_CHANCE.get(),
                ConfigMain.MOB_WITCH_FACTOR_NATURAL_SPAWN_SKY_ONLY.get());
    }

    /** Warns about config files left behind by the move out of the world folder into config/. */
    private void warnOnStaleConfig(Path obsoleteDir) {
        if (!Files.isDirectory(obsoleteDir)) return;
        LOGGER.warn("Found obsolete HahUeuh config files at {} -- these are NO LONGER READ. "
                + "Settings now live in config/hahueuh/. Copy any changes across and delete the old "
                + "folder, or edits there will silently do nothing.", obsoleteDir.toAbsolutePath());
    }

    /**
     * The authority a mob is currently acting under. Returns NONE while mobWitchFactorsEnabled is
     * off, so switching the feature off also silences mobs that were ALREADY carrying one rather
     * than merely stopping new assignments. The assignment stays on the mob and resumes if the
     * config is turned back on, and mobs in unloaded chunks are covered for free -- a one-off sweep
     * at startup could never reach them.
     */
    public static WitchFactorAuthority authorityOf(net.minecraft.world.entity.Entity entity) {
        if (!ConfigMain.MOB_WITCH_FACTORS_ENABLED.get()) return WitchFactorAuthority.NONE;
        return MobWitchFactorData.get(entity).getAuthority();
    }

    @SubscribeEvent
    public void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!ConfigMain.MOB_WITCH_FACTORS_ENABLED.get() || !ConfigMain.MOB_WITCH_FACTOR_NATURAL_SPAWN_ENABLED.get()) return;
        if (event.getSpawnType() != MobSpawnType.NATURAL) return;

        Mob mob = event.getEntity();
        if (!isEligibleMobType(mob)) return;
        if (!skyGateAllows(event.getLevel(), net.minecraft.core.BlockPos.containing(
                event.getX(), event.getY(), event.getZ()))) return;
        if (mob.getRandom().nextDouble() * 100.0 >= ConfigMain.MOB_WITCH_FACTOR_NATURAL_SPAWN_CHANCE.get()) return;

        List<WitchFactorAuthority> candidates = new ArrayList<>(List.of(WitchFactorAuthority.SLOTH, WitchFactorAuthority.GREED));
        if (ConfigMain.SINGLE_AUTHORITY_HOLDER.get()) {
            candidates.removeIf(this::existsAnywhere);
        }
        if (candidates.isEmpty()) return;

        WitchFactorAuthority sin = candidates.get(mob.getRandom().nextInt(candidates.size()));
        assign(mob, sin);
    }

    private void assign(Mob mob, WitchFactorAuthority sin) {
        mob.getCapability(ModCapabilities.MOB_WITCH_FACTOR).ifPresent(d -> d.setAuthority(sin));
        String variantId = switch (sin) {
            case SLOTH -> SlothVariant.randomForMob(mob.getRandom()).id;
            case GREED -> GreedVariant.randomForMob(mob.getRandom()).id;
            case NONE -> "";
        };
        mob.getCapability(ModCapabilities.MOB_WITCH_FACTOR).ifPresent(d -> d.setVariant(variantId));
        mob.setPersistenceRequired();
        registerMobHolder(mob.getUUID(), sin);
        switch (sin) {
            case SLOTH -> HahUeuh.SLOTH_COMPAT.ensureStartingScore(mob.getUUID());
            case GREED -> HahUeuh.GREED_COMPAT.ensureStartingScore(mob.getUUID());
            case NONE -> {}
        }
    }

    public boolean forceAssign(Mob mob, WitchFactorAuthority sin) {
        if (sin == WitchFactorAuthority.NONE) return false;
        if (ConfigMain.MOB_WITCH_FACTOR_FORCE_WHITELIST_ENABLED.get() && !isEligibleMobType(mob)) return false;
        if (ConfigMain.SINGLE_AUTHORITY_HOLDER.get() && mob.level() instanceof ServerLevel level) {
            WitchFactorGrant.revokeOtherHolders(level.getServer(), sin, mob.getUUID(), mob.getName());
        }
        assign(mob, sin);
        return true;
    }

    public void revokeOtherMobHolders(MinecraftServer server, WitchFactorAuthority sin, UUID exempt) {
        for (UUID uuid : List.copyOf(mobHolders.keySet())) {
            if (uuid.equals(exempt) || mobHolders.get(uuid) != sin) continue;
            revokeMobHolder(server, uuid);
        }
    }

    private void revokeMobHolder(MinecraftServer server, UUID uuid) {
        clearMobHolder(uuid);
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) {
                entity.getCapability(ModCapabilities.MOB_WITCH_FACTOR).ifPresent(d -> d.setAuthority(WitchFactorAuthority.NONE));
                entity.getCapability(ModCapabilities.MOB_WITCH_FACTOR).ifPresent(d -> d.setVariant(""));
                break;
            }
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();
        Path root = server.getWorldPath(LevelResource.ROOT);
        mobHoldersPath = root.resolve(MOB_HOLDERS_FILE);
        wanderingPath = root.resolve(WANDERING_FILE);
        logSpawnSettings(Path.of("config", "hahueuh", "authority_main.toml"));
        warnOnStaleConfig(root.resolve("serverconfig").resolve("hahueuh").resolve("server"));

        mobHolders.clear();
        wandering.clear();
        loadInto(mobHoldersPath, mobHolders);
        loadInto(wanderingPath, wandering);
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        mobHolders.clear();
        wandering.clear();
        mobHoldersPath = null;
        wanderingPath = null;
    }

    private void loadInto(Path path, Map<UUID, WitchFactorAuthority> target) {
        if (path == null || !Files.exists(path)) return;
        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            Map<String, String> raw = GSON.fromJson(json, STRING_MAP_TYPE);
            if (raw != null) {
                raw.forEach((uuidStr, sinId) -> {
                    try {
                        target.put(UUID.fromString(uuidStr), WitchFactorAuthority.byId(sinId));
                    } catch (IllegalArgumentException e) {
                        LOGGER.warn("Ignoring malformed UUID '{}' in {}", uuidStr, path);
                    }
                });
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load Witch Factor mob data from {}", path, e);
        }
    }

    private void saveMobHolders() {
        save(mobHoldersPath, mobHolders);
    }

    private void saveWandering() {
        save(wanderingPath, wandering);
    }

    private void save(Path path, Map<UUID, WitchFactorAuthority> source) {
        if (path == null) return;
        try {
            Map<String, String> raw = new HashMap<>();
            source.forEach((uuid, sin) -> raw.put(uuid.toString(), sin.id));
            Files.writeString(path, GSON.toJson(raw, STRING_MAP_TYPE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Failed to save Witch Factor mob data to {}", path, e);
        }
    }
}
