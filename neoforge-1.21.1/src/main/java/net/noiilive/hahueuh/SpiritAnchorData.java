package net.noiilive.hahueuh;

public record SpiritAnchorData(NamedSpirit named, MagicSchool school, SpiritRank rank, int mana,
                               java.util.UUID spiritId, java.util.UUID owner, String name,
                               int level, int exp, boolean renamed) {

    public static SpiritAnchorData elemental(MagicSchool school, SpiritRank rank, int mana) {
        return new SpiritAnchorData(null, school, rank, Math.max(0, mana), null, null, "",
                SpiritLevels.floorFor(rank), 0, false);
    }

    public static SpiritAnchorData named(NamedSpirit spirit, int mana) {
        return new SpiritAnchorData(spirit, spirit.school, null, Math.max(0, mana), null, null, "",
                SpiritLevels.maxLevel(), 0, false);
    }

    public SpiritAnchorData identified(java.util.UUID spirit, java.util.UUID boundBy, String label) {
        return new SpiritAnchorData(named, school, rank, mana, spirit, boundBy,
                label == null ? "" : label, level, exp, renamed);
    }

    public boolean isNamed() {
        return named != null;
    }

    public int capacity() {
        return isNamed()
                ? Math.max(1, (int) Math.round(named.baseHealth * ConfigSpirit.SPIRIT_MANA_PER_HEALTH_NAMED.get()))
                : SpiritMana.poolFor(rank);
    }

    public int output() {
        return isNamed()
                ? namedShare(named.outputPercent(), ConfigMagic.GATE_OUTPUT_MAX.getAsInt())
                : SpiritMana.gateShare(rank, ConfigMagic.GATE_OUTPUT_MAX.getAsInt());
    }

    public int efficiency() {
        return isNamed()
                ? namedShare(named.efficiencyPercent(), ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt())
                : SpiritMana.gateShare(rank, ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt());
    }

    private static int namedShare(int percent, int max) {
        return Math.max(1, Math.round(max * percent / 100.0f));
    }

    public int overchargeCeiling() {
        int cap = capacity();
        return cap + (int) Math.round(cap * ConfigMagic.OVERCHARGE_FREE_HEADROOM_PERCENT.get() / 100.0);
    }

    public SpiritAnchorData withMana(int value) {
        int max = isNamed() ? overchargeCeiling() : capacity();
        return new SpiritAnchorData(named, school, rank,
                Math.max(0, Math.min(value, max)), spiritId, owner, name, level, exp, renamed);
    }

    public SpiritAnchorData withLevel(int newLevel, int newExp) {
        return new SpiritAnchorData(named, school, rank, mana, spiritId, owner, name,
                Math.max(1, newLevel), Math.max(0, newExp), renamed);
    }

    public SpiritAnchorData withName(String value, boolean byPlayer) {
        return new SpiritAnchorData(named, school, rank, mana, spiritId, owner,
                value == null ? "" : value, level, exp, byPlayer);
    }

    public SpiritAnchorData withRank(SpiritRank newRank) {
        if (isNamed() || newRank == rank) return this;
        return new SpiritAnchorData(named, school, newRank, mana, spiritId, owner, name, level, exp, renamed);
    }

    public net.minecraft.network.chat.Component displayName() {
        if (!name.isEmpty()) return net.minecraft.network.chat.Component.literal(name);
        return isNamed()
                ? net.minecraft.network.chat.Component.translatable(named.translationKey)
                : SpiritContracts.elementalName(school, rank);
    }
}
