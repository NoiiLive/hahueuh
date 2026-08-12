package net.noiilive.hahueuh.network;

import net.noiilive.hahueuh.HahUeuh;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record SwordSaintGlowPayload(List<Integer> entityIds) implements CustomPacketPayload {
    public static final Type<SwordSaintGlowPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "sword_saint_glow"));

    public static final StreamCodec<ByteBuf, SwordSaintGlowPayload> STREAM_CODEC =
            ByteBufCodecs.INT.apply(ByteBufCodecs.list())
                    .map(SwordSaintGlowPayload::new, SwordSaintGlowPayload::entityIds);

    @Override
    public Type<SwordSaintGlowPayload> type() {
        return TYPE;
    }
}
