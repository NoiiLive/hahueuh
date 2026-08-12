package net.noiilive.hahueuh.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record PhoenixReviveOpenPayload(int spawnX, int spawnY, int spawnZ) implements CustomPacketPayload {

    public static final Type<PhoenixReviveOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "phoenix_revive_open"));

    public static final StreamCodec<ByteBuf, PhoenixReviveOpenPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PhoenixReviveOpenPayload::spawnX,
            ByteBufCodecs.VAR_INT, PhoenixReviveOpenPayload::spawnY,
            ByteBufCodecs.VAR_INT, PhoenixReviveOpenPayload::spawnZ,
            PhoenixReviveOpenPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
