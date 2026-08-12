package net.noiilive.hahueuh;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public final class ArrowEvasion {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "arrow_evasion");

    private ArrowEvasion() {}

    public static boolean evades(Projectile projectile, Entity struck) {
        if (!(struck instanceof LivingEntity victim)) return false;
        if (!(projectile.level() instanceof ServerLevel level)) return false;
        if (!DivineProtections.has(victim, PROTECTION_ID)) return false;
        if (projectile.getOwner() == victim) return false;
        if (Initiative.strikeGuaranteed(projectile.getOwner())) return false;
        if (isExcluded(projectile)) return false;
        if (isPointBlank(projectile, victim)) return false;

        if (ProjectileTracker.firstEvasion(projectile, victim.getId())) dashAside(level, victim, projectile);
        return true;
    }

    private static void dashAside(ServerLevel level, LivingEntity victim, Projectile projectile) {
        Vec3 flight = projectile.getDeltaMovement();
        Vec3 side = new Vec3(-flight.z, 0.0, flight.x);
        if (side.lengthSqr() < 1.0e-6) side = new Vec3(1.0, 0.0, 0.0);
        side = side.normalize();

        Vec3 motion = victim.getDeltaMovement();
        double lean = side.x * motion.x + side.z * motion.z;
        if (Math.abs(lean) > 1.0e-3) {
            if (lean < 0.0) side = side.scale(-1.0);
        } else if (side.dot(victim.position().subtract(projectile.position())) < 0.0) {
            side = side.scale(-1.0);
        }

        double strength = ConfigDivineProtection.ARROW_EVASION_DASH_STRENGTH.get();
        victim.setDeltaMovement(motion.x + side.x * strength, motion.y, motion.z + side.z * strength);
        victim.hurtMarked = true;

        playEvasion(level, victim);
    }

    private static boolean isPointBlank(Projectile projectile, LivingEntity victim) {
        Vec3 origin = ProjectileTracker.originOf(projectile);
        if (origin == null) return true;
        double limit = ConfigDivineProtection.ARROW_EVASION_POINT_BLANK.get();
        return origin.distanceToSqr(victim.position()) <= limit * limit;
    }

    private static void playEvasion(ServerLevel level, LivingEntity victim) {
        level.sendParticles(ParticleTypes.POOF,
                victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(),
                6, victim.getBbWidth() * 0.4, 0.3, victim.getBbWidth() * 0.4, 0.01);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6f, 1.6f);
    }

    private static boolean isExcluded(Projectile projectile) {
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType());
        for (String listed : ConfigDivineProtection.ARROW_EVASION_EXCLUDED.get()) {
            if (typeId.equals(ResourceLocation.tryParse(listed))) return true;
        }
        return false;
    }
}
