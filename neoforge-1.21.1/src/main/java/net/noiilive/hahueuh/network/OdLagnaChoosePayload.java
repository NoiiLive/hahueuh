package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record OdLagnaChoosePayload(int mode, int index) implements CustomPacketPayload {

    public static final Type<OdLagnaChoosePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "od_lagna_choose"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OdLagnaChoosePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, OdLagnaChoosePayload::mode,
                    ByteBufCodecs.VAR_INT, OdLagnaChoosePayload::index,
                    OdLagnaChoosePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
