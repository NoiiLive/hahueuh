package net.noiilive.hahueuh;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class SpiritContracts {

    public static final int SLOTS = MagicSchool.values().length * SpiritRank.values().length;

    private SpiritContracts() {}

    public static int[] empty() {
        return new int[SLOTS];
    }

    private static int index(MagicSchool school, SpiritRank rank) {
        return school.ordinal() * SpiritRank.values().length + rank.ordinal();
    }

    public static int[] normalize(int[] counts) {
        if (counts != null && counts.length == SLOTS) return counts;
        int[] fixed = empty();
        if (counts != null) System.arraycopy(counts, 0, fixed, 0, Math.min(counts.length, SLOTS));
        return fixed;
    }

    public static int count(int[] counts, MagicSchool school, SpiritRank rank) {
        return normalize(counts)[index(school, rank)];
    }

    public static int[] add(int[] counts, MagicSchool school, SpiritRank rank) {
        int[] copy = normalize(counts).clone();
        copy[index(school, rank)]++;
        return copy;
    }

    public static int[] remove(int[] counts, MagicSchool school, SpiritRank rank) {
        int[] copy = normalize(counts).clone();
        int i = index(school, rank);
        if (copy[i] <= 0) return null;
        copy[i]--;
        return copy;
    }

    public static boolean hasNamed(int mask, NamedSpirit spirit) {
        return (mask & (1 << spirit.ordinal())) != 0;
    }

    public static int withNamed(int mask, NamedSpirit spirit, boolean contracted) {
        int bit = 1 << spirit.ordinal();
        return contracted ? (mask | bit) : (mask & ~bit);
    }

    public static Component elementalName(MagicSchool school, SpiritRank rank) {
        return Component.translatable("hahueuh.spirit.elemental",
                Component.translatable(rank.translationKey),
                Component.translatable(school.translationKey));
    }

    public static List<Component> describe(int[] counts, int namedMask) {
        List<Component> list = new ArrayList<>();
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (hasNamed(namedMask, spirit)) {
                list.add(Component.translatable(spirit.translationKey));
            }
        }
        int[] safe = normalize(counts);
        for (MagicSchool school : MagicSchool.values()) {
            for (SpiritRank rank : SpiritRank.values()) {
                int amount = safe[index(school, rank)];
                if (amount <= 0) continue;
                Component name = elementalName(school, rank);
                list.add(amount == 1 ? name
                        : Component.translatable("hahueuh.spirit.stacked", name, amount));
            }
        }
        return list;
    }
}
