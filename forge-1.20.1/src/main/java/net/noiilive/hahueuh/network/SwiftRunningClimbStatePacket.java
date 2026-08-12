package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SwiftRunning;

import java.util.function.Supplier;

public class SwiftRunningClimbStatePacket {
    private final boolean climbing;

    public SwiftRunningClimbStatePacket(boolean climbing) {
        this.climbing = climbing;
    }

    public SwiftRunningClimbStatePacket(FriendlyByteBuf buf) {
        this.climbing = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(climbing);
    }

    public static void handle(SwiftRunningClimbStatePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SwiftRunning.setClimbing(sender, packet.climbing);
        });
        ctx.setPacketHandled(true);
    }
}
