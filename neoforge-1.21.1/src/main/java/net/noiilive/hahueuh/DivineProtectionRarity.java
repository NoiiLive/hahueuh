package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;

import java.util.List;
import java.util.function.Supplier;

public enum DivineProtectionRarity {
    COMMON("common", ChatFormatting.WHITE,
            () -> ConfigDivineProtection.WEIGHT_COMMON.get(),
            () -> ConfigDivineProtection.POOL_COMMON.get()),
    RARE("rare", ChatFormatting.AQUA,
            () -> ConfigDivineProtection.WEIGHT_RARE.get(),
            () -> ConfigDivineProtection.POOL_RARE.get()),
    LEGENDARY("legendary", ChatFormatting.GOLD,
            () -> ConfigDivineProtection.WEIGHT_LEGENDARY.get(),
            () -> ConfigDivineProtection.POOL_LEGENDARY.get()),
    DIVINE("divine", ChatFormatting.LIGHT_PURPLE,
            () -> ConfigDivineProtection.WEIGHT_DIVINE.get(),
            () -> ConfigDivineProtection.POOL_DIVINE.get());

    public final String id;
    public final ChatFormatting colour;
    public final String translationKey;

    private final Supplier<Double> weight;
    private final Supplier<List<? extends String>> pool;

    DivineProtectionRarity(String id, ChatFormatting colour,
                           Supplier<Double> weight, Supplier<List<? extends String>> pool) {
        this.id = id;
        this.colour = colour;
        this.weight = weight;
        this.pool = pool;
        this.translationKey = "hahueuh.divine_protection.rarity." + id;
    }

    public double weight() {
        return Math.max(0.0, weight.get());
    }

    public List<? extends String> configuredIds() {
        return pool.get();
    }

    public static DivineProtectionRarity byId(String id) {
        for (DivineProtectionRarity rarity : values()) {
            if (rarity.id.equalsIgnoreCase(id)) return rarity;
        }
        return null;
    }
}
