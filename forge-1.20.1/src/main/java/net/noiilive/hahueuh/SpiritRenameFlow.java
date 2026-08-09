package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/** Publishes the rename list to the client that asked for it. */
public final class SpiritRenameFlow {

    private SpiritRenameFlow() {
    }

    public static void open(ServerPlayer player) {
        List<SpiritRecord> options = SpiritRenaming.renameable(player);
        if (options.isEmpty()) {
            player.displayClientMessage(Component.translatable("hahueuh.message.no_spirits_to_rename")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        List<String> names = new ArrayList<>();
        for (SpiritRecord record : options) names.add(record.displayName().getString());
        SpiritRenaming.remember(player, options);
        net.noiilive.hahueuh.network.ModNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new net.noiilive.hahueuh.network.SpiritRenameListPacket(names));
    }
}
