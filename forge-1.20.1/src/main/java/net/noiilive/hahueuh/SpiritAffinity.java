package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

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
