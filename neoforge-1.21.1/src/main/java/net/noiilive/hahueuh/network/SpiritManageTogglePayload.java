package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

public record SpiritManageTogglePayload(int namedOrdinal, int abilityIndex, boolean enabled)
        implements CustomPacketPayload {

    public static final Type<SpiritManageTogglePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_manage_toggle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritManageTogglePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SpiritManageTogglePayload::namedOrdinal,
                    ByteBufCodecs.VAR_INT, SpiritManageTogglePayload::abilityIndex,
                    ByteBufCodecs.BOOL, SpiritManageTogglePayload::enabled,
                    SpiritManageTogglePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
