package net.noiilive.hahueuh.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

import java.util.List;

public record SpiritManageListPayload(List<String> entries, List<Integer> namedOrdinals, long abilityLocks,
                                      List<Integer> stats)
        implements CustomPacketPayload {

    public static final Type<SpiritManageListPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "spirit_manage_list"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiritManageListPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), SpiritManageListPayload::entries,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), SpiritManageListPayload::namedOrdinals,
                    ByteBufCodecs.VAR_LONG, SpiritManageListPayload::abilityLocks,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), SpiritManageListPayload::stats,
                    SpiritManageListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
