package net.noiilive.hahueuh.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

import java.util.List;

public record SwiftRunningClimbPayload(List<Integer> entityIds) implements CustomPacketPayload {

    public static final Type<SwiftRunningClimbPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "swift_running_climb"));

    public static final StreamCodec<ByteBuf, SwiftRunningClimbPayload> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, Integer>list().apply(ByteBufCodecs.VAR_INT)
                    .map(SwiftRunningClimbPayload::new, SwiftRunningClimbPayload::entityIds);

    @Override
    public Type<SwiftRunningClimbPayload> type() {
        return TYPE;
    }
}
