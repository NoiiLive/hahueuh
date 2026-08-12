package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record RevitalizePayload() implements CustomPacketPayload {

    public static final Type<RevitalizePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "revitalize"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RevitalizePayload> STREAM_CODEC =
            StreamCodec.unit(new RevitalizePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
