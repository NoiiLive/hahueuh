package net.noiilive.hahueuh.network;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientSwordSaintGlowState {

    private static final Set<Integer> tracked = ConcurrentHashMap.newKeySet();

    private ClientSwordSaintGlowState() {}

    public static void set(List<Integer> entityIds) {
        tracked.clear();
        tracked.addAll(entityIds);
    }

    public static Set<Integer> tracked() {
        return tracked;
    }

    public static boolean isEmpty() {
        return tracked.isEmpty();
    }

    public static void clear() {
        tracked.clear();
    }
}
