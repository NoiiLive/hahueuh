package net.noiilive.hahueuh.mixin;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.noiilive.hahueuh.Lakes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityStandOnFluidMixin {

    @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
    private void hahueuh$lakesWalkOnWater(FluidState state, CallbackInfoReturnable<Boolean> cir) {
        if (!state.is(FluidTags.WATER)) return;
        if (Lakes.walksOnWater((LivingEntity) (Object) this)) cir.setReturnValue(true);
    }
}
