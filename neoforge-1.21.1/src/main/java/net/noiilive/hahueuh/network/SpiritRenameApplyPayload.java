package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

/** C2S: rename entry {@code index} of the offered list. An empty name clears it. */
public record SpiritRenameApplyPayload(int index, String name) implements CustomPacketPayload {

    public static final Type<SpiritRenameApplyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_rename_apply"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritRenameApplyPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SpiritRenameApplyPayload::index,
                    ByteBufCodecs.STRING_UTF8, SpiritRenameApplyPayload::name,
                    SpiritRenameApplyPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
