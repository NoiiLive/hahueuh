package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** S2C: the unbound spirits the player may bind, in the order the screen should list them. */
public class SpiritBindMenuPacket {

    private final List<String> entries;

    public SpiritBindMenuPacket(List<String> entries) {
        this.entries = entries;
    }

    public SpiritBindMenuPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<String> read = new ArrayList<>(size);
        for (int i = 0; i < size; i++) read.add(buf.readUtf());
        this.entries = read;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entries.size());
        for (String entry : entries) buf.writeUtf(entry);
    }

    public List<String> entries() {
        return entries;
    }

    public static void handle(SpiritBindMenuPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.SpiritBindMenuClient.open(packet)));
        ctx.setPacketHandled(true);
    }
}
