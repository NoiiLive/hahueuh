package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SpiritOfferReplyPayload(boolean accept) implements CustomPacketPayload {

    public static final Type<SpiritOfferReplyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_offer_reply"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritOfferReplyPayload> STREAM_CODEC =
            StreamCodec.composite(net.minecraft.network.codec.ByteBufCodecs.BOOL,
                    SpiritOfferReplyPayload::accept, SpiritOfferReplyPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
