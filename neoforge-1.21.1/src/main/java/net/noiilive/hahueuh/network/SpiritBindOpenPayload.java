package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

/**
 * C2S: the Anchor Spirit skill was activated. Carries nothing -- the server decides what the player
 * may bind, so a request is all the client is trusted to send.
 */
public record SpiritBindOpenPayload() implements CustomPacketPayload {

    public static final Type<SpiritBindOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_bind_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritBindOpenPayload> STREAM_CODEC =
            StreamCodec.unit(new SpiritBindOpenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
