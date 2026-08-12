package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;


public final class SecondComing {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "second_coming");

    private SecondComing() {}

    public static boolean dodges(LivingEntity victim, DamageSource source) {
        if (victim.level().isClientSide) return false;
        if (!DivineProtections.has(victim, PROTECTION_ID)) return false;
        if (!FirstSight.isDodgeable(source) || !FirstSight.canMove(victim)) return false;
        return AttackMemory.knows(victim, source);
    }

    public static void resolve(LivingEntity victim, DamageSource source, boolean landed) {
        if (landed && FirstSight.isDodgeable(source) && remembers(victim)) {
            AttackMemory.remember(victim, source);
        } else if (remembers(victim)) {
            AttackMemory.touch(victim);
        }
        if (source.getEntity() instanceof LivingEntity attacker && remembers(attacker)) {
            AttackMemory.touch(attacker);
        }
    }

    private static boolean remembers(LivingEntity entity) {
        return DivineProtections.has(entity, PROTECTION_ID)
                || DivineProtections.has(entity, FirstSight.PROTECTION_ID);
    }
}
