package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class TempStatsPacket {
    private final List<Integer> bonuses;

    public TempStatsPacket(List<Integer> bonuses) {
        this.bonuses = bonuses;
    }

    public TempStatsPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        this.bonuses = new ArrayList<>(size);
        for (int i = 0; i < size; i++) bonuses.add(buf.readVarInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(bonuses.size());
        for (int value : bonuses) buf.writeVarInt(value);
    }

    public static void handle(TempStatsPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientTempStats.set(packet.bonuses)));
        ctx.setPacketHandled(true);
    }
}
