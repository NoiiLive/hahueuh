package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.noiilive.hahueuh.HahUeuh;

import java.util.ArrayList;
import java.util.List;

public class OdLagnaChoiceScreen extends Screen {

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "textures/gui/" + name + ".png");
    }

    private static final ResourceLocation BACKGROUND = tex("spirit_ability_background");
    private static final ResourceLocation ROW = tex("spirit_bind_row");
    private static final ResourceLocation SCROLL = tex("spirit_bind_scroll");
    private static final ResourceLocation BUTTON = tex("spirit_button");

    private static final int PANEL_W = 176;
    private static final int PANEL_H = 178;
    private static final int ROW_HEIGHT = 14;
    private static final int VISIBLE_ROWS = 7;
    private static final int LIST_Y = 26;
    private static final int ROW_W = 160;
    private static final int SCROLL_W = 3;
    private static final int SCROLL_H = 16;
    private static final int SCROLL_CAP = 4;
    private static final int BUTTON_W = 76;
    private static final int BUTTON_H = 20;
    private static final int BUTTON_CAP = 8;

    class SkinnedButton extends Button {
        SkinnedButton(int x, int y, int w, int h, Component label, OnPress onPress) {
            super(x, y, w, h, label, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            SlicedBlit.horizontal(graphics, BUTTON, getX(), getY(), this.width, this.height,
                    0f, isHovered() ? BUTTON_H : 0f, BUTTON_W, BUTTON_H, BUTTON_CAP,
                    BUTTON_W, BUTTON_H * 2);
            int colour = this.active ? 0xFFFFFFFF : 0xFFA0A0A0;
            graphics.drawCenteredString(OdLagnaChoiceScreen.this.font, getMessage(),
                    getX() + this.width / 2, getY() + (this.height - 8) / 2, colour);
        }
    }

    private final int mode;
    private final List<Component> names;
    private Button confirmButton;
    private int scroll;
    private int hovered = -1;
    private int selected = -1;

    public OdLagnaChoiceScreen(int mode, List<Component> names) {
        super(Component.translatable(mode == 0
                ? "hahueuh.screen.request_protection" : "hahueuh.screen.remove_protection"));
        this.mode = mode;
        this.names = names;
    }

    public static void open(net.noiilive.hahueuh.network.OdLagnaListPayload payload) {
        List<Component> list = new ArrayList<>();
        for (String id : payload.entries()) {
            ResourceLocation parsed = ResourceLocation.tryParse(id);
            list.add(parsed == null ? Component.literal(id)
                    : Component.translatable("hahueuh.divine_protection." + parsed.getPath() + ".short"));
        }
        Minecraft.getInstance().setScreen(new OdLagnaChoiceScreen(payload.mode(), list));
    }

    private int left() {
        return (this.width - PANEL_W) / 2;
    }

    private int top() {
        return (this.height - PANEL_H) / 2;
    }

    private int maxScroll() {
        return Math.max(0, names.size() - VISIBLE_ROWS);
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        this.confirmButton = addRenderableWidget(new SkinnedButton(
                x + (PANEL_W - BUTTON_W) / 2, y + 146, BUTTON_W, BUTTON_H,
                Component.translatable(mode == 0
                        ? "hahueuh.gui.request_confirm" : "hahueuh.gui.remove_confirm"),
                b -> confirm()));
        refreshButtons();
    }

    private void refreshButtons() {
        this.confirmButton.active = selected >= 0 && selected < names.size();
    }

    private void confirm() {
        int index = selected;
        if (index < 0 || index >= names.size()) return;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new net.noiilive.hahueuh.network.OdLagnaChoosePayload(mode, index));
        Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                        net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
        int x = left();
        int y = top();
        graphics.blit(BACKGROUND, x, y, PANEL_W, PANEL_H, 0f, 0f, PANEL_W, PANEL_H, PANEL_W, PANEL_H);
        graphics.drawString(this.font, this.title, x + 8, y + 7, 0xFF404040, false);

        hovered = -1;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = row + scroll;
            if (index >= names.size()) break;
            int rowY = y + LIST_Y + row * ROW_HEIGHT;
            boolean over = mouseX >= x + 8 && mouseX <= x + 8 + ROW_W
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (over) hovered = index;
            if (over || index == selected) {
                graphics.blit(ROW, x + 8, rowY, ROW_W, ROW_HEIGHT,
                        0f, 0f, ROW_W, ROW_HEIGHT, ROW_W, ROW_HEIGHT);
            }
            graphics.drawString(this.font, names.get(index), x + 11, rowY + 3, 0xFFFFFFFF, false);
        }

        if (maxScroll() > 0) {
            int trackH = VISIBLE_ROWS * ROW_HEIGHT;
            int thumbH = Math.max(8, trackH * VISIBLE_ROWS / names.size());
            int thumbY = y + LIST_Y + (trackH - thumbH) * scroll / maxScroll();
            SlicedBlit.vertical(graphics, SCROLL, x + 8 + ROW_W + 1, thumbY, SCROLL_W, thumbH,
                    0f, 0f, SCROLL_W, SCROLL_H, SCROLL_CAP, SCROLL_W, SCROLL_H);
        }

        if (names.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("hahueuh.gui.no_protections"),
                    x + PANEL_W / 2, y + LIST_Y + 20, 0xFF6A6A6A);
        }

        for (net.minecraft.client.gui.components.Renderable widget : this.renderables) {
            widget.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0) {
            selected = hovered;
            refreshButtons();
            Minecraft.getInstance().getSoundManager().play(
                    net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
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
    public boolean isPauseScreen() {
        return false;
    }
}
