package net.noiilive.hahueuh;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class FrozenObjectProjectile extends ThrowableProjectile implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM =
            SynchedEntityData.defineId(FrozenObjectProjectile.class, EntityDataSerializers.ITEM_STACK);

    private static final double SPEED = 4.5;
    private static final float DAMAGE = 30.0f;
    private static final double SUBSTEP_LENGTH = 0.3;
    private static final int MAX_AGE_TICKS = 60;

    private final Set<UUID> hitEntities = new HashSet<>();
    private Vec3 spawnPos = Vec3.ZERO;
    private boolean dropped;

    public FrozenObjectProjectile(EntityType<? extends FrozenObjectProjectile> type, Level level) {
        super(type, level);
    }

    public FrozenObjectProjectile(Level level, LivingEntity shooter, ItemStack visual, float inaccuracy) {
        super(ModEntities.FROZEN_OBJECT_PROJECTILE.get(), shooter, level);
        setItem(visual);
        Vec3 look = shooter.getViewVector(1.0f);
        this.shoot(look.x, look.y, look.z, (float) SPEED, inaccuracy);
        this.spawnPos = this.position();
    }

    public void setItem(ItemStack stack) {
        this.getEntityData().set(DATA_ITEM, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
    }

    @Override
    public ItemStack getItem() {
        return this.getEntityData().get(DATA_ITEM);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ITEM, ItemStack.EMPTY);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity)
                && isDamageable(entity)
                && entity.isAlive()
                && !entity.isSpectator()
                && entity != this.getOwner()
                && damageRoot(entity) != this.getOwner()
                && !MobMagic.isFriendlyTo(this.getOwner(), entity)
                && !hitEntities.contains(damageRoot(entity).getUUID());
    }

    private static boolean isDamageable(Entity entity) {
        return entity instanceof LivingEntity
                || entity instanceof net.minecraft.world.entity.boss.enderdragon.EndCrystal
                || entity instanceof net.neoforged.neoforge.entity.PartEntity<?>;
    }

    private static Entity damageRoot(Entity entity) {
        return entity instanceof net.neoforged.neoforge.entity.PartEntity<?> part
                ? part.getParent() : entity;
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel level) {
            clearBreakableBlocksAlongPath(level);
            double maxRange = ConfigGreed.GREED_PROJECTILE_DISTANCE.getAsInt();
            if (this.tickCount > MAX_AGE_TICKS || this.position().distanceToSqr(spawnPos) > maxRange * maxRange) {
                dropCarriedItem(level);
                this.discard();
                return;
            }
        } else if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
        super.tick();
    }

    private void clearBreakableBlocksAlongPath(ServerLevel level) {
        if (!level.getGameRules().getBoolean(ModGameRules.REZERO_BLOCK_DESTRUCTION)) return;

        Vec3 velocity = this.getDeltaMovement();
        double dist = velocity.length();
        if (dist < 1.0e-6) return;

        int steps = Math.max(1, (int) Math.ceil(dist / SUBSTEP_LENGTH));
        Vec3 step = velocity.scale(1.0 / steps);
        Vec3 pos = this.position();
        for (int i = 0; i < steps; i++) {
            pos = pos.add(step);
            BlockPos blockPos = BlockPos.containing(pos);
            BlockState state = level.getBlockState(blockPos);
            if (!state.isAir() && !(state.getBlock() instanceof LiquidBlock)
                    && !state.getCollisionShape(level, blockPos).isEmpty()
                    && state.getDestroySpeed(level, blockPos) >= 0) {
                level.sendParticles(ParticleTypes.EXPLOSION,
                        blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
                level.destroyBlock(blockPos, ModGameRules.rollDrops(level));
            }
        }
    }

    private void dropCarriedItem(ServerLevel level) {
        if (dropped) return;
        dropped = true;

        ItemStack carried = getItem();
        if (carried.isEmpty()) return;

        net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
                level, getX(), getY(), getZ(), carried.copy());
        drop.setDeltaMovement(Vec3.ZERO);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        setItem(ItemStack.EMPTY);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Item")) {
            setItem(ItemStack.parse(registryAccess(), tag.getCompound("Item")).orElse(ItemStack.EMPTY));
        }
        dropped = tag.getBoolean("Dropped");
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ItemStack carried = getItem();
        if (!carried.isEmpty()) {
            tag.put("Item", carried.save(registryAccess()));
        }
        tag.putBoolean("Dropped", dropped);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (!hitEntities.add(damageRoot(target).getUUID())) return;
        target.hurt(this.damageSources().thrown(this, this.getOwner()), DAMAGE);
    }


    @Override
    public boolean canUsePortal(boolean allowVehicles) {
        return false;
    }
}
