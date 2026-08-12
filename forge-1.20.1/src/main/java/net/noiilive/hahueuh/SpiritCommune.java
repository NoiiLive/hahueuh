package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.List;

public final class SpiritCommune {

    private SpiritCommune() {
    }

    public static double affinityRatio(ServerPlayer player) {
        int max = Math.max(1, ConfigSpirit.SPIRIT_AFFINITY_MAX.get());
        return Math.min(1.0, SpiritAffinity.get(player) / (double) max);
    }

    public static double baseChance(double ratio) {
        if (ratio >= 0.8) {
            double lo = ConfigSpirit.SPIRIT_COMMUNE_HIGH_MIN.get();
            double hi = ConfigSpirit.SPIRIT_COMMUNE_HIGH_MAX.get();
            return lerp(lo, hi, (ratio - 0.8) / 0.2);
        }
        if (ratio >= 0.35) {
            double lo = ConfigSpirit.SPIRIT_COMMUNE_MID_MIN.get();
            double hi = ConfigSpirit.SPIRIT_COMMUNE_MID_MAX.get();
            return lerp(lo, hi, (ratio - 0.35) / 0.45);
        }
        return ConfigSpirit.SPIRIT_COMMUNE_LOW.get();
    }

    private static double lerp(double from, double to, double t) {
        return from + (to - from) * Math.max(0.0, Math.min(1.0, t));
    }

    public static double chunkModifier(ServerPlayer player) {
        LevelChunk chunk = player.level().getChunkAt(player.blockPosition());
        double modifier = 1.0;
        if (ChunkMiasmaData.get(chunk) > 0) {
            modifier *= ConfigSpirit.SPIRIT_COMMUNE_MIASMA_PENALTY.get();
        }
        int cap = Math.max(1, ConfigMagic.CHUNK_AMBIENT_MANA_CAP.get());
        if (ChunkManaData.available(chunk) < cap / 2) {
            modifier *= ConfigSpirit.SPIRIT_COMMUNE_LOW_MANA_PENALTY.get();
        }
        return modifier;
    }

    public static int softCap(ServerPlayer player) {
        int top = Math.max(1, ConfigSpirit.SPIRIT_COMMUNE_SOFT_CAP.get());
        int affinityMax = Math.max(1, ConfigSpirit.SPIRIT_AFFINITY_MAX.get());
        if (affinityMax <= 1) return top;
        int affinity = Math.max(1, Math.min(SpiritAffinity.get(player), affinityMax));
        return (int) Math.round(1.0 + (top - 1.0) * (affinity - 1) / (double) (affinityMax - 1));
    }

    public static double crowdingPenalty(ServerPlayer player) {
        int over = SpiritData.roster(player).size() - softCap(player);
        if (over <= 0) return 0.0;
        return over * ConfigSpirit.SPIRIT_COMMUNE_SOFT_CAP_DECAY.get();
    }

    public static double successChance(ServerPlayer player) {
        double chance = baseChance(affinityRatio(player)) * chunkModifier(player);
        return Math.max(0.0, chance - crowdingPenalty(player));
    }

    public static SpiritRank rollRank(ServerPlayer player) {
        double ratio = affinityRatio(player);
        List<SpiritRank> ranks = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        add(ranks, weights, player, SpiritRank.LESSER, ConfigSpirit.SPIRIT_COMMUNE_RATE_LESSER.get());
        add(ranks, weights, player, SpiritRank.QUASI, ConfigSpirit.SPIRIT_COMMUNE_RATE_QUASI.get());
        add(ranks, weights, player, SpiritRank.NORMAL, ConfigSpirit.SPIRIT_COMMUNE_RATE_NORMAL.get() * (1.0 + ratio));
        add(ranks, weights, player, SpiritRank.GREAT, ConfigSpirit.SPIRIT_COMMUNE_RATE_GREAT.get() * (1.0 + ratio * 2.0));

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

    private static void add(List<SpiritRank> ranks, List<Double> weights, ServerPlayer player,
                            SpiritRank rank, double weight) {
        double boosted = weight * GatheringSpirits.rankWeightMultiplier(player, rank);
        if (boosted <= 0.0) return;
        ranks.add(rank);
        weights.add(boosted);
    }

    public static MagicSchool rollSchool(ServerPlayer player) {
        List<MagicSchool> owned = new ArrayList<>();
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            if (school.acquiredBy(net.noiilive.hahueuh.capability.PlayerData.get(player))) owned.add(school);
        }
        MagicSchool[] all = MagicSchool.ELEMENTS;
        if (owned.isEmpty()) return all[player.getRandom().nextInt(all.length)];

        double chance = ConfigSpirit.SPIRIT_COMMUNE_OWNED_SCHOOL_CHANCE.get();
        if (player.getRandom().nextDouble() * 100.0 < chance) {
            return owned.get(player.getRandom().nextInt(owned.size()));
        }
        List<MagicSchool> foreign = new ArrayList<>();
        for (MagicSchool school : all) {
            if (!owned.contains(school)) foreign.add(school);
        }
        if (foreign.isEmpty()) return owned.get(player.getRandom().nextInt(owned.size()));
        return foreign.get(player.getRandom().nextInt(foreign.size()));
    }
}
