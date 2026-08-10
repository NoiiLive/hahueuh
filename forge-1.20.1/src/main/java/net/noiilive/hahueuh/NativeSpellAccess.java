package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.StatEntry;

public final class NativeSpellAccess {

    private NativeSpellAccess() {
    }

    public static int capForLevel(int level) {
        if (level >= ConfigMagic.MAGIC_SPELL_LEVEL_MASTER.get()) return ConfigMagic.MAGIC_SPELL_CAP_MASTER.get();
        if (level >= ConfigMagic.MAGIC_SPELL_LEVEL_EXPERT.get()) return ConfigMagic.MAGIC_SPELL_CAP_EXPERT.get();
        if (level >= ConfigMagic.MAGIC_SPELL_LEVEL_ADEPT.get()) return ConfigMagic.MAGIC_SPELL_CAP_ADEPT.get();
        return ConfigMagic.MAGIC_SPELL_CAP_NOVICE.get();
    }

    public static int magicLevel(Player player) {
        StatEntry entry = PlayerData.get(player).getStats().get(PlayerStat.MAGIC);
        return entry == null ? 0 : entry.level();
    }

    public static int ceiling(Player player) {
        return capForLevel(magicLevel(player));
    }

    public static boolean allows(Player player, int spellCost) {
        return spellCost <= ceiling(player);
    }
}
