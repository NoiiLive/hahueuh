package net.noiilive.hahueuh.mixin;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.noiilive.hahueuh.ArrowStriking;
import net.noiilive.hahueuh.ProjectileTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class ProjectileMixin implements ProjectileTracker {

    @Unique
    private int hahueuh$homingTargetId = -1;

    @Unique
    private int hahueuh$evadedBy = -1;

    @Unique
    private Vec3 hahueuh$originPos;

    @Unique
    private Vec3 hahueuh$lastPos;

    @Unique
    private boolean hahueuh$gravityHeld;

    @Override
    public Vec3 hahueuh$origin() {
        return hahueuh$originPos;
    }

    @Override
    public boolean hahueuh$gravitySuppressed() {
        return hahueuh$gravityHeld;
    }

    @Override
    public void hahueuh$setGravitySuppressed(boolean suppressed) {
        hahueuh$gravityHeld = suppressed;
    }

    @Override
    public boolean hahueuh$firstEvasionOf(int victimId) {
        if (hahueuh$evadedBy == victimId) return false;
        hahueuh$evadedBy = victimId;
        return true;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hahueuh$projectileTick(CallbackInfo ci) {
        Projectile self = (Projectile) (Object) this;
        Vec3 pos = self.position();
        if (hahueuh$originPos == null) hahueuh$originPos = pos;
        boolean moving = hahueuh$lastPos == null || pos.distanceToSqr(hahueuh$lastPos) > 1.0e-6;
        hahueuh$lastPos = pos;
        if (moving) {
            hahueuh$homingTargetId = ArrowStriking.steer(self, hahueuh$homingTargetId);
        } else {
            ArrowStriking.release(self);
            hahueuh$homingTargetId = -1;
        }
    }
}
