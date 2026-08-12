package net.noiilive.hahueuh.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.SwiftRunning;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityClimbAnimationMixin {

    @ModifyVariable(method = "calculateEntityAnimation", at = @At("HEAD"), argsOnly = true)
    private boolean hahueuh$swiftRunningClimbLimbSwing(boolean includeHeight) {
        if (includeHeight) return true;
        if (!((Object) this instanceof Player player)) return false;
        return SwiftRunning.isClimbingVisually(player);
    }
}
