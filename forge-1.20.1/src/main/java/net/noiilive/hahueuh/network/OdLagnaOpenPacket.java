package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.OdLagnaRequests;

import java.util.function.Supplier;

public class OdLagnaOpenPacket {

    private final int mode;

    public OdLagnaOpenPacket(int mode) {
        this.mode = mode;
    }

    public OdLagnaOpenPacket(FriendlyByteBuf buf) {
        this.mode = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(mode);
    }

    public static void handle(OdLagnaOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender == null) return;
            if (packet.mode == OdLagnaRequests.MODE_REQUEST) OdLagnaRequests.openRequest(sender);
            else OdLagnaRequests.openRemove(sender);
        });
        ctx.setPacketHandled(true);
    }
}
