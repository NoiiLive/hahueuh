package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record OdLagnaOpenPayload(int mode) implements CustomPacketPayload {

    public static final Type<OdLagnaOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "od_lagna_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OdLagnaOpenPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, OdLagnaOpenPayload::mode, OdLagnaOpenPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
