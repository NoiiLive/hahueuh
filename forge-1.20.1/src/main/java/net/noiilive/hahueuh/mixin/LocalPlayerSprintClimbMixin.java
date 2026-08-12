package net.noiilive.hahueuh.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.noiilive.hahueuh.SwiftRunning;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerSprintClimbMixin {

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void hahueuh$swiftRunningKeepSprint(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (self.isSprinting() || self.isSwimming() || self.isInWater()) return;
        if (self.input == null || !self.input.hasForwardImpulse()) return;
        if (self.getFoodData().getFoodLevel() <= 6 && !self.getAbilities().mayfly) return;
        if (!SwiftRunning.canClimb(self)) return;
        self.setSprinting(true);
    }
}
