package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritRenaming;

import java.util.function.Supplier;

/** C2S: rename entry {@code index} of the offered list. An empty name clears it. */
public class SpiritRenameApplyPacket {

    private final int index;
    private final String name;

    public SpiritRenameApplyPacket(int index, String name) {
        this.index = index;
        this.name = name;
    }

    public SpiritRenameApplyPacket(FriendlyByteBuf buf) {
        this.index = buf.readVarInt();
        this.name = buf.readUtf();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(index);
        buf.writeUtf(name);
    }

    public static void handle(SpiritRenameApplyPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SpiritRenaming.apply(sender, packet.index, packet.name);
        });
        ctx.setPacketHandled(true);
    }
}
