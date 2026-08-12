package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.TempStatsPayload;

import java.util.ArrayList;
import java.util.List;

public final class TemporaryStats {

    private TemporaryStats() {}

    public static int bonus(IAttachmentHolder holder, PlayerStat stat) {
        if (!(holder instanceof Player)) return 0;
        int[] stored = holder.getData(ModAttachments.PLAYER_TEMP_STATS.get());
        return stored[stat.ordinal()];
    }

    public static void set(ServerPlayer player, PlayerStat stat, int amount) {
        int[] stored = player.getData(ModAttachments.PLAYER_TEMP_STATS.get());
        if (stored[stat.ordinal()] == amount) return;
        stored[stat.ordinal()] = amount;
        sync(player, stored);
        StatEffects.refresh(player);
    }

    public static void clear(ServerPlayer player) {
        int[] stored = player.getData(ModAttachments.PLAYER_TEMP_STATS.get());
        boolean changed = false;
        for (int i = 0; i < stored.length; i++) {
            if (stored[i] == 0) continue;
            stored[i] = 0;
            changed = true;
        }
        if (!changed) return;
        sync(player, stored);
        StatEffects.refresh(player);
    }

    public static void sync(ServerPlayer player) {
        sync(player, player.getData(ModAttachments.PLAYER_TEMP_STATS.get()));
    }

    private static void sync(ServerPlayer player, int[] stored) {
        List<Integer> values = new ArrayList<>(stored.length);
        for (int value : stored) values.add(value);
        PacketDistributor.sendToPlayer(player, new TempStatsPayload(values));
    }
}
