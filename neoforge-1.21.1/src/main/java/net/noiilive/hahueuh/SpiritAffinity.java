package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

public final class SpiritAffinity {

    private SpiritAffinity() {
    }

    public static int get(ServerPlayer player) {
        int stored = player.getData(ModAttachments.PLAYER_SPIRIT_AFFINITY.get());
        if (stored > 0) return stored;
        int max = Math.max(1, ConfigMagic.SPIRIT_AFFINITY_MAX.getAsInt());
        int rolled = 1 + player.getRandom().nextInt(max);
        set(player, rolled);
        return rolled;
    }

    public static void set(ServerPlayer player, int value) {
        player.setData(ModAttachments.PLAYER_SPIRIT_AFFINITY.get(), Math.max(0, value));
    }
}
