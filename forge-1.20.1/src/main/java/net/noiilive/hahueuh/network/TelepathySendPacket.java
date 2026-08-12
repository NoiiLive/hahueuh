package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TelepathySendPacket {

    private final String target;
    private final String message;

    public TelepathySendPacket(String target, String message) {
        this.target = target;
        this.message = message;
    }

    public TelepathySendPacket(FriendlyByteBuf buf) {
        this.target = buf.readUtf();
        this.message = buf.readUtf(512);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(target);
        buf.writeUtf(message, 512);
    }

    public static void handle(TelepathySendPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) net.noiilive.hahueuh.Telepathy.send(sender, packet.target, packet.message);
        });
        ctx.setPacketHandled(true);
    }
}
