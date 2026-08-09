package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.noiilive.hahueuh.HahUeuh;

import java.util.List;

/**
 * Picks which contracted-but-unbound spirit to seal into an anchor.
 *
 * <p>Every part is a texture, not a code-drawn primitive, so the look can be changed by editing the
 * PNGs alone: spirit_bind_background, spirit_bind_row, spirit_bind_scroll.
 */
public final class SpiritBindScreen extends Screen {

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "textures/gui/" + name + ".png");
    }

    // Placeholder art sized to the layout constants below. To restyle the menu, replace the PNGs --
    // nothing here needs editing so long as the dimensions stay the same.
    private static final ResourceLocation BACKGROUND = tex("spirit_bind_background");
    private static final ResourceLocation ROW = tex("spirit_bind_row");
    private static final ResourceLocation SCROLL = tex("spirit_bind_scroll");

    private static final int ROW_HEIGHT = 14;
    private static final int VISIBLE_ROWS = 8;
    private static final int PANEL_W = 180;
    private static final int PANEL_H = 136;
    private static final int ROW_W = 172;
    private static final int SCROLL_W = 3;

    private final List<Component> entries;
    private int scroll;
    private int hovered = -1;

    public SpiritBindScreen(List<Component> entries) {
        super(Component.translatable("hahueuh.screen.bind_spirit"));
        this.entries = entries;
    }

    private int maxScroll() {
        return Math.max(0, entries.size() - VISIBLE_ROWS);
    }

    private int panelX() {
        return (this.width - PANEL_W) / 2;
    }

    private int panelY() {
        return (this.height - PANEL_H) / 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // NOT Screen.renderBackground: on 1.21 that applies the vanilla menu blur, which 1.20.1 does
        // not, so the two trees looked different. An explicit dim keeps them identical.
        graphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);

        int x = panelX();
        int y = panelY();
        graphics.blit(BACKGROUND, x, y, PANEL_W, PANEL_H, 0f, 0f, PANEL_W, PANEL_H, PANEL_W, PANEL_H);

        graphics.drawString(this.font, this.title, x + 8, y + 7, 0xFFE9C7FF, false);

        hovered = -1;
        int listTop = y + 20;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = row + scroll;
            if (index >= entries.size()) break;
            int rowY = listTop + row * ROW_HEIGHT;
            boolean over = mouseX >= x + 4 && mouseX <= x + PANEL_W - 4
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (over) {
                hovered = index;
                graphics.blit(ROW, x + 4, rowY, ROW_W, ROW_HEIGHT, 0f, 0f, ROW_W, ROW_HEIGHT, ROW_W, ROW_HEIGHT);
            }
            graphics.drawString(this.font, entries.get(index), x + 8, rowY + 3,
                    over ? 0xFFFFFFFF : 0xFFBFBFBF, false);
        }

        if (maxScroll() > 0) {
            // Thumb height tracks how much of the list is on screen, so a long list reads as long.
            int trackTop = listTop;
            int trackH = VISIBLE_ROWS * ROW_HEIGHT;
            int thumbH = Math.max(8, trackH * VISIBLE_ROWS / entries.size());
            int thumbY = trackTop + (trackH - thumbH) * scroll / maxScroll();
            graphics.blit(SCROLL, x + PANEL_W - 6, thumbY, SCROLL_W, thumbH,
                    0f, 0f, SCROLL_W, thumbH, SCROLL_W, thumbH);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    /**
     * Belt and braces against the 1.21 menu blur: the backdrop is drawn by hand and this hook is
     * neutralised, so nothing can reintroduce it through a path that calls it indirectly.
     */
    @Override
    protected void renderBlurredBackground(float partialTick) {
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        scroll = Mth.clamp(scroll - (int) Math.signum(deltaY), 0, maxScroll());
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0 && hovered < entries.size()) {
            choose(hovered);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void choose(int index) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new net.noiilive.hahueuh.network.SpiritBindChoicePayload(index));
        this.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
