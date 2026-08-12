package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SpiritBindMenuPacket {

    private final List<String> entries;
    private final List<Integer> stats;

    public SpiritBindMenuPacket(List<String> entries, List<Integer> stats) {
        this.entries = entries;
        this.stats = stats;
    }

    public SpiritBindMenuPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<String> read = new ArrayList<>(size);
        for (int i = 0; i < size; i++) read.add(buf.readUtf());
        this.entries = read;
        int statCount = buf.readVarInt();
        List<Integer> readStats = new ArrayList<>(statCount);
        for (int i = 0; i < statCount; i++) readStats.add(buf.readVarInt());
        this.stats = readStats;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entries.size());
        for (String entry : entries) buf.writeUtf(entry);
        buf.writeVarInt(stats.size());
        for (int value : stats) buf.writeVarInt(value);
    }

    public List<String> entries() {
        return entries;
    }

    public List<Integer> stats() {
        return stats;
    }

    public static void handle(SpiritBindMenuPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.SpiritBindMenuClient.open(packet)));
        ctx.setPacketHandled(true);
    }
}
