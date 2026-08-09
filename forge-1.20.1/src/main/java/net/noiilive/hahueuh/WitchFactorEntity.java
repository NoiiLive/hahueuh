package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.noiilive.hahueuh.capability.MobWitchFactorData;
import net.noiilive.hahueuh.capability.ModCapabilities;
import net.noiilive.hahueuh.network.GreedVariant;
import net.noiilive.hahueuh.network.SlothVariant;
import net.noiilive.hahueuh.network.WitchFactorAuthority;
import net.noiilive.hahueuh.snapshot.PlayerAuthorityManager;

import java.util.EnumSet;
import java.util.UUID;

public final class WitchFactorEntity extends PathfinderMob {
    private static final EntityDataAccessor<Byte> DATA_FLAGS_ID =
            SynchedEntityData.defineId(WitchFactorEntity.class, EntityDataSerializers.BYTE);
    private static final String NBT_ASSIGNED_AUTHORITY = "AssignedAuthority";
    private static final double MOB_SCAN_RADIUS = 128.0;

    private WitchFactorAuthority assignedAuthority = WitchFactorAuthority.NONE;
    private UUID targetUuid;

    public WitchFactorEntity(EntityType<? extends WitchFactorEntity> entityType, Level level) {
        super(entityType, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.13)
                .add(Attributes.FOLLOW_RANGE, 256.0);
    }

    public WitchFactorAuthority getAssignedAuthority() {
        return assignedAuthority;
    }

    public void setAssignedAuthority(WitchFactorAuthority authority) {
        this.assignedAuthority = authority == null ? WitchFactorAuthority.NONE : authority;
    }

