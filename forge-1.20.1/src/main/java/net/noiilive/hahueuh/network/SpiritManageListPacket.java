package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SpiritManageListPacket {

    private final List<String> entries;
    private final List<Integer> namedOrdinals;
    private final long abilityLocks;
    private final List<Integer> stats;

    public SpiritManageListPacket(List<String> entries, List<Integer> namedOrdinals, long abilityLocks,
                                  List<Integer> stats) {
        this.entries = entries;
        this.namedOrdinals = namedOrdinals;
        this.abilityLocks = abilityLocks;
        this.stats = stats;
    }

    public SpiritManageListPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<String> readEntries = new ArrayList<>(size);
        List<Integer> readOrdinals = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            readEntries.add(buf.readUtf());
            readOrdinals.add(buf.readVarInt());
        }
        this.entries = readEntries;
        this.namedOrdinals = readOrdinals;
        this.abilityLocks = buf.readLong();
        int statCount = buf.readVarInt();
        List<Integer> readStats = new ArrayList<>(statCount);
        for (int i = 0; i < statCount; i++) readStats.add(buf.readVarInt());
        this.stats = readStats;
    }

    public List<String> entries() {
        return entries;
    }

    public List<Integer> namedOrdinals() {
        return namedOrdinals;
    }

    public long abilityLocks() {
        return abilityLocks;
    }

    public List<Integer> stats() {
        return stats;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            buf.writeUtf(entries.get(i));
            buf.writeVarInt(namedOrdinals.get(i));
        }
        buf.writeLong(abilityLocks);
        buf.writeVarInt(stats.size());
        for (int value : stats) buf.writeVarInt(value);
    }

    public static void handle(SpiritManageListPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.SpiritManageScreen.open(packet)));
        ctx.setPacketHandled(true);
    }
}
