package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SpiritCommuneOpenPayload() implements CustomPacketPayload {

    public static final Type<SpiritCommuneOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_commune_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritCommuneOpenPayload> STREAM_CODEC =
            StreamCodec.unit(new SpiritCommuneOpenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
