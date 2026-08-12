package net.noiilive.hahueuh;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class AntiMalignance {

    public static final ResourceLocation PROTECTION_ID =
            new ResourceLocation(HahUeuh.MODID, "anti_malignance");

    private AntiMalignance() {}

    public static boolean heldBy(LivingEntity entity) {
        return entity != null && DivineProtections.has(entity, PROTECTION_ID);
    }

    public static boolean blocks(LivingEntity entity, MobEffectInstance instance) {
        if (instance == null || !heldBy(entity)) return false;
        return listed(instance.getEffect());
    }

    public static boolean blocks(LivingEntity entity, MobEffect effect) {
        return effect != null && heldBy(entity) && listed(effect);
    }

    public static boolean listed(MobEffect effect) {
        ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
        if (id == null) return false;
        String key = id.toString();
        for (String candidate : ConfigDivineProtection.ANTI_MALIGNANCE_EFFECTS.get()) {
            if (key.equals(candidate)) return true;
        }
        return false;
    }

    public static void purge(LivingEntity entity) {
        if (!heldBy(entity)) return;
        java.util.List<MobEffect> stale = new java.util.ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (listed(instance.getEffect())) stale.add(instance.getEffect());
        }
        for (MobEffect effect : stale) entity.removeEffect(effect);
    }
}
