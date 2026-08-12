package net.noiilive.hahueuh.network;

import java.util.List;

public final class ClientTempStats {

    private static volatile int[] bonuses = new int[PlayerStat.ORDERED.length];

    private ClientTempStats() {}

    public static void set(List<Integer> values) {
        int[] next = new int[PlayerStat.ORDERED.length];
        for (int i = 0; i < next.length && i < values.size(); i++) next[i] = values.get(i);
        bonuses = next;
    }

    public static int bonus(PlayerStat stat) {
        int[] current = bonuses;
        int index = stat.ordinal();
        return index < current.length ? current[index] : 0;
    }

    public static void clear() {
        bonuses = new int[PlayerStat.ORDERED.length];
    }
}
