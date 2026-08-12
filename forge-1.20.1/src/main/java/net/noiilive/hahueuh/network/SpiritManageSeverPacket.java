package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritManagement;

import java.util.function.Supplier;

public class SpiritManageSeverPacket {

    private final int index;

    public SpiritManageSeverPacket(int index) {
        this.index = index;
    }

    public SpiritManageSeverPacket(FriendlyByteBuf buf) {
        this.index = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(index);
    }

    public static void handle(SpiritManageSeverPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SpiritManagement.sever(sender, packet.index);
        });
        ctx.setPacketHandled(true);
    }
}
