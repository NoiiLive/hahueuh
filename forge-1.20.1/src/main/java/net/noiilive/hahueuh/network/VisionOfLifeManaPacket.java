package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class VisionOfLifeManaPacket {
    public final List<Integer> ids;
    public final List<Integer> current;
    public final List<Integer> max;

    public VisionOfLifeManaPacket(List<Integer> ids, List<Integer> current, List<Integer> max) {
        this.ids = ids;
        this.current = current;
        this.max = max;
    }

    public VisionOfLifeManaPacket(FriendlyByteBuf buf) {
        this.ids = readList(buf);
        this.current = readList(buf);
        this.max = readList(buf);
    }

    private static List<Integer> readList(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<Integer> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) list.add(buf.readVarInt());
        return list;
    }

    private static void writeList(FriendlyByteBuf buf, List<Integer> list) {
        buf.writeVarInt(list.size());
        for (int value : list) buf.writeVarInt(value);
    }

    public void encode(FriendlyByteBuf buf) {
        writeList(buf, ids);
        writeList(buf, current);
        writeList(buf, max);
    }

    public static void handle(VisionOfLifeManaPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientVisionOfLifeManaState.set(packet.ids, packet.current, packet.max)));
        ctx.setPacketHandled(true);
    }
}
