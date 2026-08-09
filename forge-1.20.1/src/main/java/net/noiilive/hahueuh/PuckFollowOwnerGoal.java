package net.noiilive.hahueuh;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Keeps Puck near his contractor, flying by preference. Hand-rolled rather than vanilla's
 * FollowOwnerGoal because that goal teleports and is written around ground pathing -- Puck should
 * drift to you through the air instead of blinking to your feet.
 */
public class PuckFollowOwnerGoal extends Goal {

    private static final double START_DISTANCE_SQR = 9.0;
    private static final double STOP_DISTANCE_SQR = 4.0;
    private static final double HOVER_HEIGHT = 0.9;
    private static final int REPATH_INTERVAL = 4;
    private static final double TELEPORT_DISTANCE_SQR = 400.0;
    private static final double SPEED_MODIFIER = 2.0;

    private final PuckEntity puck;
    private LivingEntity owner;
    private int repathCooldown;

    public PuckFollowOwnerGoal(PuckEntity puck) {
        this.puck = puck;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity candidate = puck.getOwner();
        if (candidate == null || candidate.isSpectator()) return false;
        if (candidate.level() != puck.level()) return false;
        if (puck.distanceToSqr(candidate) < START_DISTANCE_SQR) return false;
        this.owner = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return owner != null && owner.isAlive() && owner.level() == puck.level()
                && puck.distanceToSqr(owner) > STOP_DISTANCE_SQR;
    }

    @Override
    public void stop() {
        this.owner = null;
        puck.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (owner == null) return;
        puck.getLookControl().setLookAt(owner, 30.0F, 30.0F);
        if (puck.distanceToSqr(owner) > TELEPORT_DISTANCE_SQR && teleportNear(owner)) return;

        if (--repathCooldown > 0) return;
        repathCooldown = REPATH_INTERVAL;

        // Aim slightly above the owner's head so he settles around shoulder height rather than
        // burrowing toward their feet the way a ground follower would.
        // Shoulder height, not above the head: overshooting the owner made him climb, arrive, then sag
        // back down once the path completed.
        double targetY = owner.getY() + owner.getBbHeight() * HOVER_HEIGHT;
        // Path through the navigation rather than poking the move control directly: FlyingMoveControl
        // drives pitch and vertical thrust but leaves horizontal travel to the path, so setting a
        // wanted position alone made him shoot upward while barely drifting in x/z.
        if (!puck.getNavigation().moveTo(owner.getX(), targetY, owner.getZ(), SPEED_MODIFIER)) {
            puck.getMoveControl().setWantedPosition(
                    owner.getX(), targetY, owner.getZ(), SPEED_MODIFIER);
        }
    }

    /**
     * Past a certain gap, flying back is hopeless -- the owner outruns him, or a wall is in the way.
     * Blink to a free spot beside them instead, the way a tamed companion would.
     */
    private boolean teleportNear(LivingEntity owner) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double x = owner.getX() + puck.getRandom().nextInt(5) - 2;
            double y = owner.getY() + puck.getRandom().nextInt(3);
            double z = owner.getZ() + puck.getRandom().nextInt(5) - 2;
            if (!puck.level().noCollision(puck, puck.getBoundingBox()
                    .move(x - puck.getX(), y - puck.getY(), z - puck.getZ()))) continue;
            puck.moveTo(x, y, z, puck.getYRot(), puck.getXRot());
            puck.getNavigation().stop();
            return true;
        }
        return false;
    }
}
