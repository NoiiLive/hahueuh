package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record TutoringPayload() implements CustomPacketPayload {

    public static final Type<TutoringPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "tutoring"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TutoringPayload> STREAM_CODEC =
            StreamCodec.unit(new TutoringPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
