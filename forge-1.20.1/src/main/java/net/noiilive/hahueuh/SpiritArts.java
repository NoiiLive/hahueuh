package net.noiilive.hahueuh;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.UUID;

public final class SpiritArts {

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.getServer();
        if (server == null) return;
        SpiritRevocations data = SpiritRevocations.get(server);
        if (!data.isRevoked(player.getUUID())) return;
        int mask = net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits();
        if (SpiritContracts.hasNamed(mask, NamedSpirit.BEATRICE)) {
            net.noiilive.hahueuh.capability.PlayerData.get(player).setNamedSpirits(
                    SpiritContracts.withNamed(mask, NamedSpirit.BEATRICE, false));
            net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
        }
    }

    public static boolean holdsNamed(ServerPlayer player, NamedSpirit spirit) {
        return SpiritContracts.hasNamed(
                net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits(), spirit);
    }

    public static void transferNamed(MinecraftServer server, NamedSpirit spirit, ServerPlayer target) {
        SpiritRevocations data = SpiritRevocations.get(server);
        UUID previous = data.ownerOf(spirit);
        if (previous != null && !previous.equals(target.getUUID())) {
            ServerPlayer online = server.getPlayerList().getPlayer(previous);
            if (online != null) {
                int mask = net.noiilive.hahueuh.capability.PlayerData.get(online).getNamedSpirits();
                net.noiilive.hahueuh.capability.PlayerData.get(online).setNamedSpirits(
                        SpiritContracts.withNamed(mask, spirit, false));
                net.noiilive.hahueuh.capability.PlayerDataEvents.sync(online);
                online.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "hahueuh.message.spirit_taken",
                        net.minecraft.network.chat.Component.translatable(spirit.translationKey))
                        .withStyle(net.minecraft.ChatFormatting.RED), true);
            }
            SpiritSummons.onNamedReleased(server, previous, spirit);
        }
        data.setOwner(spirit, target.getUUID());
    }
}
