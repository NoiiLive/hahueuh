package net.noiilive.hahueuh;

/**
 * Whether a spell is within reach of the magic a player actually has.
 *
 * <p>A spirit only teaches what it can carry, so borrowed magic is gated by the lender's grade:
 * a lesser spirit opens the cheap spells of its element and nothing more. Magic held in the
 * player's OWN gate is never gated -- the tier only limits what is being lent.
 */
public final class SpiritSpellAccess {

    private SpiritSpellAccess() {
    }

    public static boolean allows(net.minecraft.world.entity.player.Player player, MagicSchool school, int spellCost) {
        if (school.acquiredNatively(net.noiilive.hahueuh.capability.PlayerData.get(player))) return true;

        int best = SpiritRoster.bestSpellCap(SpiritData.roster(player), school);
        int named = net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits();
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (spirit.commands(school) && SpiritContracts.hasNamed(named, spirit)) {
                // Named spirits count as great: they are peers of one, not a separate tier.
                best = Math.max(best, SpiritMana.spellCapFor(SpiritRank.GREAT));
            }
        }
        return spellCost <= best;
    }

    /**
     * Combined output of whatever is lending this school: the carried pool plus a bodied spirit.
     * This is the gate a borrowed cast is actually pushed through, NOT the caster's own.
     */
    public static int lentOutput(net.minecraft.server.level.ServerPlayer player, MagicSchool school) {
        int total = SpiritMana.outputOf(player, school);
        net.minecraft.world.entity.Mob bodied = SpiritAssist.findSpirit(player);
        if (bodied != null && MobMagic.hasSchool(bodied, school)) {
            total = Math.max(total, MobMagic.output(bodied));
        }
        return Math.max(1, total);
    }

    /**
     * Whether a spirit of this school is actually WITH the player: a carried anchor, or a bodied
     * spirit summoned nearby. A contract alone is not enough -- the spirit has to be present to lend
     * anything, which is the whole point of anchoring them to something you carry.
     */
    public static boolean present(net.minecraft.server.level.ServerPlayer player, MagicSchool school) {
        if (SpiritMana.spiritCount(player, school) > 0) return true;
        net.minecraft.world.entity.Mob bodied = SpiritAssist.findSpirit(player);
        return bodied != null && MobMagic.hasSchool(bodied, school);
    }

    /** The ceiling currently available for a school, for messages and greying out entries. */
    public static int ceiling(net.minecraft.world.entity.player.Player player, MagicSchool school) {
        if (school.acquiredNatively(net.noiilive.hahueuh.capability.PlayerData.get(player))) return Integer.MAX_VALUE;
        int best = SpiritRoster.bestSpellCap(SpiritData.roster(player), school);
        int named = net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits();
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (spirit.commands(school) && SpiritContracts.hasNamed(named, spirit)) {
                best = Math.max(best, SpiritMana.spellCapFor(SpiritRank.GREAT));
            }
        }
        return best;
    }
}
