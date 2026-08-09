package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** C2S: the Spirit Renaming skill was used. The server decides what may be renamed. */
public class SpiritRenameOpenPacket {

    public SpiritRenameOpenPacket() {
    }

    public SpiritRenameOpenPacket(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(SpiritRenameOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) net.noiilive.hahueuh.SpiritRenameFlow.open(sender);
        });
        ctx.setPacketHandled(true);
    }
}
