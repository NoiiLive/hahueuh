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
import net.noiilive.hahueuh.network.SpiritManageListPayload;

import java.util.ArrayList;
import java.util.List;

public class SpiritManageScreen extends Screen {

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "textures/gui/" + name + ".png");
    }

    private static final ResourceLocation BACKGROUND = tex("spirit_manage_background");
    private static final ResourceLocation ROW = tex("spirit_bind_row");
    private static final ResourceLocation SCROLL = tex("spirit_bind_scroll");
    private static final ResourceLocation BUTTON = tex("spirit_button");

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
            graphics.drawCenteredString(SpiritManageScreen.this.font, getMessage(),
                    getX() + this.width / 2, getY() + (this.height - 8) / 2, colour);
        }
    }

    private static final int BUTTON_W = 76;
    private static final int BUTTON_H = 20;
    private static final int BUTTON_CAP = 8;
    private static final int SCROLL_H = 16;
    private static final int SCROLL_CAP = 4;

    private static final int PANEL_W = 176;
    private static final int PANEL_H = 178;
    private static final int ROW_HEIGHT = 14;
    private static final int VISIBLE_ROWS = 5;
    private static final int LIST_Y = 64;
    private static final int ROW_W = 160;
    private static final int SCROLL_W = 3;

    private final List<Component> entries;
    private final List<Integer> namedOrdinals;
    private final List<Integer> stats;
    private final long abilityLocks;

    private EditBox field;
    private Button saveButton;
    private Button clearButton;
    private Button severButton;
    private Button abilitiesButton;

    private int scroll;
    private int hovered = -1;
    private int selected = -1;

    public SpiritManageScreen(List<Component> entries, List<Integer> namedOrdinals, long abilityLocks,
                              List<Integer> stats) {
        super(Component.translatable("hahueuh.screen.manage_spirits"));
        this.entries = entries;
        this.namedOrdinals = namedOrdinals;
        this.abilityLocks = abilityLocks;
        this.stats = stats;
    }

    public static void open(SpiritManageListPayload payload) {
        if (payload.entries().isEmpty()) {
            Minecraft.getInstance().setScreen(null);
            return;
        }
        List<Component> list = new ArrayList<>();
        for (String name : payload.entries()) list.add(Component.literal(name));
        Minecraft.getInstance().setScreen(
                new SpiritManageScreen(list, payload.namedOrdinals(), payload.abilityLocks(), payload.stats()));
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

    private int namedOrdinalAt(int index) {
        if (index < 0 || index >= namedOrdinals.size()) return -1;
        return namedOrdinals.get(index);
    }

    private boolean selectedIsNamed() {
        return namedOrdinalAt(selected) >= 0;
    }

    @Override
    protected void init() {
        int x = left();
        int y = top();
        this.field = new EditBox(this.font, x + 7, y + 19, PANEL_W - 14, 18,
                Component.translatable("hahueuh.screen.manage_spirits"));
        this.field.setMaxLength(32);
        addRenderableWidget(this.field);

        int rowY = y + 40;
        this.saveButton = addRenderableWidget(new SkinnedButton(x + 8, rowY, 76, 20,
                Component.translatable("hahueuh.gui.save"), b -> rename(this.field.getValue())));
        this.clearButton = addRenderableWidget(new SkinnedButton(x + PANEL_W - 84, rowY, 76, 20,
                Component.translatable("hahueuh.gui.clear"), b -> rename("")));

        int bottomY = y + 146;
        this.severButton = addRenderableWidget(new SkinnedButton(x + 8, bottomY, 76, 20,
                Component.translatable("hahueuh.gui.sever_contract"), b -> sever()));
        this.abilitiesButton = addRenderableWidget(new SkinnedButton(x + PANEL_W - 84, bottomY, 76, 20,
                Component.translatable("hahueuh.gui.edit_abilities"), b -> openAbilities()));

        refreshButtons();
    }

    private void refreshButtons() {
        boolean any = selected >= 0 && selected < entries.size();
        boolean named = selectedIsNamed();
        this.field.setEditable(any && !named);
        this.saveButton.active = any && !named;
        this.clearButton.active = any && !named;
        this.severButton.active = any;
        this.abilitiesButton.visible = named;
        this.abilitiesButton.active = named;
        this.severButton.setWidth(named ? 76 : PANEL_W - 16);
    }

    private void rename(String name) {
        if (selected < 0 || selected >= entries.size() || selectedIsNamed()) return;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new net.noiilive.hahueuh.network.SpiritManageRenamePayload(selected, name));
    }

    private void sever() {
        if (selected < 0 || selected >= entries.size()) return;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new net.noiilive.hahueuh.network.SpiritManageSeverPayload(selected));
    }

    private void openAbilities() {
        int ordinal = namedOrdinalAt(selected);
        if (ordinal < 0) return;
        Minecraft.getInstance().setScreen(
                new SpiritAbilityScreen(ordinal, abilityLocks, entries.get(selected)));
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
            int colour = index == selected || over ? 0xFFFFFFFF : 0xFF6A6A6A;
            graphics.drawString(this.font, entries.get(index), x + 11, rowY + 3, colour, false);
            if (namedOrdinalAt(index) >= 0) {
                graphics.drawString(this.font, Component.translatable("hahueuh.gui.spirit_bound_tag"),
                        x + 8 + ROW_W - 30, rowY + 3, 0xFF8A6ABF, false);
            }
        }

        if (maxScroll() > 0) {
            int trackH = VISIBLE_ROWS * ROW_HEIGHT;
            int thumbH = Math.max(8, trackH * VISIBLE_ROWS / entries.size());
            int thumbY = y + LIST_Y + (trackH - thumbH) * scroll / maxScroll();
            SlicedBlit.vertical(graphics, SCROLL, x + 8 + ROW_W + 1, thumbY, SCROLL_W, thumbH,
                    0f, 0f, SCROLL_W, SCROLL_H, SCROLL_CAP, SCROLL_W, SCROLL_H);
        }

        for (net.minecraft.client.gui.components.Renderable widget : this.renderables) {
            widget.render(graphics, mouseX, mouseY, partialTick);
        }

        if (hovered >= 0) {
            java.util.List<Component> info = SpiritTooltip.lines(stats, hovered);
            if (!info.isEmpty()) graphics.renderComponentTooltip(this.font, info, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0) {
            selected = hovered;
            this.field.setValue(selectedIsNamed() ? "" : entries.get(selected).getString());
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
