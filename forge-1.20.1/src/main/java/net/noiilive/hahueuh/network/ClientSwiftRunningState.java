package net.noiilive.hahueuh.network;

import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ClientSwiftRunningState {

    private static final class Tilt {
        float previous;
        float current;
    }

    private static volatile boolean atPeak;
    private static final Set<Integer> climbing = new HashSet<>();
    private static final Map<Integer, Tilt> tilts = new HashMap<>();

    private ClientSwiftRunningState() {}

    public static void set(boolean value) {
        atPeak = value;
    }

    public static boolean isAtPeak() {
        return atPeak;
    }

    public static void setClimbing(List<Integer> entityIds) {
        synchronized (climbing) {
            climbing.clear();
            climbing.addAll(entityIds);
        }
    }

    public static boolean isClimbing(int entityId) {
        synchronized (climbing) {
            return climbing.contains(entityId);
        }
    }

    public static void advanceTilts(float step) {
        Set<Integer> active;
        synchronized (climbing) {
            active = new HashSet<>(climbing);
        }
        tilts.entrySet().removeIf(entry -> {
            Tilt tilt = entry.getValue();
            tilt.previous = tilt.current;
            if (active.contains(entry.getKey())) {
                tilt.current = Math.min(1.0f, tilt.current + step);
                return false;
            }
            tilt.current = Math.max(0.0f, tilt.current - step);
            return tilt.current <= 0.0f && tilt.previous <= 0.0f;
        });
        for (Integer id : active) {
            if (!tilts.containsKey(id)) {
                Tilt tilt = new Tilt();
                tilt.current = Math.min(1.0f, step);
                tilts.put(id, tilt);
            }
        }
    }

    public static float tiltOf(int entityId, float partialTick) {
        Tilt tilt = tilts.get(entityId);
        if (tilt == null) return 0.0f;
        return Mth.lerp(partialTick, tilt.previous, tilt.current);
    }

    public static void clear() {
        atPeak = false;
        synchronized (climbing) {
            climbing.clear();
        }
        tilts.clear();
    }
}
