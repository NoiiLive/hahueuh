package net.noiilive.hahueuh.mixin;

import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.RidingAnimals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerRideDismountMixin {

    @Inject(method = "wantsToStopRiding", at = @At("HEAD"), cancellable = true)
    private void hahueuh$ridingAnimalsHoldMount(CallbackInfoReturnable<Boolean> cir) {
        if (RidingAnimals.suppressDismount((Player) (Object) this)) cir.setReturnValue(false);
    }
}
