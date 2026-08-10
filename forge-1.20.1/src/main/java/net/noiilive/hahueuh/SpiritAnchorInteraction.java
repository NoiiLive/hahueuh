package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

public final class SpiritAnchorInteraction {

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onRightClickItem(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (PuckAnchor.toggle(player, event.getItemStack())) event.setCanceled(true);
    }
}
