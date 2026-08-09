package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritBinding;

import java.util.function.Supplier;

/** C2S: which entry of the menu the player picked. Re-validated server-side before binding. */
public class SpiritBindChoicePacket {

    private final int index;

    public SpiritBindChoicePacket(int index) {
        this.index = index;
    }

    public SpiritBindChoicePacket(FriendlyByteBuf buf) {
        this.index = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(index);
    }

    public static void handle(SpiritBindChoicePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) SpiritBinding.completeFromMenu(sender, packet.index);
        });
        ctx.setPacketHandled(true);
    }
}
