package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

/**
 * Right-click on a Puck anchor summons or dismisses him.
 *
 * <p>Binding is NOT here any more: it belongs to the Anchor Spirit skill and its container screen,
 * which has a proper slot for the Glintstone. The old shift+right-click gesture was a stopgap from
 * before that menu existed.
 */
public final class SpiritAnchorInteraction {

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onRightClickItem(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (PuckAnchor.toggle(player, event.getItemStack())) event.setCanceled(true);
    }
}
