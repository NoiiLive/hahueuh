package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

public final class SpiritAffinity {

    private SpiritAffinity() {
    }

    public static int get(ServerPlayer player) {
        int max = Math.max(1, ConfigSpirit.SPIRIT_AFFINITY_MAX.getAsInt());
        int stored = player.getData(ModAttachments.PLAYER_SPIRIT_AFFINITY.get());
        if (stored <= 0) {
            stored = 1 + player.getRandom().nextInt(max);
            set(player, stored);
        }
        if (OdLagna.heldBy(player)) return 1;
        return GatheringSpirits.heldBy(player) ? max : stored;
    }

    public static void reroll(ServerPlayer player) {
        set(player, 0);
        get(player);
    }

    public static void set(ServerPlayer player, int value) {
        player.setData(ModAttachments.PLAYER_SPIRIT_AFFINITY.get(), Math.max(0, value));
    }
}
