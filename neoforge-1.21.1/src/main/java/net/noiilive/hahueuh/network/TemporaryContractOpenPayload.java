package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record TemporaryContractOpenPayload() implements CustomPacketPayload {

    public static final Type<TemporaryContractOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "temporary_contract_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TemporaryContractOpenPayload> STREAM_CODEC =
            StreamCodec.unit(new TemporaryContractOpenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
