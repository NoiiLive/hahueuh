package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class DivineProtectionEvents {

    @SubscribeEvent
    public void onMobJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob mob) {
            MobStats.ensureRolled(mob);
            MobProtections.ensureRolled(mob);
        }
    }

    @SubscribeEvent
    public void onMobTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.Mob mob)) return;
        if (mob.level().isClientSide) return;
        if (mob.getTarget() != null || SwiftRunning.tracksMomentum(mob)) SwiftRunning.tickMob(mob);
        if (MobProtections.hasAny(mob)) MobAbilities.tick(mob);
    }

    @SubscribeEvent
    public void onTargetChanged(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.Mob mob)) return;
        if (mob.level().isClientSide) return;
        MobAbilities.callBackup(mob, event.getNewAboutToBeSetTarget());
    }

    @SubscribeEvent
    public void onEffectApplicable(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable event) {
        if (Detoxification.blocks(event.getEntity(), event.getEffectInstance())
                || AntiMalignance.blocks(event.getEntity(), event.getEffectInstance())) {
            event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onCropGrown(net.neoforged.neoforge.event.level.block.CropGrowEvent.Post event) {
        if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel level) {
            Vegetation.onGrown(level, event.getPos());
        }
    }

    @SubscribeEvent
    public void onProjectileImpact(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit)) return;
        if (ArrowEvasion.evades(event.getProjectile(), hit.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPhoenixDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (Phoenix.tryRevive(player)) event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob mob && Phoenix.tryReviveMob(mob)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRevivingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && Phoenix.isReviving(player.getUUID())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLoggedOut(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Phoenix.resolveWhereTheyStand(player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob mob) {
            MobProtections.onDeath(mob);
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SwordSaint.onHolderDeath(player);
        DivineProtections.releaseUniquesOnHardcoreDeath(player);
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isShiftKeyDown()) return;
        if (RidingAnimals.tryRide(player, event.getTarget())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onStruckByLightning(EntityStruckByLightningEvent event) {
        if (LightningCloud.shelters(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        net.minecraft.world.entity.LivingEntity victim = event.getEntity();
        if (LightningCloud.shelters(victim) && LightningCloud.isLightning(event.getSource())) {
            event.setCanceled(true);
            return;
        }
        if (Fireplay.heldBy(victim) && Fireplay.shrugsOff(event.getSource())) {
            event.setCanceled(true);
            return;
        }
        net.minecraft.world.entity.Entity striker = event.getSource().getEntity();
        if (Initiative.negates(victim, striker)) {
            event.setCanceled(true);
            DodgeEffects.playFor(victim, striker);
            return;
        }
        if (Initiative.strikeGuaranteed(striker)) return;
        if (FirstSight.evades(victim, event.getSource())
                || SecondComing.dodges(victim, event.getSource())) {
            event.setCanceled(true);
            DodgeEffects.playFor(victim, striker);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onInitiativeResolved(LivingIncomingDamageEvent event) {
        net.minecraft.world.entity.LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        net.minecraft.world.entity.Entity attacker = event.getSource().getEntity();
        Initiative.resolve(victim, attacker, Initiative.negates(victim, attacker));
        SecondComing.resolve(victim, event.getSource(), !event.isCanceled());
    }

    @SubscribeEvent
    public void onItemSmelted(PlayerEvent.ItemSmeltedEvent event) {
        BlessedFood.onSmelted(event.getEntity(), event.getSmelting());
    }

    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        BlessedFood.onCrafted(event.getEntity(), event.getCrafting());
    }

    @SubscribeEvent
    public void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        BlessedFood.onFinishEating(event.getEntity(), event.getItem());
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (AirDashing.absorbFall(event.getEntity(), event.getDistance(), event.getDamageMultiplier())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        SwiftRunning.tick(event.getServer());
        Training.tick(event.getServer());
        Instruction.tick(event.getServer());
        CombatTempStats.tick(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        Phoenix.forgetAll();
        SwiftRunning.forgetAll();
        RidingAnimals.forgetAll();
        MobAbilities.forgetAll();
        Initiative.forgetAll();
        OdLagnaEvents.forgetAll();
        AttackMemory.forgetAll();
    }
}
