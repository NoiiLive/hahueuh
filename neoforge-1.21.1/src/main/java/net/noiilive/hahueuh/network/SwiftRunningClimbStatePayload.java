package net.noiilive.hahueuh.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SwiftRunningClimbStatePayload(boolean climbing) implements CustomPacketPayload {

    public static final Type<SwiftRunningClimbStatePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "swift_running_climb_state"));

    public static final StreamCodec<ByteBuf, SwiftRunningClimbStatePayload> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(SwiftRunningClimbStatePayload::new, SwiftRunningClimbStatePayload::climbing);

    @Override
    public Type<SwiftRunningClimbStatePayload> type() {
        return TYPE;
    }
}
