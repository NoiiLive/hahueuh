package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class SwordSaintEvents {

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        SwordSaint.tickLooseSwords();
        SwordSaint.tickTransfer(event.getServer());
        SwordSaint.tickGlow(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        SwordSaint.forgetAll();
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntity() instanceof ItemEntity item)) return;
        if (!SwordSaint.isDragonSword(item.getItem())) return;
        SwordSaint.track(item);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!SwordSaint.isSwordSaint(player)) return;
        if (!SwordSaint.isPhysicalAttack(event.getSource())) return;
        if (Initiative.strikeGuaranteed(event.getSource().getEntity())) return;
        event.setCanceled(true);
        DodgeEffects.play(player, event.getSource().getEntity());
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer saint)) return;
        if (!(event.getTarget() instanceof LivingEntity carrier)) return;
        if (!SwordSaint.isSwordSaint(saint) || !SwordSaint.carries(carrier)) return;
        if (SwordSaint.takeBackFrom(saint, carrier)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

}
