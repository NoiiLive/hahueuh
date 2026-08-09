package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritCommuneFlow;

import java.util.function.Supplier;

/** C2S: accept or decline the pending offer. */
public class SpiritOfferReplyPacket {

    private final boolean accept;

    public SpiritOfferReplyPacket(boolean accept) {
        this.accept = accept;
    }

    public SpiritOfferReplyPacket(FriendlyByteBuf buf) {
        this.accept = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(accept);
    }

    public static void handle(SpiritOfferReplyPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SpiritCommuneFlow.resolve(sender, packet.accept);
        });
        ctx.setPacketHandled(true);
    }
}
