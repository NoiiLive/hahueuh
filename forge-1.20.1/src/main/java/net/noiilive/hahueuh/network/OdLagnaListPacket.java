package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class OdLagnaListPacket {

    private final int mode;
    private final List<String> entries;

    public OdLagnaListPacket(int mode, List<String> entries) {
        this.mode = mode;
        this.entries = entries;
    }

    public OdLagnaListPacket(FriendlyByteBuf buf) {
        this.mode = buf.readVarInt();
        int size = buf.readVarInt();
        List<String> read = new ArrayList<>(size);
        for (int i = 0; i < size; i++) read.add(buf.readUtf());
        this.entries = read;
    }

    public int mode() {
        return mode;
    }

    public List<String> entries() {
        return entries;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(mode);
        buf.writeVarInt(entries.size());
        for (String entry : entries) buf.writeUtf(entry);
    }

    public static void handle(OdLagnaListPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.OdLagnaChoiceScreen.open(packet)));
        ctx.setPacketHandled(true);
    }
}
