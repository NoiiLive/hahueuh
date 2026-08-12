package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritManagement;

import java.util.function.Supplier;

public class SpiritManageRenamePacket {

    private final int index;
    private final String name;

    public SpiritManageRenamePacket(int index, String name) {
        this.index = index;
        this.name = name;
    }

    public SpiritManageRenamePacket(FriendlyByteBuf buf) {
        this.index = buf.readVarInt();
        this.name = buf.readUtf();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(index);
        buf.writeUtf(name);
    }

    public static void handle(SpiritManageRenamePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SpiritManagement.rename(sender, packet.index, packet.name);
        });
        ctx.setPacketHandled(true);
    }
}
