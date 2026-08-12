package net.noiilive.hahueuh.network;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientVisionOfLifeGlowState {
    public enum Category { HOSTILE, PASSIVE, PLAYER, WITCH_FACTOR, MANA, PROTECTION }

    private static final Set<Integer> hostile = ConcurrentHashMap.newKeySet();
    private static final Set<Integer> passive = ConcurrentHashMap.newKeySet();
    private static final Set<Integer> player = ConcurrentHashMap.newKeySet();
    private static final Set<Integer> witchFactor = ConcurrentHashMap.newKeySet();
    private static final Set<Integer> mana = ConcurrentHashMap.newKeySet();
    private static final Set<Integer> protection = ConcurrentHashMap.newKeySet();

    private ClientVisionOfLifeGlowState() {}

    public static void set(List<Integer> hostileIds, List<Integer> passiveIds, List<Integer> playerIds,
                            List<Integer> witchFactorIds, List<Integer> manaIds, List<Integer> protectionIds) {
        hostile.clear();
        hostile.addAll(hostileIds);
        passive.clear();
        passive.addAll(passiveIds);
        player.clear();
        player.addAll(playerIds);
        witchFactor.clear();
        witchFactor.addAll(witchFactorIds);
        mana.clear();
        mana.addAll(manaIds);
        protection.clear();
        protection.addAll(protectionIds);
    }

    public static Set<Integer> hostile() {
        return hostile;
    }

    public static Set<Integer> passive() {
        return passive;
    }

    public static Set<Integer> player() {
        return player;
    }

    public static Set<Integer> witchFactor() {
        return witchFactor;
    }

    public static Set<Integer> mana() {
        return mana;
    }

    public static Set<Integer> protection() {
        return protection;
    }

    public static boolean isEmpty() {
        return hostile.isEmpty() && passive.isEmpty() && player.isEmpty()
                && witchFactor.isEmpty() && mana.isEmpty() && protection.isEmpty();
    }

    public static Category categoryOf(int entityId) {
        if (witchFactor.contains(entityId)) return Category.WITCH_FACTOR;
        if (protection.contains(entityId)) return Category.PROTECTION;
        if (mana.contains(entityId)) return Category.MANA;
        if (hostile.contains(entityId)) return Category.HOSTILE;
        if (passive.contains(entityId)) return Category.PASSIVE;
        if (player.contains(entityId)) return Category.PLAYER;
        return null;
    }

    public static void clear() {
        hostile.clear();
        passive.clear();
        mana.clear();
        player.clear();
        witchFactor.clear();
        protection.clear();
    }
}
