package net.noiilive.hahueuh.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SwiftRunningPeakPayload(boolean atPeak) implements CustomPacketPayload {

    public static final Type<SwiftRunningPeakPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "swift_running_peak"));

    public static final StreamCodec<ByteBuf, SwiftRunningPeakPayload> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(SwiftRunningPeakPayload::new, SwiftRunningPeakPayload::atPeak);

    @Override
    public Type<SwiftRunningPeakPayload> type() {
        return TYPE;
    }
}
