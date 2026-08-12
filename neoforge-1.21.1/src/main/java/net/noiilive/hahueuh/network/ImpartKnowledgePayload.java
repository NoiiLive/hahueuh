package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record ImpartKnowledgePayload() implements CustomPacketPayload {

    public static final Type<ImpartKnowledgePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "impart_knowledge"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ImpartKnowledgePayload> STREAM_CODEC =
            StreamCodec.unit(new ImpartKnowledgePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
