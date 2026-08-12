package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.capability.PlayerData;

public final class Sorcery {

    public static final ResourceLocation PROTECTION_ID = new ResourceLocation(HahUeuh.MODID, "sorcery");

    private Sorcery() {}

    public static boolean heldBy(PlayerData data) {
        return data != null && DivineProtections.hasIn(data.getDivineProtections(), PROTECTION_ID);
    }

    public static boolean heldBy(net.minecraft.world.entity.LivingEntity entity) {
        return DivineProtections.has(entity, PROTECTION_ID);
    }

    public static void onLost(net.minecraft.server.level.ServerPlayer player) {
        StartingMagic.rerollGate(player);
        PlayerStats.rerollStat(player, net.noiilive.hahueuh.network.PlayerStat.MAGIC);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "hahueuh.message.sorcery_reset")
                .withStyle(net.minecraft.ChatFormatting.RED), false);
    }
}
