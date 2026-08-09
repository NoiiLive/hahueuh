package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class BeatriceEntity extends TamableAnimal implements ContractedSpirit {

    @Override
    public SpiritRank spiritGrade() {
        return null;
    }

    private static final EntityDataAccessor<Boolean> DATA_SITTING =
            SynchedEntityData.defineId(BeatriceEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SIPHON =
            SynchedEntityData.defineId(BeatriceEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState idleAnimation = new AnimationState();
    public final AnimationState sitAnimation = new AnimationState();

    public BeatriceEntity(EntityType<? extends BeatriceEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, NamedSpirit.BEATRICE.baseHealth)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.FollowOwnerGoal(
                this, 1.0, 6.0F, 2.0F));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        // Standard tamed-companion targeting, the same set wolves use: defend the owner, join their
        // fights, and retaliate. Without these she has no target and so never casts.
        this.targetSelector.addGoal(1,
                new net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2,
                new net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3,
                new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SITTING, false);
        builder.define(DATA_SIPHON, true);
    }

    @Override
    public void setInSittingPose(boolean sitting) {
        super.setInSittingPose(sitting);
        this.entityData.set(DATA_SITTING, sitting);
    }

    public boolean isSittingPose() {
        return this.entityData.get(DATA_SITTING);
    }

    public boolean isSiphonAllowed() {
        return this.entityData.get(DATA_SIPHON);
    }

    public void setSiphonAllowed(boolean allowed) {
        this.entityData.set(DATA_SIPHON, allowed);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.tickCount % 40 == 0 && this.getOwnerUUID() != null) {
                MinecraftServer server = this.level().getServer();
                if (server != null) {
                    SpiritRevocations revocations = SpiritRevocations.get(server);
                    if (revocations.isRevoked(this.getOwnerUUID())) {
                        revocations.clear(this.getOwnerUUID());
                        this.discard();
                        return;
                    }
                    net.minecraft.server.level.ServerPlayer owner =
                            server.getPlayerList().getPlayer(this.getOwnerUUID());
                    if (owner != null && !SpiritArts.holdsNamed(owner, NamedSpirit.BEATRICE)) {
                        this.discard();
                        return;
                    }
                }
            }
        }
        if (!this.level().isClientSide && this.tickCount % 20 == 0) {
            tryTeleportToContractor();
        }
        if (this.level().isClientSide) {
            if (isSittingPose()) {
                this.idleAnimation.stop();
                this.sitAnimation.startIfStopped(this.tickCount);
            } else {
                this.sitAnimation.stop();
                this.idleAnimation.startIfStopped(this.tickCount);
            }
        }
    }

    /** Tamed-companion behaviour: rejoin the contractor when left behind, unless told to stay. */
    private void tryTeleportToContractor() {
        if (this.isOrderedToSit()) return;
        if (!(this.getOwner() instanceof Player owner) || owner.level() != this.level()) return;
        if (this.distanceToSqr(owner) < 144.0) return;

        for (int attempt = 0; attempt < 10; attempt++) {
            int x = (int) owner.getX() + this.random.nextInt(7) - 3;
            int y = (int) owner.getY() + this.random.nextInt(3) - 1;
            int z = (int) owner.getZ() + this.random.nextInt(7) - 3;
            net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
            if (!this.level().getBlockState(pos.below()).isSolidRender(this.level(), pos.below())) continue;
            if (!this.level().noCollision(this,
                    this.getBoundingBox().move(x + 0.5 - this.getX(), y - this.getY(), z + 0.5 - this.getZ()))) continue;
            this.moveTo(x + 0.5, y, z + 0.5, this.getYRot(), this.getXRot());
            this.navigation.stop();
            return;
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return this.isOwnedBy(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (!this.isOwnedBy(player)) return InteractionResult.PASS;
        if (!player.isShiftKeyDown()) {
            setSiphonAllowed(!isSiphonAllowed());
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    isSiphonAllowed() ? "hahueuh.message.spirit_siphon_on" : "hahueuh.message.spirit_siphon_off")
                    .withStyle(isSiphonAllowed() ? net.minecraft.ChatFormatting.AQUA : net.minecraft.ChatFormatting.GRAY), true);
            return InteractionResult.SUCCESS;
        }
        this.setOrderedToSit(!this.isOrderedToSit());
        this.setInSittingPose(this.isOrderedToSit());
        this.jumping = false;
        this.navigation.stop();
        return InteractionResult.SUCCESS;
    }

    public void contractTo(Player owner) {
        this.tame(owner);
        applySpiritGate();
        this.setOrderedToSit(false);
        this.setInSittingPose(false);
        this.setPersistenceRequired();
    }

    /**
     * Beatrice is a yin spirit at her core, so she is always a magic user of that school. Her gate is
     * fixed rather than rolled: a high-end output (90% of the configured max) paired with a poor
     * efficiency (bottom 10%), so she casts fast but expensively.
     */
    public void applySpiritGate() {
        setData(ModAttachments.MOB_MAGIC_ROLLED.get(), 2);
        setData(ModAttachments.MOB_MAGIC_SCHOOLS.get(), NamedSpirit.BEATRICE.schoolMask());
        int outMax = ConfigMagic.GATE_OUTPUT_MAX.getAsInt();
        int effMax = ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt();
        setData(ModAttachments.MOB_GATE_OUTPUT.get(),
                Math.max(1, (int) Math.round(outMax * 0.9)));
        setData(ModAttachments.MOB_GATE_EFFICIENCY.get(),
                Math.max(1, (int) Math.round(effMax * 0.1)));
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        // Beatrice fights only through magic; she has no physical attack at all.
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
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("BeatriceSitting", this.isSittingPose());
        tag.putBoolean("BeatriceSiphon", this.isSiphonAllowed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        boolean sitting = tag.getBoolean("BeatriceSitting");
        this.setOrderedToSit(sitting);
        this.setInSittingPose(sitting);
        this.setSiphonAllowed(!tag.contains("BeatriceSiphon") || tag.getBoolean("BeatriceSiphon"));
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        // Beatrice is not invulnerable to her contractor -- only the ally-attacks toggle protects her.
        if (source.getEntity() instanceof Player player && this.isOwnedBy(player)
                && !HahUeuh.PLAYER_ALLIES.allyAttacksEnabled(player.getUUID())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public LivingEntity getOwner() {
        return super.getOwner();
    }
}
