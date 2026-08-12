package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

public final class FirstJoinRolls {

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        DivineProtections.reconcileUnique(player);
        DivineProtections.ensureRolled(player);
        StartingMagic.ensureRolled(player);
    }
}
