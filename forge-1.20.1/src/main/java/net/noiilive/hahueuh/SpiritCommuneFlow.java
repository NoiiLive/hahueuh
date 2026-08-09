package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Runs a commune attempt and holds the resulting offer until the player accepts or declines. */
public final class SpiritCommuneFlow {

    private static final Map<UUID, SpiritRecord> PENDING = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWN_UNTIL = new HashMap<>();

    private SpiritCommuneFlow() {
    }

    public static void attempt(ServerPlayer player) {
        long now = player.level().getGameTime();
        Long until = COOLDOWN_UNTIL.get(player.getUUID());
        if (until != null && now < until && !PlayerExemptions.skipsCooldowns(player)) {
            long seconds = (until - now) / 20L;
            player.displayClientMessage(Component.translatable("hahueuh.message.commune_cooldown", seconds)
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        // The cost is paid whether or not a spirit answers -- reaching out is the effort, not the
        // result -- so it is taken before the roll alongside the cooldown.
        // Creative pays no casting costs anywhere else in the mod, so it does not pay here either.
        int cost = PlayerExemptions.skipsCosts(player) ? 0 : ConfigMagic.SPIRIT_COMMUNE_MANA_COST.get();
        int have = net.noiilive.hahueuh.capability.PlayerData.get(player).getManaCurrent();
        if (have < cost) {
            player.displayClientMessage(Component.translatable("hahueuh.message.commune_no_mana", cost)
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (cost > 0) net.noiilive.hahueuh.capability.PlayerData.get(player).setManaCurrent(have - cost);

        COOLDOWN_UNTIL.put(player.getUUID(),
                now + ConfigMagic.SPIRIT_COMMUNE_COOLDOWN_MINUTES.get() * 60L * 20L);

        if (player.getRandom().nextDouble() * 100.0 >= SpiritCommune.successChance(player)) {
            // Deliberately the same message whether affinity or the chunk was to blame -- affinity is
            // hidden, and telling them which failed would leak it.
            player.displayClientMessage(Component.translatable("hahueuh.message.commune_failed")
                    .withStyle(ChatFormatting.DARK_GRAY), false);
            return;
        }

        SpiritRank rank = SpiritCommune.rollRank(player);
        // Named at the moment it answers, so the player meets it as a name rather than a category.
        // Rolled once, when the spirit is first met -- so two lesser spirits differ and one may already
        // be near promotion. Rebinding never rerolls it.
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

    /** Accepting adds the contract; declining simply drops it. Either way the offer is consumed. */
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
        COOLDOWN_UNTIL.remove(player);
    }
}
