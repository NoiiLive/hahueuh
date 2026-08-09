package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.HahUeuh;

/** "[Spirit] would like to form a contract." with accept and decline. */
public class SpiritOfferScreen extends Screen {

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "textures/gui/" + name + ".png");
    }

    private static final ResourceLocation BACKGROUND = tex("spirit_offer_background");
    private static final ResourceLocation BUTTON = tex("spirit_button");

    private static final int PANEL_W = 176;
    private static final int PANEL_H = 80;

    private final String spiritName;
    private final Component descriptor;

    public SpiritOfferScreen(String spiritName, int school, int rank) {
        super(Component.translatable("hahueuh.screen.spirit_offer"));
        this.spiritName = spiritName;
        this.descriptor = net.noiilive.hahueuh.SpiritContracts.elementalName(
                net.noiilive.hahueuh.MagicSchool.values()[school],
                net.noiilive.hahueuh.SpiritRank.values()[rank]);
    }

    public static void open(String spiritName, int school, int rank) {
        Minecraft.getInstance().setScreen(new SpiritOfferScreen(spiritName, school, rank));
    }

    private int left() {
        return (this.width - PANEL_W) / 2;
    }

    private int top() {
        return (this.height - PANEL_H) / 2;
    }

    private class SkinnedButton extends Button {
        SkinnedButton(int x, int y, int w, int h, Component label, OnPress onPress) {
            super(x, y, w, h, label, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blit(BUTTON, getX(), getY(), this.width, this.height,
                    0f, isHovered() ? this.height : 0f, this.width, this.height,
                    this.width, this.height * 2);
            graphics.drawCenteredString(SpiritOfferScreen.this.font, getMessage(),
                    getX() + this.width / 2, getY() + (this.height - 8) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        addRenderableWidget(new SkinnedButton(x + 8, y + PANEL_H - 28, 76, 20,
                Component.translatable("hahueuh.gui.accept"), b -> reply(true)));
        addRenderableWidget(new SkinnedButton(x + PANEL_W - 84, y + PANEL_H - 28, 76, 20,
                Component.translatable("hahueuh.gui.decline"), b -> reply(false)));
    }

    private boolean replied;

    private void reply(boolean accept) {
        if (replied) return;
        replied = true;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new net.noiilive.hahueuh.network.SpiritOfferReplyPayload(accept));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
        int x = left();
        int y = top();
        graphics.blit(BACKGROUND, x, y, PANEL_W, PANEL_H, 0f, 0f, PANEL_W, PANEL_H, PANEL_W, PANEL_H);

        // Split so a long name plus descriptor cannot run past the panel: who it is, then what it
        // wants.
        line(graphics, Component.translatable("hahueuh.message.spirit_offer_who", spiritName, descriptor),
                x + PANEL_W / 2, y + 18);
        line(graphics, Component.translatable("hahueuh.message.spirit_offer_what"),
                x + PANEL_W / 2, y + 32);

        // NOT super.render: Screen.render repaints the menu backdrop over the panel.
        for (net.minecraft.client.gui.components.Renderable widget : this.renderables) {
            widget.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    /**
     * Vanilla's built-in shadow is a fixed dark offset, which reads as a heavy black outline on a
     * light panel. Drawn by hand instead: a pale shadow beneath dark text.
     */
    private void line(GuiGraphics graphics, Component text, int centreX, int y) {
        int width = this.font.width(text);
        int x = centreX - width / 2;
        graphics.drawString(this.font, text, x + 1, y + 1, 0xFF8B8B8B, false);
        graphics.drawString(this.font, text, x, y, 0xFF3F3F3F, false);
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {
    }

    /** Escape declines rather than leaving the offer dangling for the next Accept to claim. */
    @Override
    public void onClose() {
        if (!replied) reply(false);
        else super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
