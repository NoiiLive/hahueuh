package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Puts the bound spirit's exact figures on the anchor itself, since that is now where it lives. */
public final class SpiritAnchorTooltip {

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onTooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent event) {
        SpiritAnchorData data = SpiritAnchor.read(event.getItemStack());
        if (data == null) return;

        event.getToolTip().add(data.displayName().copy().withStyle(ChatFormatting.LIGHT_PURPLE));
        event.getToolTip().add(Component.translatable("hahueuh.tooltip.anchor_mana",
                Math.min(data.mana(), data.capacity()), data.capacity()).withStyle(ChatFormatting.AQUA));
        event.getToolTip().add(Component.translatable("hahueuh.tooltip.anchor_gate",
                data.output(), data.efficiency()).withStyle(ChatFormatting.GRAY));
    }
}
