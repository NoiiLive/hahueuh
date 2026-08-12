package net.noiilive.hahueuh;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public interface ProjectileTracker {

    Vec3 hahueuh$origin();

    boolean hahueuh$firstEvasionOf(int victimId);

    boolean hahueuh$gravitySuppressed();

    void hahueuh$setGravitySuppressed(boolean suppressed);

    static Vec3 originOf(Projectile projectile) {
        return projectile instanceof ProjectileTracker tracker ? tracker.hahueuh$origin() : null;
    }

    static boolean firstEvasion(Projectile projectile, int victimId) {
        return !(projectile instanceof ProjectileTracker tracker) || tracker.hahueuh$firstEvasionOf(victimId);
    }

    static boolean gravitySuppressed(Projectile projectile) {
        return projectile instanceof ProjectileTracker tracker && tracker.hahueuh$gravitySuppressed();
    }

    static void setGravitySuppressed(Projectile projectile, boolean suppressed) {
        if (projectile instanceof ProjectileTracker tracker) tracker.hahueuh$setGravitySuppressed(suppressed);
    }
}
