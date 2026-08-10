package net.noiilive.hahueuh.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.noiilive.hahueuh.SpiritAnchor;
import net.noiilive.hahueuh.SpiritAnchorData;

@net.neoforged.fml.common.EventBusSubscriber(modid = net.noiilive.hahueuh.HahUeuh.MODID,
        value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class SpiritAnchorTooltip {

    private SpiritAnchorTooltip() {
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void onItemTooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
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