    @Override
    public boolean isInvisible() {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            spawnVisionOfLifeParticles();
        } else {
            setClimbing(this.horizontalCollision);
        }
    }

    private void spawnVisionOfLifeParticles() {
        if (net.noiilive.hahueuh.network.ClientVisionOfLifeGlowState.categoryOf(getId()) == null) return;
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(net.minecraft.core.particles.ParticleTypes.PORTAL,
                    getRandomX(0.5), getRandomY() - 0.25, getRandomZ(0.5),
                    (this.random.nextDouble() - 0.5) * 2.0, -this.random.nextDouble(), (this.random.nextDouble() - 0.5) * 2.0);
        }
    }

    @Override
    public boolean onClimbable() {
        return isClimbing();
    }

    public boolean isClimbing() {
        return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
    }

    public void setClimbing(boolean climbing) {
        byte flags = this.entityData.get(DATA_FLAGS_ID);
        flags = climbing ? (byte) (flags | 1) : (byte) (flags & -2);
        this.entityData.set(DATA_FLAGS_ID, flags);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SeekCompatiblePlayerGoal());
    }

    private int scoreOf(UUID uuid) {
        return switch (assignedAuthority) {
            case SLOTH -> HahUeuh.SLOTH_COMPAT.getScore(uuid);
            case GREED -> HahUeuh.GREED_COMPAT.getScore(uuid);
            case NONE -> 0;
        };
    }

    private LivingEntity findMostCompatibleTarget() {
        if (assignedAuthority == WitchFactorAuthority.NONE || !(level() instanceof ServerLevel serverLevel)) return null;
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();

        LivingEntity best = null;
        int bestScore = Integer.MIN_VALUE;
        double bestDistSqr = Double.MAX_VALUE;
        for (ServerPlayer candidate : serverLevel.getServer().getPlayerList().getPlayers()) {
            // The player list is server-wide. A candidate in another dimension cannot be pathed to, so
            // letting one win the slot leaves the witch factor idling while a local player is ignored.
            if (candidate.level() != serverLevel) continue;
            UUID candidateUuid = candidate.getUUID();
            boolean eligible = switch (assignedAuthority) {
                case SLOTH -> am.canUseSloth(candidateUuid) && !am.hasWitchFactorSloth(candidateUuid);
                case GREED -> am.canUseGreed(candidateUuid) && !am.hasWitchFactorGreed(candidateUuid);
                case NONE -> false;
            };
            if (eligible && !am.isSageCandidate(candidateUuid) && am.hasOtherWitchFactor(candidateUuid, assignedAuthority)) {
                eligible = false;
            }
            if (!eligible) continue;

            int score = scoreOf(candidate.getUUID());
            double distSqr = candidate.distanceToSqr(this);
            if (isBetterTarget(score, distSqr, best, bestScore, bestDistSqr)) {
                best = candidate;
                bestScore = score;
                bestDistSqr = distSqr;
            }
        }

        if (ConfigMain.MOB_WITCH_FACTORS_ENABLED.get()) {
            for (LivingEntity mob : serverLevel.getEntitiesOfClass(LivingEntity.class,
                    getBoundingBox().inflate(MOB_SCAN_RADIUS),
                    e -> e.isAlive() && MobWitchFactor.isEligibleMobType(e)
                            && MobWitchFactor.skyGateAllows(serverLevel, e.blockPosition())
                            && MobWitchFactorData.get(e).getAuthority() == WitchFactorAuthority.NONE)) {
                switch (assignedAuthority) {
                    case SLOTH -> HahUeuh.SLOTH_COMPAT.ensureStartingScore(mob.getUUID());
                    case GREED -> HahUeuh.GREED_COMPAT.ensureStartingScore(mob.getUUID());
                    case NONE -> {}
                }
                int score = scoreOf(mob.getUUID());
                double distSqr = mob.distanceToSqr(this);
                if (isBetterTarget(score, distSqr, best, bestScore, bestDistSqr)) {
                    best = mob;
                    bestScore = score;
                    bestDistSqr = distSqr;
                }
            }
        }
        return best;
    }

    /**
     * Equal compatibility is the normal case once several players are maxed out, so ties break on
     * distance. Comparing score alone let the player list's join order decide every tie, which meant
     * one player was hunted forever and every other maxed player was silently never sought.
     */
    private static boolean isBetterTarget(int score, double distSqr, LivingEntity best,
                                          int bestScore, double bestDistSqr) {
        if (best == null) return true;
        if (score != bestScore) return score > bestScore;
        return distSqr < bestDistSqr;
    }

    private final class SeekCompatiblePlayerGoal extends Goal {
        private LivingEntity target;
        private int retargetCooldown;

        SeekCompatiblePlayerGoal() {
            setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public boolean canUse() {
            target = findMostCompatibleTarget();
            retargetCooldown = 0;
            WitchFactorEntity.this.targetUuid = target == null ? null : target.getUUID();
            return target != null;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive() && findMostCompatibleTarget() != null;
        }

        @Override
        public void stop() {
            target = null;
            WitchFactorEntity.this.targetUuid = null;
            getNavigation().stop();
        }

        @Override
        public void tick() {
            if (retargetCooldown-- <= 0) {
                retargetCooldown = ConfigMain.WITCH_FACTOR_RETARGET_SECONDS.get() * 20;
                target = findMostCompatibleTarget();
                WitchFactorEntity.this.targetUuid = target == null ? null : target.getUUID();
            }
            if (target != null) {
                double speed = ConfigMain.WITCH_FACTOR_SPEED.get();
                // A full path is only found within pathfinding range; past that createPath returns null
                // and the witch factor simply stands still, which reads as "it never came for me".
                // Fall back to closing the gap by hand until a real path becomes possible.
                if (!getNavigation().moveTo(target, speed)) {
                    net.minecraft.world.phys.Vec3 step = position().add(
                            target.position().subtract(position()).normalize().scale(8.0));
                    if (!getNavigation().moveTo(step.x, step.y, step.z, speed)) {
                        getMoveControl().setWantedPosition(step.x, step.y, step.z, speed);
                    }
                    getLookControl().setLookAt(target, 30.0F, 30.0F);
                }
                if (!(target instanceof Player)
                        && WitchFactorEntity.this.getBoundingBox().intersects(target.getBoundingBox())) {
                    WitchFactorEntity.this.absorbMob(target);
                }
            }
        }
    }

    @Override
    public void playerTouch(Player player) {
        super.playerTouch(player);
        if (assignedAuthority == WitchFactorAuthority.NONE || isRemoved()) return;
        if (level().isClientSide || !(player instanceof ServerPlayer target)) return;
        if (targetUuid == null || !targetUuid.equals(target.getUUID())) return;

        WitchFactorGrant.grant(target, assignedAuthority);
        target.displayClientMessage(Component.translatable("hahueuh.message.witch_factor_absorbed",
                Component.translatable(assignedAuthority.translationKey)).withStyle(ChatFormatting.LIGHT_PURPLE), true);

        HahUeuh.MOB_WITCH_FACTOR.unregisterWandering(this);
        discard();
    }

    private void absorbMob(LivingEntity mob) {
        if (assignedAuthority == WitchFactorAuthority.NONE || isRemoved()) return;
        if (level().isClientSide || !(mob instanceof Mob target)
                || targetUuid == null || !targetUuid.equals(target.getUUID())) return;

        MobWitchFactorData data = target.getCapability(ModCapabilities.MOB_WITCH_FACTOR).orElse(null);
        if (data == null || data.getAuthority() != WitchFactorAuthority.NONE) return;

        data.setAuthority(assignedAuthority);
        data.setVariant(switch (assignedAuthority) {
            case SLOTH -> SlothVariant.randomForMob(target.getRandom()).id;
            case GREED -> GreedVariant.randomForMob(target.getRandom()).id;
            case NONE -> "";
        });
        target.setPersistenceRequired();
        HahUeuh.MOB_WITCH_FACTOR.registerMobHolder(target.getUUID(), assignedAuthority);
        HahUeuh.MOB_WITCH_FACTOR.unregisterWandering(this);
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(NBT_ASSIGNED_AUTHORITY, assignedAuthority.id);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(NBT_ASSIGNED_AUTHORITY, Tag.TAG_STRING)) {
            assignedAuthority = WitchFactorAuthority.byId(tag.getString(NBT_ASSIGNED_AUTHORITY));
        }
    }
}
