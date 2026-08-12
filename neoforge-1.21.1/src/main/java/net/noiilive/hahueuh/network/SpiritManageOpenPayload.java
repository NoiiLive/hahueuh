package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SpiritManageOpenPayload() implements CustomPacketPayload {

    public static final Type<SpiritManageOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_manage_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritManageOpenPayload> STREAM_CODEC =
            StreamCodec.unit(new SpiritManageOpenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
