package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.network.PlayerStat;

public final class StatMastery {

    public static final ResourceLocation UNARMED_COMBAT_ID = new ResourceLocation(HahUeuh.MODID, "unarmed_combat");
    public static final ResourceLocation WEAPON_GOD_ID = new ResourceLocation(HahUeuh.MODID, "weapon_god");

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

    public static boolean masters(PlayerData data, PlayerStat stat) {
        ResourceLocation id = protectionFor(stat);
        return id != null && data != null
                && DivineProtections.heldIn(data.getDivineProtections()).contains(id);
    }

    public static boolean masters(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        ResourceLocation id = protectionFor(stat);
        return id != null && DivineProtections.has(entity, id);
    }

    public static int bonusFor(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        if (!masters(entity, stat)) return 0;
        return ConfigDivineProtection.STAT_MASTERY_BONUS.get();
    }

    public static void onLost(ServerPlayer player, ResourceLocation id) {
        PlayerStat stat = statFor(id);
        if (stat == null) return;
        PlayerStats.rerollStat(player, stat);
        player.displayClientMessage(Component.translatable("hahueuh.message.stat_mastery_reset",
                Component.translatable(stat.translationKey)).withStyle(ChatFormatting.RED), false);
    }
}
