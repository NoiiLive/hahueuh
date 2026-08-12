package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class LightningCloud {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "lightning_cloud");

    private LightningCloud() {}

    public static boolean shelters(Entity entity) {
        return entity instanceof net.minecraft.world.entity.LivingEntity living
                && DivineProtections.has(living, PROTECTION_ID);
    }

    public static boolean isLightning(DamageSource source) {
        return source.is(DamageTypeTags.IS_LIGHTNING);
    }
}
