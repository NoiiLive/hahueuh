package net.noiilive.hahueuh.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.noiilive.hahueuh.ConfigDivineProtection;
import net.noiilive.hahueuh.network.ClientSwiftRunningState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererClimbTiltMixin {

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void hahueuh$swiftRunningClimbTilt(AbstractClientPlayer entity, PoseStack poseStack, float bob,
                                               float yBodyRot, float partialTick, float scale, CallbackInfo ci) {
        float progress = ClientSwiftRunningState.tiltOf(entity.getId(), partialTick);
        if (progress <= 0.0f) return;
        double degrees = ConfigDivineProtection.SWIFT_RUNNING_TILT_DEGREES.get();
        if (Math.abs(degrees) < 1.0e-4) return;
        poseStack.mulPose(Axis.XP.rotationDegrees((float) (degrees * progress)));
    }
}
