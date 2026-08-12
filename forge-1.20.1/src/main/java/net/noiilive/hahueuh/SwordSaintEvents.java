package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class SwordSaintEvents {

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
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
    public void onIncomingDamage(LivingAttackEvent event) {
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
