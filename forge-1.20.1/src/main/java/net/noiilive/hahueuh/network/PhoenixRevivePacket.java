package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PhoenixRevivePacket {
    private final int x;
    private final int y;
    private final int z;

    public PhoenixRevivePacket(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public PhoenixRevivePacket(FriendlyByteBuf buf) {
        this.x = buf.readVarInt();
        this.y = buf.readVarInt();
        this.z = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(x);
        buf.writeVarInt(y);
        buf.writeVarInt(z);
    }

    public static void handle(PhoenixRevivePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) net.noiilive.hahueuh.Phoenix.resolveRevive(sender, packet.x, packet.y, packet.z);
        });
        ctx.setPacketHandled(true);
    }
}
