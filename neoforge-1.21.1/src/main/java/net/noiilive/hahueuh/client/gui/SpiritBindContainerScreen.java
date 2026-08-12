package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.noiilive.hahueuh.HahUeuh;
import net.noiilive.hahueuh.menu.SpiritBindMenu;

import java.util.ArrayList;
import java.util.List;

public class SpiritBindContainerScreen extends AbstractContainerScreen<SpiritBindMenu> {

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "textures/gui/" + name + ".png");
    }

    private static final ResourceLocation BACKGROUND = tex("spirit_bind_background");
    private static final ResourceLocation ROW = tex("spirit_bind_row");
    private static final ResourceLocation SCROLL = tex("spirit_bind_scroll");

    private static final int ROW_HEIGHT = 14;
    private static final int VISIBLE_ROWS = 6;
    private static final int LIST_X = 8;
    private static final int LIST_Y = 18;
    private static final int ROW_W = 160;
    private static final int SCROLL_W = 3;

    private static List<Component> entries = new ArrayList<>();
    private static List<Integer> stats = new ArrayList<>();
    private int scroll;
    private int hovered = -1;

    public static void setStats(List<Integer> list) {
        stats = new ArrayList<>(list);
    }

    public static void setEntries(List<Component> list) {
        entries = new ArrayList<>(list);
    }

    public SpiritBindContainerScreen(SpiritBindMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 217;
        this.inventoryLabelY = this.imageHeight - 97;
        this.titleLabelY = 6;
    }

    private int maxScroll() {
        return Math.max(0, entries.size() - VISIBLE_ROWS);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
        graphics.drawString(this.font, this.playerInventoryTitle,
                this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, imageWidth, imageHeight,
                0f, 0f, imageWidth, imageHeight, imageWidth, imageHeight);

        hovered = -1;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = row + scroll;
            if (index >= entries.size()) break;
            int rowY = topPos + LIST_Y + row * ROW_HEIGHT;
            int rowX = leftPos + LIST_X;
            boolean over = mouseX >= rowX && mouseX <= rowX + ROW_W
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (over) {
                hovered = index;
                graphics.blit(ROW, rowX, rowY, ROW_W, ROW_HEIGHT,
                        0f, 0f, ROW_W, ROW_HEIGHT, ROW_W, ROW_HEIGHT);
            }
            graphics.drawString(this.font, entries.get(index), rowX + 3, rowY + 3,
                    over ? 0xFFFFFFFF : 0xFF6A6A6A, false);
        }

        if (maxScroll() > 0) {
            int trackH = VISIBLE_ROWS * ROW_HEIGHT;
            int thumbH = Math.max(8, trackH * VISIBLE_ROWS / entries.size());
            int thumbY = topPos + LIST_Y + (trackH - thumbH) * scroll / maxScroll();
            graphics.blit(SCROLL, leftPos + LIST_X + ROW_W + 1, thumbY, SCROLL_W, thumbH,
                    0f, 0f, SCROLL_W, thumbH, SCROLL_W, thumbH);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (hovered >= 0) {
            java.util.List<Component> info = SpiritTooltip.lines(stats, hovered);
            if (!info.isEmpty()) graphics.renderComponentTooltip(this.font, info, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (maxScroll() > 0) {
            scroll = Mth.clamp(scroll - (int) Math.signum(deltaY), 0, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0 && hovered < entries.size()
                && !this.menu.anchorStack().isEmpty()) {
            net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
                    net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new net.noiilive.hahueuh.network.SpiritBindChoicePayload(hovered));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
