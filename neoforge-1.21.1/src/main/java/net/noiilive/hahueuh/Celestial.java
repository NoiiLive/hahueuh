package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class Celestial {

    public static final ResourceLocation SUN_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "sun");
    public static final ResourceLocation MOON_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "moon");

    private static final int MAX_AMPLIFIER = 255;

    private Celestial() {}

    public static boolean cycles(LivingEntity entity) {
        return !entity.level().dimensionType().hasFixedTime();
    }

    public static int bonusFor(LivingEntity entity) {
        if (entity.level().isClientSide || !cycles(entity)) return 0;
        boolean active = entity.level().isDay()
                ? DivineProtections.has(entity, SUN_ID)
                : DivineProtections.has(entity, MOON_ID);
        return active ? ConfigDivineProtection.CELESTIAL_STAT_BONUS.getAsInt() : 0;
    }

    public static MobEffectInstance adjust(LivingEntity entity, MobEffectInstance instance) {
        if (instance == null || entity.level().isClientSide) return instance;
        MobEffectCategory category = instance.getEffect().value().getCategory();
        int shift = 0;
        if (category == MobEffectCategory.BENEFICIAL && DivineProtections.has(entity, SUN_ID)) shift = 1;
        else if (category == MobEffectCategory.HARMFUL && DivineProtections.has(entity, MOON_ID)) shift = -1;
        if (shift == 0) return instance;

        int amplifier = Math.max(0, Math.min(MAX_AMPLIFIER, instance.getAmplifier() + shift));
        if (amplifier == instance.getAmplifier()) return instance;
        return new MobEffectInstance(instance.getEffect(), instance.getDuration(), amplifier,
                instance.isAmbient(), instance.isVisible(), instance.showIcon());
    }
}
