package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

import java.util.List;

public record ProtectionManageListPayload(List<String> entries, List<Boolean> enabled) implements CustomPacketPayload {

    public static final Type<ProtectionManageListPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "protection_manage_list"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProtectionManageListPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.collection(java.util.ArrayList::new, ByteBufCodecs.STRING_UTF8),
                    ProtectionManageListPayload::entries,
                    ByteBufCodecs.collection(java.util.ArrayList::new, ByteBufCodecs.BOOL),
                    ProtectionManageListPayload::enabled,
                    ProtectionManageListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
