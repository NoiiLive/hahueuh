package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

import java.util.List;

/** S2C: the spirits this player may rename, in the order the client must index into. */
public record SpiritRenameListPayload(List<String> entries) implements CustomPacketPayload {

    public static final Type<SpiritRenameListPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_rename_list"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritRenameListPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
                    SpiritRenameListPayload::entries,
                    SpiritRenameListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
