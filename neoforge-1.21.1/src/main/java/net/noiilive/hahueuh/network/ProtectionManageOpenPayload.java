package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record ProtectionManageOpenPayload() implements CustomPacketPayload {

    public static final Type<ProtectionManageOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "protection_manage_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProtectionManageOpenPayload> STREAM_CODEC =
            StreamCodec.unit(new ProtectionManageOpenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
