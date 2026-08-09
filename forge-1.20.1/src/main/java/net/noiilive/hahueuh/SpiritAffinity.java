package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

/**
 * A player's hidden knack for reaching spirits, rolled once and never shown in any UI -- only a
 * getter command can read it. Stored as 0 until first asked for, so the roll happens lazily rather
 * than needing a join hook.
 */
public final class SpiritAffinity {

    private SpiritAffinity() {
    }

    public static int get(ServerPlayer player) {
        int stored = net.noiilive.hahueuh.capability.PlayerData.get(player).getSpiritAffinity();
        if (stored > 0) return stored;
        int max = Math.max(1, ConfigMagic.SPIRIT_AFFINITY_MAX.get());
        int rolled = 1 + player.getRandom().nextInt(max);
        set(player, rolled);
        return rolled;
    }

    public static void set(ServerPlayer player, int value) {
        net.noiilive.hahueuh.capability.PlayerData.get(player).setSpiritAffinity(Math.max(0, value));
    }
}
