package net.noiilive.hahueuh;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.UUID;

public final class SpiritArts {

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        MinecraftServer server = player.getServer();
        if (server == null) return;
        SpiritRevocations data = SpiritRevocations.get(server);
        if (!data.isRevoked(player.getUUID())) return;
        int mask = player.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get());
        if (SpiritContracts.hasNamed(mask, NamedSpirit.BEATRICE)) {
            player.setData(ModAttachments.PLAYER_NAMED_SPIRITS.get(),
                    SpiritContracts.withNamed(mask, NamedSpirit.BEATRICE, false));
        }
    }

    public static boolean holdsNamed(ServerPlayer player, NamedSpirit spirit) {
        return SpiritContracts.hasNamed(
                player.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get()), spirit);
    }

    public static void transferNamed(MinecraftServer server, NamedSpirit spirit, ServerPlayer target) {
        SpiritRevocations data = SpiritRevocations.get(server);
        UUID previous = data.ownerOf(spirit);
        if (previous != null && !previous.equals(target.getUUID())) {
            ServerPlayer online = server.getPlayerList().getPlayer(previous);
            if (online != null) {
                int mask = online.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get());
                online.setData(ModAttachments.PLAYER_NAMED_SPIRITS.get(),
                        SpiritContracts.withNamed(mask, spirit, false));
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
