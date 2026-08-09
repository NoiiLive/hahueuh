package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** S2C: the spirits this player may rename, in the order the client must index into. */
public class SpiritRenameListPacket {

    private final List<String> entries;

    public SpiritRenameListPacket(List<String> entries) {
        this.entries = entries;
    }

    public SpiritRenameListPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<String> read = new ArrayList<>(size);
        for (int i = 0; i < size; i++) read.add(buf.readUtf());
        this.entries = read;
    }

    public List<String> entries() {
        return entries;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entries.size());
        for (String entry : entries) buf.writeUtf(entry);
    }

    public static void handle(SpiritRenameListPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.SpiritRenameScreen.open(packet.entries())));
        ctx.setPacketHandled(true);
    }
}
