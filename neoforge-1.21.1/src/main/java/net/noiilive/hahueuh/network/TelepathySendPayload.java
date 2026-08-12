package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record TelepathySendPayload(String target, String message) implements CustomPacketPayload {

    public static final Type<TelepathySendPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "telepathy_send"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TelepathySendPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, TelepathySendPayload::target,
                    ByteBufCodecs.STRING_UTF8, TelepathySendPayload::message,
                    TelepathySendPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
