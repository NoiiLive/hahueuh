package net.noiilive.hahueuh.mixin;

import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.Lakes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerLakesBuoyancyMixin {

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void hahueuh$lakesFloatToSurface(CallbackInfo ci) {
        Lakes.tickBuoyancy((Player) (Object) this);
    }
}
