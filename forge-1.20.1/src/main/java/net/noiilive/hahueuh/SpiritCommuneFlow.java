package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SpiritCommuneFlow {

    private static final Map<UUID, SpiritRecord> PENDING = new HashMap<>();

    private SpiritCommuneFlow() {
    }

    public static void attempt(ServerPlayer player) {
        if (OdLagna.refusesSpirits(player)) return;
        if (player.getRandom().nextDouble() * 100.0 >= SpiritCommune.successChance(player)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.commune_failed")
                    .withStyle(ChatFormatting.DARK_GRAY), true);
            return;
        }

        SpiritRank rank = SpiritCommune.rollRank(player);
        SpiritRecord offer = SpiritRecord.create(SpiritCommune.rollSchool(player), rank, UUID.randomUUID())
                .withGeneratedName(SpiritNames.generate(rank, player.getRandom()))
                .withLevel(SpiritLevels.rollStartingLevel(rank, player.getRandom()), 0);
        PENDING.put(player.getUUID(), offer);
        if (player.level() instanceof net.minecraft.server.level.ServerLevel level) {
            level.sendParticles(ModParticles.get(offer.rank(), offer.school()),
                    player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.9, 0.8, 0.9, 0.02);
        }
        net.noiilive.hahueuh.network.ModNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new net.noiilive.hahueuh.network.SpiritOfferPacket(offer.name(), offer.school().ordinal(), offer.rank().ordinal()));
    }

    public static void resolve(ServerPlayer player, boolean accept) {
        SpiritRecord offer = PENDING.remove(player.getUUID());
        if (offer == null) return;
        if (!accept) {
            player.displayClientMessage(Component.translatable("hahueuh.message.commune_declined")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        java.util.List<SpiritRecord> roster = new java.util.ArrayList<>(SpiritData.roster(player));
        roster.add(offer);
        SpiritData.setRoster(player, roster);
        player.displayClientMessage(Component.translatable("hahueuh.message.commune_contracted",
                        offer.displayName()).withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }

    public static void clear(UUID player) {
        PENDING.remove(player);
    }
}
