package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record OpenWoundPayload() implements CustomPacketPayload {

    public static final Type<OpenWoundPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "open_wound"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenWoundPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenWoundPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
