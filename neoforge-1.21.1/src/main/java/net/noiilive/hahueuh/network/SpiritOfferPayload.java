package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SpiritOfferPayload(String spiritName, int school, int rank) implements CustomPacketPayload {

    public static final Type<SpiritOfferPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_offer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritOfferPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, SpiritOfferPayload::spiritName,
                    ByteBufCodecs.VAR_INT, SpiritOfferPayload::school,
                    ByteBufCodecs.VAR_INT, SpiritOfferPayload::rank,
                    SpiritOfferPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
