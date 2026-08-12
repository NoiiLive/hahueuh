package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.noiilive.hahueuh.network.PlayerStat;

public final class StatMastery {

    public static final ResourceLocation UNARMED_COMBAT_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "unarmed_combat");
    public static final ResourceLocation WEAPON_GOD_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "weapon_god");

    private StatMastery() {}

    public static ResourceLocation protectionFor(PlayerStat stat) {
        if (stat == PlayerStat.STRENGTH) return UNARMED_COMBAT_ID;
        if (stat == PlayerStat.COMBAT) return WEAPON_GOD_ID;
        return null;
    }

    public static PlayerStat statFor(ResourceLocation id) {
        if (UNARMED_COMBAT_ID.equals(id)) return PlayerStat.STRENGTH;
        if (WEAPON_GOD_ID.equals(id)) return PlayerStat.COMBAT;
        return null;
    }

    public static boolean masters(IAttachmentHolder holder, PlayerStat stat) {
        ResourceLocation id = protectionFor(stat);
        if (id == null) return false;
        return holder instanceof net.minecraft.world.entity.LivingEntity entity
                && DivineProtections.has(entity, id);
    }

    public static int bonusFor(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        ResourceLocation id = protectionFor(stat);
        if (id == null || !DivineProtections.has(entity, id)) return 0;
        return ConfigDivineProtection.STAT_MASTERY_BONUS.getAsInt();
    }

    public static void onLost(ServerPlayer player, ResourceLocation id) {
        PlayerStat stat = statFor(id);
        if (stat == null) return;
        PlayerStats.rerollStat(player, stat);
        player.displayClientMessage(Component.translatable("hahueuh.message.stat_mastery_reset",
                Component.translatable(stat.translationKey)).withStyle(ChatFormatting.RED), false);
    }
}
