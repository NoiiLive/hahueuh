package net.noiilive.hahueuh;

public final class SpiritSpellAccess {

    private SpiritSpellAccess() {
    }

    public static boolean allows(net.minecraft.world.entity.player.Player player, MagicSchool school, int spellCost) {
        return spellCost <= ceiling(player, school);
    }

    public static int lentOutput(net.minecraft.server.level.ServerPlayer player, MagicSchool school) {
        int total = SpiritMana.outputOf(player, school);
        net.minecraft.world.entity.Mob bodied = SpiritAssist.findSpirit(player);
        if (bodied != null && MobMagic.hasSchool(bodied, school)) {
            total = Math.max(total, SpiritAssist.outputFor(bodied, school));
        }
        return Math.max(1, total);
    }

    public static boolean present(net.minecraft.server.level.ServerPlayer player, MagicSchool school) {
        if (SpiritMana.spiritCount(player, school) > 0) return true;
        net.minecraft.world.entity.Mob bodied = SpiritAssist.findSpirit(player);
        return bodied != null && MobMagic.hasSchool(bodied, school);
    }

    public static int ceiling(net.minecraft.world.entity.player.Player player, MagicSchool school) {
        int best = school.acquiredNatively(net.noiilive.hahueuh.capability.PlayerData.get(player))
                ? NativeSpellAccess.ceiling(player) : 0;
        best = Math.max(best, SpiritRoster.bestSpellCap(SpiritData.roster(player), school));
        best = Math.max(best, TempSpirits.bestSpellCap(player, school));
        int named = net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits();
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (spirit.commands(school) && SpiritContracts.hasNamed(named, spirit)) {
                best = Math.max(best, SpiritMana.spellCapFor(spirit.rankFor(school)));
            }
        }
        return best;
    }
}
