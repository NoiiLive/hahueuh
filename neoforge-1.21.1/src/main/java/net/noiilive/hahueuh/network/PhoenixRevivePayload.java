package net.noiilive.hahueuh.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record PhoenixRevivePayload(int x, int y, int z) implements CustomPacketPayload {

    public static final Type<PhoenixRevivePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "phoenix_revive"));

    public static final StreamCodec<ByteBuf, PhoenixRevivePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PhoenixRevivePayload::x,
            ByteBufCodecs.VAR_INT, PhoenixRevivePayload::y,
            ByteBufCodecs.VAR_INT, PhoenixRevivePayload::z,
            PhoenixRevivePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
