package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.ProtectionManagement;

import java.util.function.Supplier;

public class ProtectionManageOpenPacket {

    public ProtectionManageOpenPacket() {
    }

    public ProtectionManageOpenPacket(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(ProtectionManageOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) ProtectionManagement.open(sender);
        });
        ctx.setPacketHandled(true);
    }
}
