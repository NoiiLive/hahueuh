package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

import java.util.List;

/** S2C: the unbound spirits the player may bind, in the order the screen should list them. */
public record SpiritBindMenuPayload(List<String> entries) implements CustomPacketPayload {

    public static final Type<SpiritBindMenuPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_bind_menu"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritBindMenuPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SpiritBindMenuPayload::entries,
                    SpiritBindMenuPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
