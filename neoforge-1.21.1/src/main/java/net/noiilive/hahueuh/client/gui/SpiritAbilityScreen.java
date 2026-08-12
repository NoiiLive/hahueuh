package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.noiilive.hahueuh.HahUeuh;
import net.noiilive.hahueuh.MobSpells;
import net.noiilive.hahueuh.NamedSpirit;

import java.util.ArrayList;
import java.util.List;

public class SpiritAbilityScreen extends Screen {

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "textures/gui/" + name + ".png");
    }

    private static final ResourceLocation BACKGROUND = tex("spirit_ability_background");
    private static final ResourceLocation ROW = tex("spirit_bind_row");
    private static final ResourceLocation SCROLL = tex("spirit_bind_scroll");
    private static final ResourceLocation BUTTON = tex("spirit_button");
    private static final ResourceLocation TOGGLE = tex("spirit_toggle");

    private static final int PANEL_W = 176;
    private static final int PANEL_H = 178;
    private static final int ROW_HEIGHT = 14;
    private static final int VISIBLE_ROWS = 7;
    private static final int LIST_Y = 26;
    private static final int ROW_W = 160;
    private static final int SCROLL_W = 3;
    private static final int TOGGLE_W = 12;
    private static final int TOGGLE_H = 12;
    private static final int BITS_PER_SPIRIT = 32;
    private static final int BUTTON_W = 76;
    private static final int BUTTON_H = 20;
    private static final int BUTTON_CAP = 8;
    private static final int SCROLL_H = 16;
    private static final int SCROLL_CAP = 4;

    private record Row(int abilityIndex, Component label) {}

    private final int namedOrdinal;
    private final Component spiritName;
    private final List<Row> rows = new ArrayList<>();
    private long locks;
    private int scroll;

    public SpiritAbilityScreen(int namedOrdinal, long locks, Component spiritName) {
        super(Component.translatable("hahueuh.screen.spirit_abilities"));
        this.namedOrdinal = namedOrdinal;
        this.locks = locks;
        this.spiritName = spiritName;

        NamedSpirit[] values = NamedSpirit.values();
        if (namedOrdinal >= 0 && namedOrdinal < values.length) {
            for (MobSpells.Entry entry : MobSpells.catalogueFor(values[namedOrdinal])) {
                int index = MobSpells.catalogueIndex(entry.id());
                if (index < 0) continue;
                rows.add(new Row(index, Component.translatable(
                        "hahueuh.ability." + entry.id().getPath())));
            }
        }
    }

    private int left() {
        return (this.width - PANEL_W) / 2;
    }

    private int top() {
        return (this.height - PANEL_H) / 2;
    }

    private int maxScroll() {
        return Math.max(0, rows.size() - VISIBLE_ROWS);
    }

    private boolean enabled(int abilityIndex) {
        return (locks & (1L << (namedOrdinal * BITS_PER_SPIRIT + abilityIndex))) == 0L;
    }

    private class SkinnedButton extends Button {
        SkinnedButton(int x, int y, int w, int h, Component label, OnPress onPress) {
            super(x, y, w, h, label, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            SlicedBlit.horizontal(graphics, BUTTON, getX(), getY(), this.width, this.height,
                    0f, isHovered() ? BUTTON_H : 0f, BUTTON_W, BUTTON_H, BUTTON_CAP,
                    BUTTON_W, BUTTON_H * 2);
            graphics.drawCenteredString(SpiritAbilityScreen.this.font, getMessage(),
                    getX() + this.width / 2, getY() + (this.height - 8) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        addRenderableWidget(new SkinnedButton(x + PANEL_W / 2 - 38, y + PANEL_H - 26, 76, 20,
                Component.translatable("hahueuh.gui.back"),
                b -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new net.noiilive.hahueuh.network.SpiritManageOpenPayload())));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
        int x = left();
        int y = top();
        graphics.blit(BACKGROUND, x, y, PANEL_W, PANEL_H, 0f, 0f, PANEL_W, PANEL_H, PANEL_W, PANEL_H);
        graphics.drawString(this.font, spiritName, x + 8, y + 7, 0xFF404040, false);

        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int index = row + scroll;
            if (index >= rows.size()) break;
            Row entry = rows.get(index);
            int rowY = y + LIST_Y + row * ROW_HEIGHT;
            boolean over = mouseX >= x + 8 && mouseX <= x + 8 + ROW_W
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (over) {
                graphics.blit(ROW, x + 8, rowY, ROW_W, ROW_HEIGHT,
                        0f, 0f, ROW_W, ROW_HEIGHT, ROW_W, ROW_HEIGHT);
            }
            boolean on = enabled(entry.abilityIndex());
            graphics.drawString(this.font, entry.label(), x + 11, rowY + 3,
                    on ? 0xFFFFFFFF : 0xFF6A6A6A, false);
            graphics.blit(TOGGLE, x + 8 + ROW_W - TOGGLE_W - 2, rowY + 1, TOGGLE_W, TOGGLE_H,
                    0f, on ? 0f : TOGGLE_H, TOGGLE_W, TOGGLE_H, TOGGLE_W, TOGGLE_H * 2);
        }

        if (maxScroll() > 0) {
            int trackH = VISIBLE_ROWS * ROW_HEIGHT;
            int thumbH = Math.max(8, trackH * VISIBLE_ROWS / rows.size());
            int thumbY = y + LIST_Y + (trackH - thumbH) * scroll / maxScroll();
            SlicedBlit.vertical(graphics, SCROLL, x + 8 + ROW_W + 1, thumbY, SCROLL_W, thumbH,
                    0f, 0f, SCROLL_W, SCROLL_H, SCROLL_CAP, SCROLL_W, SCROLL_H);
        }

        if (rows.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("hahueuh.gui.no_spirit_abilities"),
                    x + PANEL_W / 2, y + LIST_Y + 20, 0xFF6A6A6A);
        }

        for (net.minecraft.client.gui.components.Renderable widget : this.renderables) {
            widget.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = left();
            int y = top();
            for (int row = 0; row < VISIBLE_ROWS; row++) {
                int index = row + scroll;
                if (index >= rows.size()) break;
                int rowY = y + LIST_Y + row * ROW_HEIGHT;
                if (mouseX < x + 8 || mouseX > x + 8 + ROW_W) continue;
                if (mouseY < rowY || mouseY >= rowY + ROW_HEIGHT) continue;

                Row entry = rows.get(index);
                boolean next = !enabled(entry.abilityIndex());
                long bit = 1L << (namedOrdinal * BITS_PER_SPIRIT + entry.abilityIndex());
                locks = next ? locks & ~bit : locks | bit;
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new net.noiilive.hahueuh.network.SpiritManageTogglePayload(
                                namedOrdinal, entry.abilityIndex(), next));
                Minecraft.getInstance().getSoundManager().play(
                        net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                                net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0f));
                return true;
            }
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
