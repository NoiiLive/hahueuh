package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.OdLagnaRequests;

import java.util.function.Supplier;

public class OdLagnaChoosePacket {

    private final int mode;
    private final int index;

    public OdLagnaChoosePacket(int mode, int index) {
        this.mode = mode;
        this.index = index;
    }

    public OdLagnaChoosePacket(FriendlyByteBuf buf) {
        this.mode = buf.readVarInt();
        this.index = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(mode);
        buf.writeVarInt(index);
    }

    public static void handle(OdLagnaChoosePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) OdLagnaRequests.choose(sender, packet.mode, packet.index);
        });
        ctx.setPacketHandled(true);
    }
}
