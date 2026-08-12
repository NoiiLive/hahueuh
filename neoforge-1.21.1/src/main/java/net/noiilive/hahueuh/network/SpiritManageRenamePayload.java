package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SpiritManageRenamePayload(int index, String name) implements CustomPacketPayload {

    public static final Type<SpiritManageRenamePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_manage_rename"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritManageRenamePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SpiritManageRenamePayload::index,
                    ByteBufCodecs.STRING_UTF8, SpiritManageRenamePayload::name,
                    SpiritManageRenamePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
