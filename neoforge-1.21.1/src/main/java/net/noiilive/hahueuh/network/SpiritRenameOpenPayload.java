package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

/** C2S: the Spirit Renaming skill was used. The server decides what may be renamed. */
public record SpiritRenameOpenPayload() implements CustomPacketPayload {

    public static final Type<SpiritRenameOpenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_rename_open"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritRenameOpenPayload> STREAM_CODEC =
            StreamCodec.unit(new SpiritRenameOpenPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
