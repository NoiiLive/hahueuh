package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record ProtectionManageTogglePayload(int index, boolean enabled) implements CustomPacketPayload {

    public static final Type<ProtectionManageTogglePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "protection_manage_toggle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProtectionManageTogglePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, ProtectionManageTogglePayload::index,
                    ByteBufCodecs.BOOL, ProtectionManageTogglePayload::enabled,
                    ProtectionManageTogglePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
