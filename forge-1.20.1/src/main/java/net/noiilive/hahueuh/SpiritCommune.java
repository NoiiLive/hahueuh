package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeking out a spirit to contract.
 *
 * <p>Affinity is judged as a PERCENTAGE of the configured cap rather than by its raw value, so
 * changing the cap rescales everyone instead of silently making spirits rarer. The bands are
 * deliberately harsh at the bottom: without affinity a player essentially cannot contract at all.
 */
public final class SpiritCommune {

    private SpiritCommune() {
    }

    /** 0..1. The number itself is hidden from players; only this ratio ever matters. */
    public static double affinityRatio(ServerPlayer player) {
        int max = Math.max(1, ConfigMagic.SPIRIT_AFFINITY_MAX.get());
        return Math.min(1.0, SpiritAffinity.get(player) / (double) max);
    }

    /** Base success chance from affinity alone, before the chunk modifies it. */
    public static double baseChance(double ratio) {
        if (ratio >= 0.8) {
            double lo = ConfigMagic.SPIRIT_COMMUNE_HIGH_MIN.get();
            double hi = ConfigMagic.SPIRIT_COMMUNE_HIGH_MAX.get();
            return lerp(lo, hi, (ratio - 0.8) / 0.2);
        }
        if (ratio >= 0.35) {
            double lo = ConfigMagic.SPIRIT_COMMUNE_MID_MIN.get();
            double hi = ConfigMagic.SPIRIT_COMMUNE_MID_MAX.get();
            return lerp(lo, hi, (ratio - 0.35) / 0.45);
        }
        return ConfigMagic.SPIRIT_COMMUNE_LOW.get();
    }

    private static double lerp(double from, double to, double t) {
        return from + (to - from) * Math.max(0.0, Math.min(1.0, t));
    }

    /**
     * Chunk conditions. Miasma poisons the air spirits live in and a drained chunk has little of
     * them left, so either drags the chance down hard -- this is what the "no spirits answered"
     * flavour is really describing.
     */
    public static double chunkModifier(ServerPlayer player) {
        LevelChunk chunk = player.level().getChunkAt(player.blockPosition());
        double modifier = 1.0;
        if (ChunkMiasmaData.get(chunk) > 0) {
            modifier *= ConfigMagic.SPIRIT_COMMUNE_MIASMA_PENALTY.get();
        }
        int cap = Math.max(1, ConfigMagic.CHUNK_AMBIENT_MANA_CAP.get());
        if (ChunkManaData.available(chunk) < cap / 2) {
            modifier *= ConfigMagic.SPIRIT_COMMUNE_LOW_MANA_PENALTY.get();
        }
        return modifier;
    }

    public static double successChance(ServerPlayer player) {
        return baseChance(affinityRatio(player)) * chunkModifier(player);
    }

    /** Picks which grade answered. High affinity leans the weights toward the rarer ranks. */
    public static SpiritRank rollRank(ServerPlayer player) {
        double ratio = affinityRatio(player);
        List<SpiritRank> ranks = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        add(ranks, weights, SpiritRank.LESSER, ConfigMagic.SPIRIT_COMMUNE_RATE_LESSER.get());
        add(ranks, weights, SpiritRank.QUASI, ConfigMagic.SPIRIT_COMMUNE_RATE_QUASI.get());
        add(ranks, weights, SpiritRank.NORMAL, ConfigMagic.SPIRIT_COMMUNE_RATE_NORMAL.get() * (1.0 + ratio));
        add(ranks, weights, SpiritRank.GREAT, ConfigMagic.SPIRIT_COMMUNE_RATE_GREAT.get() * (1.0 + ratio * 2.0));

        double total = 0.0;
        for (double weight : weights) total += weight;
        if (total <= 0.0) return SpiritRank.LESSER;

        double roll = player.getRandom().nextDouble() * total;
        for (int i = 0; i < ranks.size(); i++) {
            roll -= weights.get(i);
            if (roll <= 0.0) return ranks.get(i);
        }
        return SpiritRank.LESSER;
    }

    private static void add(List<SpiritRank> ranks, List<Double> weights, SpiritRank rank, double weight) {
        if (weight <= 0.0) return;
        ranks.add(rank);
        weights.add(weight);
    }

    /**
     * Spirits are drawn to a gate they recognise, so the answer is nearly always an element the
     * caster already commands. A player with no magic at all falls through to a free pick, since
     * otherwise they could never begin.
     */
    public static MagicSchool rollSchool(ServerPlayer player) {
        List<MagicSchool> owned = new ArrayList<>();
        for (MagicSchool school : MagicSchool.values()) {
            if (school.acquiredBy(net.noiilive.hahueuh.capability.PlayerData.get(player))) owned.add(school);
        }
        MagicSchool[] all = MagicSchool.values();
        if (owned.isEmpty()) return all[player.getRandom().nextInt(all.length)];

        double chance = ConfigMagic.SPIRIT_COMMUNE_OWNED_SCHOOL_CHANCE.get();
        if (player.getRandom().nextDouble() * 100.0 < chance) {
            return owned.get(player.getRandom().nextInt(owned.size()));
        }
        // The rare outsider: pick from the schools they do NOT hold, so the 10%% is genuinely foreign
        // rather than mostly landing back on something they already had.
        List<MagicSchool> foreign = new ArrayList<>();
        for (MagicSchool school : all) {
            if (!owned.contains(school)) foreign.add(school);
        }
        if (foreign.isEmpty()) return owned.get(player.getRandom().nextInt(owned.size()));
        return foreign.get(player.getRandom().nextInt(foreign.size()));
    }
}
