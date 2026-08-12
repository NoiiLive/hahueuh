package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

public final class Sorcery {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "sorcery");

    private Sorcery() {}

    public static boolean heldBy(IAttachmentHolder holder) {
        return holder instanceof net.minecraft.world.entity.LivingEntity entity
                && DivineProtections.has(entity, PROTECTION_ID);
    }

    public static void onLost(net.minecraft.server.level.ServerPlayer player) {
        StartingMagic.rerollGate(player);
        PlayerStats.rerollStat(player, net.noiilive.hahueuh.network.PlayerStat.MAGIC);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "hahueuh.message.sorcery_reset")
                .withStyle(net.minecraft.ChatFormatting.RED), false);
    }
}
