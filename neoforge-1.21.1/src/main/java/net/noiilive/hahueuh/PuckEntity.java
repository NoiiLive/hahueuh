package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PuckEntity extends TamableAnimal {

    public static final int FADE_TICKS = 10;

    private static final EntityDataAccessor<Boolean> DATA_DISSOLVING =
            SynchedEntityData.defineId(PuckEntity.class, EntityDataSerializers.BOOLEAN);

    private int dissolveTicks;

    public boolean isDissolving() {
        return this.entityData.get(DATA_DISSOLVING);
    }

    public void beginDissolve() {
        if (isDissolving()) return;
        this.entityData.set(DATA_DISSOLVING, true);
        this.dissolveTicks = 0;
    }

    public int dissolveTicks() {
        return dissolveTicks;
    }

    private static final EntityDataAccessor<Boolean> DATA_FLYING =
            SynchedEntityData.defineId(PuckEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState idleFlyAnimation = new AnimationState();
    public final AnimationState flyingAnimation = new AnimationState();
    public final AnimationState idleWalkAnimation = new AnimationState();
    public final AnimationState walkingAnimation = new AnimationState();

    public PuckEntity(EntityType<? extends PuckEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 40, true);
        this.setNoGravity(true);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, NamedSpirit.PUCK.baseHealth)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.FLYING_SPEED, 1.4)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PuckFollowOwnerGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
builder.define(DATA_DISSOLVING, false);
        builder.define(DATA_FLYING, true);
    }

    public boolean isFlyingPose() {
        return this.entityData.get(DATA_FLYING);
    }

    public void setFlyingPose(boolean flying) {
        this.entityData.set(DATA_FLYING, flying);
    }

    @Override
    public void tick() {
        super.tick();
        if (isDissolving()) {
            dissolveTicks++;
            if (!this.level().isClientSide && dissolveTicks >= FADE_TICKS) {
                SpiritRecall.forget(this);
                this.discard();
                return;
            }
        }
        if (!this.level().isClientSide) {
            SpiritRecall.noteEvery(this);
            manaBand = SpiritChatter.tick(this, NamedSpirit.PUCK, manaBand);
            setFlyingPose(!this.onGround() || this.getDeltaMovement().y > 0.01);
        } else {
            updateAnimations();
        }
    }

    private void updateAnimations() {
        boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-6;
        if (isFlyingPose()) {
            this.idleWalkAnimation.stop();
            this.walkingAnimation.stop();
            if (moving) {
                this.idleFlyAnimation.stop();
                this.flyingAnimation.startIfStopped(this.tickCount);
            } else {
                this.flyingAnimation.stop();
                this.idleFlyAnimation.startIfStopped(this.tickCount);
            }
        } else {
            this.idleFlyAnimation.stop();
            this.flyingAnimation.stop();
            if (moving) {
                this.idleWalkAnimation.stop();
                this.walkingAnimation.startIfStopped(this.tickCount);
            } else {
                this.walkingAnimation.stop();
                this.idleWalkAnimation.startIfStopped(this.tickCount);
            }
        }
    }

    private int manaBand = -1;

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return this.isOwnedBy(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (!this.isOwnedBy(player)) return InteractionResult.PASS;
        if (!player.isShiftKeyDown()) {
            if (player instanceof net.minecraft.server.level.ServerPlayer served) PuckSiphon.cycle(served);
            return InteractionResult.SUCCESS;
        }
        PuckAnchor.recall(this, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("PuckFlying", isFlyingPose());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFlyingPose(!tag.contains("PuckFlying") || tag.getBoolean("PuckFlying"));
    }
}
