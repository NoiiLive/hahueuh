package net.noiilive.hahueuh;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.noiilive.hahueuh.network.PlayerStat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProtectionTimers extends SavedData {

    private static final String FILE = "hahueuh_protection_timers";
    private static final String COOLDOWNS_KEY = "Cooldowns";
    private static final String IMPART_KEY = "Impart";
    private static final String TUTOR_KEY = "Tutor";
    private static final String TUTOR_UNTIL_KEY = "Until";

    public record TutorGrant(long until, double[] byStat) {}

    private final Map<ResourceLocation, Map<UUID, Long>> cooldowns = new HashMap<>();
    private final Map<UUID, Long> impart = new HashMap<>();
    private final Map<UUID, TutorGrant> tutor = new HashMap<>();

    public static ProtectionTimers get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ProtectionTimers::new, ProtectionTimers::load), FILE);
    }

    public static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    public static ProtectionTimers load(CompoundTag tag, HolderLookup.Provider registries) {
        ProtectionTimers data = new ProtectionTimers();
        CompoundTag cooldownTag = tag.getCompound(COOLDOWNS_KEY);
        for (String abilityKey : cooldownTag.getAllKeys()) {
            ResourceLocation abilityId = ResourceLocation.tryParse(abilityKey);
            if (abilityId == null) continue;
            CompoundTag byPlayer = cooldownTag.getCompound(abilityKey);
            Map<UUID, Long> parsed = new HashMap<>();
            for (String playerKey : byPlayer.getAllKeys()) {
                try {
                    parsed.put(UUID.fromString(playerKey), byPlayer.getLong(playerKey));
                } catch (IllegalArgumentException ignored) {
                }
            }
            if (!parsed.isEmpty()) data.cooldowns.put(abilityId, parsed);
        }
        CompoundTag impartTag = tag.getCompound(IMPART_KEY);
        for (String playerKey : impartTag.getAllKeys()) {
            try {
                data.impart.put(UUID.fromString(playerKey), impartTag.getLong(playerKey));
            } catch (IllegalArgumentException ignored) {
            }
        }
        CompoundTag tutorTag = tag.getCompound(TUTOR_KEY);
        for (String playerKey : tutorTag.getAllKeys()) {
            try {
                CompoundTag entry = tutorTag.getCompound(playerKey);
                double[] byStat = new double[PlayerStat.ORDERED.length];
                for (PlayerStat stat : PlayerStat.ORDERED) {
                    byStat[stat.ordinal()] = Math.max(1.0, entry.getDouble(stat.id));
                }
                data.tutor.put(UUID.fromString(playerKey),
                        new TutorGrant(entry.getLong(TUTOR_UNTIL_KEY), byStat));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag cooldownTag = new CompoundTag();
        cooldowns.forEach((abilityId, byPlayer) -> {
            CompoundTag entry = new CompoundTag();
            byPlayer.forEach((uuid, until) -> entry.putLong(uuid.toString(), until));
            if (!entry.isEmpty()) cooldownTag.put(abilityId.toString(), entry);
        });
        tag.put(COOLDOWNS_KEY, cooldownTag);

        CompoundTag impartTag = new CompoundTag();
        impart.forEach((uuid, until) -> impartTag.putLong(uuid.toString(), until));
        tag.put(IMPART_KEY, impartTag);

        CompoundTag tutorTag = new CompoundTag();
        tutor.forEach((uuid, grant) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong(TUTOR_UNTIL_KEY, grant.until());
            for (PlayerStat stat : PlayerStat.ORDERED) {
                entry.putDouble(stat.id, grant.byStat()[stat.ordinal()]);
            }
            tutorTag.put(uuid.toString(), entry);
        });
        tag.put(TUTOR_KEY, tutorTag);
        return tag;
    }

    public long cooldownUntil(ResourceLocation abilityId, UUID player) {
        Map<UUID, Long> byPlayer = cooldowns.get(abilityId);
        if (byPlayer == null) return 0L;
        Long until = byPlayer.get(player);
        return until == null ? 0L : until;
    }

    public void setCooldown(ResourceLocation abilityId, UUID player, long until) {
        cooldowns.computeIfAbsent(abilityId, id -> new HashMap<>()).put(player, until);
        setDirty();
    }

    public Map<ResourceLocation, Map<UUID, Long>> allCooldowns() {
        return cooldowns;
    }

    public void clearFor(UUID player) {
        boolean changed = impart.remove(player) != null;
        if (tutor.remove(player) != null) changed = true;
        for (Map<UUID, Long> byPlayer : cooldowns.values()) {
            if (byPlayer.remove(player) != null) changed = true;
        }
        if (changed) setDirty();
    }

    public TutorGrant tutorGrant(UUID player) {
        return tutor.get(player);
    }

    public void setTutor(UUID player, TutorGrant grant) {
        tutor.put(player, grant);
        setDirty();
    }

    public Map<UUID, TutorGrant> allTutor() {
        return tutor;
    }

    public long impartUntil(UUID player) {
        Long until = impart.get(player);
        return until == null ? 0L : until;
    }

    public void setImpart(UUID player, long until) {
        impart.put(player, until);
        setDirty();
    }

    public Map<UUID, Long> allImpart() {
        return impart;
    }
}
