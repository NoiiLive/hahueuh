package net.noiilive.hahueuh.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.noiilive.hahueuh.SwiftRunning;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityWallClimbMixin {

    @Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
    private void hahueuh$swiftRunningWallClimb(CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof Player player)) return;
        if (SwiftRunning.canClimb(player)) cir.setReturnValue(true);
    }

    @Inject(method = "handleRelativeFrictionAndCalculateMovement", at = @At("RETURN"), cancellable = true)
    private void hahueuh$swiftRunningClimbSpeed(Vec3 deltaMovement, float friction,
                                                CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof Player player)) return;
        Vec3 result = cir.getReturnValue();
        if (result == null || result.y <= 0.0) return;
        if (!SwiftRunning.canClimb(player)) return;
        double speed = SwiftRunning.climbSpeedFor(player);
        if (speed <= result.y) return;
        cir.setReturnValue(new Vec3(result.x, speed, result.z));
    }
}
