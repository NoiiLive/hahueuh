package net.noiilive.hahueuh.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

import java.util.List;

public record TempStatsPayload(List<Integer> bonuses) implements CustomPacketPayload {

    public static final Type<TempStatsPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "temp_stats"));

    public static final StreamCodec<ByteBuf, TempStatsPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list())
                    .map(TempStatsPayload::new, TempStatsPayload::bonuses);

    @Override
    public Type<TempStatsPayload> type() {
        return TYPE;
    }
}
