package net.noiilive.hahueuh;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ArrowStriking {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "arrow_striking");

    private ArrowStriking() {}

    public static int steer(Projectile projectile, int lockedTargetId) {
        if (!(projectile.level() instanceof ServerLevel level)) return lockedTargetId;
        if (projectile.tickCount < 2) return lockedTargetId;
        if (!(projectile.getOwner() instanceof LivingEntity owner)
                || !DivineProtections.has(owner, PROTECTION_ID)
                || isExcluded(projectile)) {
            return release(projectile);
        }

        Vec3 motion = projectile.getDeltaMovement();
        double speed = motion.length();
        if (speed < 1.0e-4) return release(projectile);

        Vec3 heading = motion.normalize();
        LivingEntity target = resolveTarget(level, projectile, owner, lockedTargetId);
        if (target == null) target = findNearest(level, projectile, owner, heading);
        if (target == null) return release(projectile);

        double turn = ConfigDivineProtection.ARROW_STRIKING_TURN_RATE.get();
        Vec3 desired = target.getBoundingBox().getCenter().subtract(projectile.position()).normalize();
        Vec3 steered = heading.add(desired.subtract(heading).scale(turn)).normalize().scale(speed);
        projectile.setDeltaMovement(steered);

        if (!ProjectileTracker.gravitySuppressed(projectile) && !projectile.isNoGravity()) {
            projectile.setNoGravity(true);
            ProjectileTracker.setGravitySuppressed(projectile, true);
        }
        projectile.hasImpulse = true;
        return target.getId();
    }

    public static int release(Projectile projectile) {
        if (ProjectileTracker.gravitySuppressed(projectile)) {
            projectile.setNoGravity(false);
            ProjectileTracker.setGravitySuppressed(projectile, false);
        }
        return -1;
    }

    private static LivingEntity resolveTarget(ServerLevel level, Projectile projectile, LivingEntity owner,
                                              int lockedTargetId) {
        if (lockedTargetId < 0) return null;
        Entity entity = level.getEntity(lockedTargetId);
        if (!(entity instanceof LivingEntity living) || !isValidTarget(living, owner)) return null;
        double range = ConfigDivineProtection.ARROW_STRIKING_RANGE.get();
        if (living.distanceToSqr(projectile) > range * range) return null;
        return living;
    }

    private static LivingEntity findNearest(ServerLevel level, Projectile projectile, LivingEntity owner, Vec3 heading) {
        double range = ConfigDivineProtection.ARROW_STRIKING_RANGE.get();
        double minDot = ConfigDivineProtection.ARROW_STRIKING_FORWARD_DOT.get();
        AABB box = projectile.getBoundingBox().inflate(range);
        LivingEntity best = null;
        double bestSqr = range * range;
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, box,
                e -> isValidTarget(e, owner))) {
            double distanceSqr = candidate.distanceToSqr(projectile);
            if (distanceSqr > bestSqr) continue;
            Vec3 toTarget = candidate.getBoundingBox().getCenter().subtract(projectile.position());
            if (toTarget.lengthSqr() < 1.0e-6) continue;
            if (heading.dot(toTarget.normalize()) < minDot) continue;
            bestSqr = distanceSqr;
            best = candidate;
        }
        return best;
    }

    private static boolean isValidTarget(LivingEntity candidate, LivingEntity owner) {
        return candidate != owner && candidate.isAlive() && !candidate.isSpectator()
                && !MobMagic.isFriendlyTo(owner, candidate);
    }

    private static boolean isExcluded(Projectile projectile) {
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType());
        for (String listed : ConfigDivineProtection.ARROW_STRIKING_EXCLUDED.get()) {
            if (typeId.equals(ResourceLocation.tryParse(listed))) return true;
        }
        return false;
    }
}
