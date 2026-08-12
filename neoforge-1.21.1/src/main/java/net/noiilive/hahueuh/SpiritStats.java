package net.noiilive.hahueuh;

import java.util.List;

public final class SpiritStats {

    public static final int FIELDS = 8;

    private SpiritStats() {}

    public static int outputFor(NamedSpirit named, SpiritRank rank) {
        int max = ConfigMagic.GATE_OUTPUT_MAX.getAsInt();
        if (named != null) return Math.max(1, Math.round(max * named.outputPercent() / 100.0f));
        return rank == null ? 0 : SpiritMana.gateShare(rank, max);
    }

    public static int efficiencyFor(NamedSpirit named, SpiritRank rank) {
        int max = ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt();
        if (named != null) return Math.max(1, Math.round(max * named.efficiencyPercent() / 100.0f));
        return rank == null ? 0 : SpiritMana.gateShare(rank, max);
    }

    public static void append(List<Integer> out, MagicSchool school, SpiritRank rank, NamedSpirit named,
                              int level, int exp) {
        out.add(school == null ? -1 : school.ordinal());
        out.add(rank == null ? -1 : rank.ordinal());
        out.add(level);
        out.add(SpiritLevels.maxLevel());
        out.add(exp);
        out.add(SpiritLevels.progressPerLevel());
        out.add(outputFor(named, rank));
        out.add(efficiencyFor(named, rank));
    }
}
