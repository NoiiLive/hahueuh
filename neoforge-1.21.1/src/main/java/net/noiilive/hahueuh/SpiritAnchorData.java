package net.noiilive.hahueuh;

/**
 * The spirit bound to a single anchor item, plus the mana that spirit currently holds.
 *
 * <p>Mana lives PER ANCHOR rather than per player: two lesser fire spirits in two separate crystals
 * each carry their own pool, and only the anchors a player is actually carrying can fund a spell or
 * appear on the HUD. A contract on the player is now only a record of entitlement -- the anchor is
 * where the spirit actually resides.
 *
 * @param named   the named spirit bound here, or null when this is an elemental spirit
 * @param school  the element, which for a named spirit mirrors {@link NamedSpirit#school}
 * @param rank    the grade, or null for a named spirit (which has no grade)
 * @param mana    mana currently held
 */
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

    /** Ties this anchor to one specific contracted spirit, and to whoever bound it. */
    public SpiritAnchorData identified(java.util.UUID spirit, java.util.UUID boundBy, String label) {
        return new SpiritAnchorData(named, school, rank, mana, spirit, boundBy,
                label == null ? "" : label, level, exp, renamed);
    }

    public boolean isNamed() {
        return named != null;
    }

    /** Capacity for the spirit in this anchor: flat per rank, or the named figure. */
    public int capacity() {
        return isNamed()
                ? Math.max(1, (int) Math.round(named.baseHealth * ConfigMagic.SPIRIT_MANA_PER_HEALTH_NAMED.get()))
                : SpiritMana.poolFor(rank);
    }

    /** A named spirit shapes its own magic; an elemental one contributes its rank's share. */
    public int output() {
        return isNamed()
                ? namedShare(named.outputPercent, ConfigMagic.GATE_OUTPUT_MAX.getAsInt())
                : SpiritMana.gateShare(rank, ConfigMagic.GATE_OUTPUT_MAX.getAsInt());
    }

    public int efficiency() {
        return isNamed()
                ? namedShare(named.efficiencyPercent, ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt())
                : SpiritMana.gateShare(rank, ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt());
    }

    private static int namedShare(int percent, int max) {
        return Math.max(1, Math.round(max * percent / 100.0f));
    }

    public SpiritAnchorData withMana(int value) {
        return new SpiritAnchorData(named, school, rank,
                Math.max(0, Math.min(value, capacity())), spiritId, owner, name, level, exp, renamed);
    }

    public SpiritAnchorData withLevel(int newLevel, int newExp) {
        return new SpiritAnchorData(named, school, rank, mana, spiritId, owner, name,
                Math.max(1, newLevel), Math.max(0, newExp), renamed);
    }

    /** Marks the name as the player's choice, so evolution stops appending syllables to it. */
    public SpiritAnchorData withName(String value, boolean byPlayer) {
        return new SpiritAnchorData(named, school, rank, mana, spiritId, owner,
                value == null ? "" : value, level, exp, byPlayer);
    }

    /** Promotion: the grade follows the level, so the two can never disagree. */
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
