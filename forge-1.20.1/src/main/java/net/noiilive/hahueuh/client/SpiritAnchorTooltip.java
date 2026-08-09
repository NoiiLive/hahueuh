package net.noiilive.hahueuh.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.noiilive.hahueuh.SpiritAnchor;
import net.noiilive.hahueuh.SpiritAnchorData;

/**
 * Spells out exactly what a bound anchor holds. The orb HUD only shows a school total, so without
 * this a player carrying several stones has no way to tell which one holds what.
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = net.noiilive.hahueuh.HahUeuh.MODID,
        bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.FORGE,
        value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class SpiritAnchorTooltip {

    private SpiritAnchorTooltip() {
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onItemTooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent event) {
        SpiritAnchorData data = SpiritAnchor.read(event.getItemStack());
        if (data == null) return;

        event.getToolTip().add(data.displayName().copy().withStyle(ChatFormatting.LIGHT_PURPLE));
        if (!data.isNamed()) {
            event.getToolTip().add(Component.translatable("hahueuh.tooltip.anchor_level",
                    data.level(), data.exp(), net.noiilive.hahueuh.SpiritLevels.progressPerLevel())
                    .withStyle(ChatFormatting.YELLOW));
        }
        event.getToolTip().add(Component.translatable("hahueuh.tooltip.anchor_mana",
                Math.min(data.mana(), data.capacity()), data.capacity()).withStyle(ChatFormatting.AQUA));
        event.getToolTip().add(Component.translatable("hahueuh.tooltip.anchor_output",
                data.output()).withStyle(ChatFormatting.GRAY));
        event.getToolTip().add(Component.translatable("hahueuh.tooltip.anchor_efficiency",
                data.efficiency()).withStyle(ChatFormatting.GRAY));
    }
}
