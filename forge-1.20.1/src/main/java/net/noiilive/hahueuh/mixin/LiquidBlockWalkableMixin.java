package net.noiilive.hahueuh.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.noiilive.hahueuh.Lakes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
public abstract class LiquidBlockWalkableMixin {

    @Inject(method = "getCollisionShape", at = @At("RETURN"), cancellable = true)
    private void hahueuh$lakesFullSurface(BlockState state, BlockGetter level, BlockPos pos,
                                          CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (cir.getReturnValue().isEmpty()) return;
        if (!(context instanceof EntityCollisionContext entityContext)) return;
        if (!(entityContext.getEntity() instanceof net.minecraft.world.entity.LivingEntity walker)) return;
        if (!Lakes.walksOnWater(walker)) return;
        VoxelShape full = Shapes.block();
        if (!context.isAbove(full, pos, true)) {
            cir.setReturnValue(Shapes.empty());
            return;
        }
        cir.setReturnValue(full);
    }
}
