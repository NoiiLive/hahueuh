package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritCommuneFlow;

import java.util.function.Supplier;

/** C2S: the Spirit Commune skill was used. */
public class SpiritCommuneOpenPacket {

    public SpiritCommuneOpenPacket() {
    }

    public SpiritCommuneOpenPacket(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(SpiritCommuneOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SpiritCommuneFlow.attempt(sender);
        });
        ctx.setPacketHandled(true);
    }
}
