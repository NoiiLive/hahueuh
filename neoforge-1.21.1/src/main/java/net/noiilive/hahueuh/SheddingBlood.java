package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class SheddingBlood {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "shedding_blood");

    private SheddingBlood() {}

    public static boolean heldBy(net.minecraft.world.entity.LivingEntity entity) {
        return DivineProtections.has(entity, PROTECTION_ID);
    }

    public static int bonusFor(net.minecraft.world.entity.LivingEntity entity) {
        if (!heldBy(entity)) return 0;
        float health = entity.getHealth();
        if (health <= 0.0f) return 0;
        float max = entity.getMaxHealth();
        float span = max - 1.0f;
        double ratio = span <= 0.0f
                ? (health <= 1.0f ? 1.0 : 0.0)
                : Math.max(0.0, Math.min(1.0, (max - health) / span));
        return (int) Math.round(ConfigDivineProtection.SHEDDING_BLOOD_MAX_BONUS.getAsInt() * ratio);
    }
}
