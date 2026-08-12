package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.network.ModNetworking;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.TempStatsPacket;

import java.util.ArrayList;
import java.util.List;

public final class TemporaryStats {

    private TemporaryStats() {}

    public static int bonus(PlayerData data, PlayerStat stat) {
        return data == null ? 0 : data.getTempStat(stat.ordinal());
    }

    public static void set(ServerPlayer player, PlayerStat stat, int amount) {
        PlayerData data = PlayerData.get(player);
        if (data == null || data.getTempStat(stat.ordinal()) == amount) return;
        data.setTempStat(stat.ordinal(), amount);
        sync(player, data);
        StatEffects.refresh(player);
    }

    public static void clear(ServerPlayer player) {
        PlayerData data = PlayerData.get(player);
        if (data == null) return;
        boolean changed = false;
        for (PlayerStat stat : PlayerStat.ORDERED) {
            if (data.getTempStat(stat.ordinal()) == 0) continue;
            data.setTempStat(stat.ordinal(), 0);
            changed = true;
        }
        if (!changed) return;
        sync(player, data);
        StatEffects.refresh(player);
    }

    public static void sync(ServerPlayer player) {
        sync(player, PlayerData.get(player));
    }

    private static void sync(ServerPlayer player, PlayerData data) {
        if (data == null) return;
        List<Integer> values = new ArrayList<>();
        for (PlayerStat stat : PlayerStat.ORDERED) values.add(data.getTempStat(stat.ordinal()));
        ModNetworking.sendToPlayer(player, new TempStatsPacket(values));
    }
}
