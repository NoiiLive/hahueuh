package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class FirstSight {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "first_sight");

    private FirstSight() {}

    public static boolean evades(LivingEntity victim, DamageSource source) {
        if (victim.level().isClientSide) return false;
        if (!DivineProtections.has(victim, PROTECTION_ID)) return false;
        if (!isDodgeable(source)) return false;
        if (AttackMemory.knows(victim, source)) return false;
        if (!canMove(victim)) return false;
        AttackMemory.remember(victim, source);
        return true;
    }

    public static boolean isDodgeable(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker == null) return false;
        return !isInescapable(source);
    }

    public static boolean isInescapable(DamageSource source) {
        return source.getDirectEntity() instanceof BlackHoleEntity;
    }

    public static boolean canMove(LivingEntity victim) {
        if (HahUeuh.CRYSTALLIZE.isCrystallized(victim.getUUID())) return false;
        if (HahUeuh.OL_SHAMAK.isSealed(victim)) return false;
        MobEffectInstance slowness = victim.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        int cap = ConfigDivineProtection.FIRST_SIGHT_SLOWNESS_LIMIT.getAsInt();
        return slowness == null || slowness.getAmplifier() + 1 < cap;
    }
}
