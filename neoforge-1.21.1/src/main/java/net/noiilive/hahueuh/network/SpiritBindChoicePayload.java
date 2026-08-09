package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

/** C2S: which entry of the menu the player picked. Re-validated server-side before binding. */
public record SpiritBindChoicePayload(int index) implements CustomPacketPayload {

    public static final Type<SpiritBindChoicePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_bind_choice"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritBindChoicePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SpiritBindChoicePayload::index,
                    SpiritBindChoicePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
