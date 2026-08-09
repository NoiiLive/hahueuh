package net.noiilive.hahueuh.network;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ClientVisionOfLifeManaState {

    public record Reading(int current, int max) {}

    private static final Map<Integer, Reading> READINGS = new HashMap<>();

    private ClientVisionOfLifeManaState() {}

    public static void set(List<Integer> ids, List<Integer> current, List<Integer> max) {
        READINGS.clear();
        int count = Math.min(ids.size(), Math.min(current.size(), max.size()));
        for (int i = 0; i < count; i++) {
            READINGS.put(ids.get(i), new Reading(current.get(i), max.get(i)));
        }
    }

    public static Reading of(int entityId) {
        return READINGS.get(entityId);
    }

    public static void clear() {
        READINGS.clear();
    }
}
