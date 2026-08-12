package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

public final class DeathGodEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onAttack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(event.getTarget() instanceof LivingEntity victim)) return;
        if (player.getMainHandItem().isEmpty()) return;
        if (!DivineProtections.has(player, DeathGod.PROTECTION_ID)) return;
        DeathGod.cut(player, victim);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onMobCut(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof net.minecraft.world.entity.Mob mob)) return;
        if (event.getSource().getDirectEntity() != mob) return;
        if (!DivineProtections.has(mob, DeathGod.PROTECTION_ID)) return;
        DeathGod.cut(mob, event.getEntity());
    }

    @SubscribeEvent
    public void onEffectRemove(MobEffectEvent.Remove event) {
        if (event.getEffect() != ModEffects.ETERNAL_BLEEDING.get()) return;
        if (DeathGod.wounds(event.getEntity()).isEmpty()) return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onEntityTick(LivingEvent.LivingTickEvent event) {
        DeathGod.onLivingTick(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        DeathGod.onDeath(event.getEntity());
    }
}
