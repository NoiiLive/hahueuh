package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.noiilive.hahueuh.HahUeuh;

import java.util.ArrayList;
import java.util.List;

/**
 * Renames a contracted spirit: pick one from the list, type a name, Save or Clear.
 *
 * <p>The client only ever sends back the INDEX of the entry it was offered plus the text, so it
 * cannot rename a spirit the player does not hold.
 */
public class SpiritRenameScreen extends Screen {

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "textures/gui/" + name + ".png");
    }

    private static final ResourceLocation BACKGROUND = tex("spirit_rename_background");
    private static final ResourceLocation ROW = tex("spirit_bind_row");
    private static final ResourceLocation SCROLL = tex("spirit_bind_scroll");
    private static final ResourceLocation BUTTON = tex("spirit_button");

    /**
     * A button drawn from our own placeholder sheet rather than the vanilla widget atlas, so the
     * screen restyles by replacing spirit_button.png (76x40: idle on top, hovered beneath).
     */
    private class SkinnedButton extends Button {
        SkinnedButton(int x, int y, int w, int h, Component label, OnPress onPress) {
            super(x, y, w, h, label, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blit(BUTTON, getX(), getY(), this.width, this.height,
                    0f, isHovered() ? this.height : 0f, this.width, this.height,
                    this.width, this.height * 2);
            int colour = this.active ? 0xFFFFFFFF : 0xFFA0A0A0;
            graphics.drawCenteredString(SpiritRenameScreen.this.font, getMessage(),
                    getX() + this.width / 2, getY() + (this.height - 8) / 2, colour);
        }
    }

    private static final int PANEL_W = 176;
    private static final int PANEL_H = 178;
    private static final int ROW_HEIGHT = 14;
    private static final int VISIBLE_ROWS = 6;
    private static final int LIST_Y = 44;
    private static final int ROW_W = 160;
    private static final int SCROLL_W = 3;

    private final List<Component> entries;
    private EditBox field;
    private int scroll;
    private int hovered = -1;
    private int selected = -1;

    public SpiritRenameScreen(List<Component> entries) {
        super(Component.translatable("hahueuh.screen.rename_spirit"));
        this.entries = entries;
    }

    public static void open(List<String> names) {
        List<Component> list = new ArrayList<>();
        for (String name : names) list.add(Component.literal(name));
        Minecraft.getInstance().setScreen(new SpiritRenameScreen(list));
    }

    private int left() {
        return (this.width - PANEL_W) / 2;
    }

    private int top() {
        return (this.height - PANEL_H) / 2;
    }

    private int maxScroll() {
        return Math.max(0, entries.size() - VISIBLE_ROWS);
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        this.field = new EditBox(this.font, x + 7, y + 19, PANEL_W - 14, 18,
                Component.translatable("hahueuh.screen.rename_spirit"));
        this.field.setMaxLength(32);
        addRenderableWidget(this.field);

        addRenderableWidget(new SkinnedButton(x + 8, y + PANEL_H - 28, 76, 20,
                Component.translatable("hahueuh.gui.save"), b -> send(this.field.getValue())));
        addRenderableWidget(new SkinnedButton(x + PANEL_W - 84, y + PANEL_H - 28, 76, 20,
                Component.translatable("hahueuh.gui.clear"), b -> send("")));
    }

    /** An empty name clears back to the generic form, which is what Clear sends. */
    private void send(String name) {
        if (selected < 0 || selected >= entries.size()) return;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new net.noiilive.hahueuh.network.SpiritRenameApplyPayload(selected, name));
        this.onClose();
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
            if (index >= entries.size()) break;
            int rowY = y + LIST_Y + row * ROW_HEIGHT;
            boolean over = mouseX >= x + 8 && mouseX <= x + 8 + ROW_W
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (over) hovered = index;
            if (over || index == selected) {
                graphics.blit(ROW, x + 8, rowY, ROW_W, ROW_HEIGHT,
                        0f, 0f, ROW_W, ROW_HEIGHT, ROW_W, ROW_HEIGHT);
            }
            graphics.drawString(this.font, entries.get(index), x + 11, rowY + 3,
                    index == selected || over ? 0xFFFFFFFF : 0xFF6A6A6A, false);
        }

        if (maxScroll() > 0) {
            int trackH = VISIBLE_ROWS * ROW_HEIGHT;
            int thumbH = Math.max(8, trackH * VISIBLE_ROWS / entries.size());
            int thumbY = y + LIST_Y + (trackH - thumbH) * scroll / maxScroll();
            graphics.blit(SCROLL, x + 8 + ROW_W + 1, thumbY, SCROLL_W, thumbH,
                    0f, 0f, SCROLL_W, thumbH, SCROLL_W, thumbH);
        }

        // NOT super.render: Screen.render calls renderBackground FIRST, which would repaint the menu
        // backdrop straight over the panel we just drew and tint the whole screen. Render the widgets
        // ourselves instead.
        for (net.minecraft.client.gui.components.Renderable widget : this.renderables) {
            widget.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {
        // 1.21 blurs the world behind menus; 1.20.1 does not, and the two trees must match.
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0) {
            selected = hovered;
            // Seed the field with the current name so editing beats retyping.
            this.field.setValue(entries.get(selected).getString());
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
