package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SwiftRunningClimbPacket {
    private final List<Integer> entityIds;

    public SwiftRunningClimbPacket(List<Integer> entityIds) {
        this.entityIds = entityIds;
    }

    public SwiftRunningClimbPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<Integer> ids = new ArrayList<>(size);
        for (int i = 0; i < size; i++) ids.add(buf.readVarInt());
        this.entityIds = ids;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityIds.size());
        for (Integer id : entityIds) buf.writeVarInt(id);
    }

    public static void handle(SwiftRunningClimbPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientSwiftRunningState.setClimbing(packet.entityIds)));
        ctx.setPacketHandled(true);
    }
}
