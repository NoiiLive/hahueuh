package net.noiilive.hahueuh.network;

import net.noiilive.hahueuh.HahUeuh;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Mana readings for the entities Vision of Life is currently highlighting. Sent separately from the
 * glow payload so the glow lists stay untouched.
 */
public record VisionOfLifeManaPayload(List<Integer> ids, List<Integer> current, List<Integer> max)
        implements CustomPacketPayload {
    public static final Type<VisionOfLifeManaPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "vision_of_life_mana"));

    public static final StreamCodec<ByteBuf, VisionOfLifeManaPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT.apply(ByteBufCodecs.list()), VisionOfLifeManaPayload::ids,
            ByteBufCodecs.INT.apply(ByteBufCodecs.list()), VisionOfLifeManaPayload::current,
            ByteBufCodecs.INT.apply(ByteBufCodecs.list()), VisionOfLifeManaPayload::max,
            VisionOfLifeManaPayload::new);

    @Override
    public Type<VisionOfLifeManaPayload> type() {
        return TYPE;
    }
}
