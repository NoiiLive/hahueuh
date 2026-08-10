package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

public final class SpiritAnchorInteraction {

    @net.neoforged.bus.api.SubscribeEvent
    public void onRightClickItem(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (PuckAnchor.toggle(player, event.getItemStack())) event.setCanceled(true);
    }
}
