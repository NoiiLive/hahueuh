package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritBinding;

import java.util.function.Supplier;

/**
 * C2S: the Anchor Spirit skill was activated. Carries nothing -- the server decides what the player
 * may bind, so a request is all the client is trusted to send.
 */
public class SpiritBindOpenPacket {

    public SpiritBindOpenPacket() {
    }

    public SpiritBindOpenPacket(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(SpiritBindOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SpiritBinding.openMenu(sender);
        });
        ctx.setPacketHandled(true);
    }
}
