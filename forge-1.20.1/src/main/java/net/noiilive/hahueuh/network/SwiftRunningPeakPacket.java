package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SwiftRunningPeakPacket {
    private final boolean atPeak;

    public SwiftRunningPeakPacket(boolean atPeak) {
        this.atPeak = atPeak;
    }

    public SwiftRunningPeakPacket(FriendlyByteBuf buf) {
        this.atPeak = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(atPeak);
    }

    public static void handle(SwiftRunningPeakPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientSwiftRunningState.set(packet.atPeak)));
        ctx.setPacketHandled(true);
    }
}
