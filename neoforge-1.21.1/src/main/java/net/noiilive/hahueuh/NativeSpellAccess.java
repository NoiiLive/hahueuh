package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.StatEntry;

public final class NativeSpellAccess {

    private NativeSpellAccess() {
    }

    public static int capForLevel(int level) {
        if (level >= ConfigMagic.MAGIC_SPELL_LEVEL_MASTER.getAsInt()) return ConfigMagic.MAGIC_SPELL_CAP_MASTER.getAsInt();
        if (level >= ConfigMagic.MAGIC_SPELL_LEVEL_EXPERT.getAsInt()) return ConfigMagic.MAGIC_SPELL_CAP_EXPERT.getAsInt();
        if (level >= ConfigMagic.MAGIC_SPELL_LEVEL_ADEPT.getAsInt()) return ConfigMagic.MAGIC_SPELL_CAP_ADEPT.getAsInt();
        return ConfigMagic.MAGIC_SPELL_CAP_NOVICE.getAsInt();
    }

    public static int magicLevel(Player player) {
        StatEntry entry = player.getData(ModAttachments.PLAYER_STATS.get()).get(PlayerStat.MAGIC);
        return entry == null ? 0 : entry.level();
    }

    public static int ceiling(Player player) {
        return capForLevel(magicLevel(player));
    }

    public static boolean allows(Player player, int spellCost) {
        return spellCost <= ceiling(player);
    }
}
