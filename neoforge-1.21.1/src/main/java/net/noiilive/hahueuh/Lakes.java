package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Lakes {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "lakes");

    private static final double RISE_SPEED = 0.18;

    private Lakes() {}

    public static boolean walksOnWater(net.minecraft.world.entity.LivingEntity entity) {
        if (entity.isShiftKeyDown() || entity.isSpectator()) return false;
        if (entity.isEyeInFluid(FluidTags.WATER)) return false;
        return DivineProtections.has(entity, PROTECTION_ID);
    }

    public static void tickBuoyancy(Player player) {
        if (player.isShiftKeyDown() || player.isSpectator() || player.isPassenger()) return;
        if (!player.isInWater() || !DivineProtections.has(player, PROTECTION_ID)) return;
        Vec3 motion = player.getDeltaMovement();
        if (motion.y < RISE_SPEED) player.setDeltaMovement(motion.x, RISE_SPEED, motion.z);
        player.resetFallDistance();
    }
}
