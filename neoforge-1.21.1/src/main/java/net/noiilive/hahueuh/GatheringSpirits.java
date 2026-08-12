package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class GatheringSpirits {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "gathering_spirits");

    private GatheringSpirits() {}

    public static boolean heldBy(Player player) {
        return DivineProtections.has(player, PROTECTION_ID);
    }

    public static void onLost(net.minecraft.server.level.ServerPlayer player) {
        SpiritAffinity.reroll(player);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "hahueuh.message.gathering_spirits_affinity_reset")
                .withStyle(net.minecraft.ChatFormatting.RED), false);
    }

    public static double rankWeightMultiplier(Player player, SpiritRank rank) {
        if (!heldBy(player)) return 1.0;
        return Math.pow(ConfigDivineProtection.GATHERING_SPIRITS_RARITY_MULTIPLIER.get(), rank.ordinal());
    }
}
