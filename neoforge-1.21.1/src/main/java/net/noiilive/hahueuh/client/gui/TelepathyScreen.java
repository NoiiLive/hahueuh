package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class TelepathyScreen extends Screen {

    private static final int FIELD_W = 220;
    private static final int FIELD_H = 20;
    private static final int ROW_GAP = 6;
    private static final int ROW_H = 12;
    private static final int VISIBLE_ROWS = 6;

    private static final int BOX_BG = 0xE0101010;
    private static final int BOX_EDGE = 0xFF8A8A8A;
    private static final int ROW_HOVER = 0x60FFFFFF;
    private static final int ROW_SELECTED = 0x40FFFFFF;

    private final List<String> targets = new ArrayList<>();
    private int selected;
    private boolean expanded;
    private int scroll;

    private EditBox message;

    public TelepathyScreen() {
        super(Component.translatable("hahueuh.screen.telepathy"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new TelepathyScreen());
    }

    private void refreshTargets() {
        targets.clear();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getConnection() == null || minecraft.player == null) return;
        String self = minecraft.player.getGameProfile().getName();
        for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
            String name = info.getProfile().getName();
            if (name != null && !name.equals(self)) targets.add(name);
        }
        targets.sort(String::compareToIgnoreCase);
        if (selected >= targets.size()) selected = 0;
    }

    private int fieldX() {
        return this.width / 2 - FIELD_W / 2;
    }

    private int fieldY() {
        return this.height / 2 - FIELD_H / 2 - FIELD_H - ROW_GAP;
    }

    private int visibleRows() {
        return Math.min(VISIBLE_ROWS, targets.size());
    }

    private int maxScroll() {
        return Math.max(0, targets.size() - VISIBLE_ROWS);
    }

    private int listHeight() {
        return visibleRows() * ROW_H;
    }

    @Override
    protected void init() {
        refreshTargets();
        int centreX = this.width / 2;
        int centreY = this.height / 2;

        this.message = new EditBox(this.font, centreX - FIELD_W / 2, centreY - FIELD_H / 2, FIELD_W, FIELD_H,
                Component.translatable("hahueuh.screen.telepathy"));
        this.message.setMaxLength(256);
        addRenderableWidget(this.message);
        setInitialFocus(this.message);

        addRenderableWidget(Button.builder(Component.translatable("hahueuh.gui.telepathy_send"), b -> send())
                .bounds(centreX - FIELD_W / 4, centreY + FIELD_H / 2 + ROW_GAP, FIELD_W / 2, FIELD_H)
                .build());
    }

    private void send() {
        if (targets.isEmpty()) return;
        String body = this.message.getValue().trim();
        if (body.isEmpty()) return;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new net.noiilive.hahueuh.network.TelepathySendPayload(targets.get(selected), body));
        this.onClose();
    }

    private Component fieldLabel() {
        return targets.isEmpty()
                ? Component.translatable("hahueuh.gui.telepathy_no_players")
                : Component.translatable("hahueuh.gui.telepathy_target", targets.get(selected));
    }

    private boolean overField(double mouseX, double mouseY) {
        int x = fieldX();
        int y = fieldY();
        return mouseX >= x && mouseX < x + FIELD_W && mouseY >= y && mouseY < y + FIELD_H;
    }

    private int rowAt(double mouseX, double mouseY) {
        if (!expanded) return -1;
        int x = fieldX();
        int listTop = fieldY() + FIELD_H;
        if (mouseX < x || mouseX >= x + FIELD_W) return -1;
        if (mouseY < listTop || mouseY >= listTop + listHeight()) return -1;
        int index = scroll + (int) ((mouseY - listTop) / ROW_H);
        return index < targets.size() ? index : -1;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int centreX = this.width / 2;
        graphics.drawCenteredString(this.font, this.title, centreX, fieldY() - 14, 0xFFFFFFFF);

        for (net.minecraft.client.gui.components.Renderable widget : this.renderables) {
            widget.render(graphics, mouseX, mouseY, partialTick);
        }

        int x = fieldX();
        int y = fieldY();
        graphics.fill(x, y, x + FIELD_W, y + FIELD_H, BOX_BG);
        graphics.fill(x, y, x + FIELD_W, y + 1, BOX_EDGE);
        graphics.fill(x, y + FIELD_H - 1, x + FIELD_W, y + FIELD_H, BOX_EDGE);
        graphics.fill(x, y, x + 1, y + FIELD_H, BOX_EDGE);
        graphics.fill(x + FIELD_W - 1, y, x + FIELD_W, y + FIELD_H, BOX_EDGE);
        graphics.drawString(this.font, fieldLabel(), x + 6, y + (FIELD_H - 8) / 2, 0xFFFFFFFF, false);
        graphics.drawString(this.font, expanded ? "▲" : "▼",
                x + FIELD_W - 14, y + (FIELD_H - 8) / 2, 0xFFAAAAAA, false);

        if (!expanded || targets.isEmpty()) return;

        int listTop = y + FIELD_H;
        int listBottom = listTop + listHeight();
        graphics.fill(x, listTop, x + FIELD_W, listBottom, BOX_BG);
        graphics.fill(x, listBottom - 1, x + FIELD_W, listBottom, BOX_EDGE);
        graphics.fill(x, listTop, x + 1, listBottom, BOX_EDGE);
        graphics.fill(x + FIELD_W - 1, listTop, x + FIELD_W, listBottom, BOX_EDGE);

        for (int row = 0; row < visibleRows(); row++) {
            int index = scroll + row;
            if (index >= targets.size()) break;
            int rowY = listTop + row * ROW_H;
            boolean hovered = mouseX >= x && mouseX < x + FIELD_W && mouseY >= rowY && mouseY < rowY + ROW_H;
            if (hovered) graphics.fill(x + 1, rowY, x + FIELD_W - 1, rowY + ROW_H, ROW_HOVER);
            else if (index == selected) graphics.fill(x + 1, rowY, x + FIELD_W - 1, rowY + ROW_H, ROW_SELECTED);
            graphics.drawString(this.font, targets.get(index), x + 6, rowY + 2, 0xFFFFFFFF, false);
        }

        if (maxScroll() > 0) {
            int trackH = listHeight();
            int thumbH = Math.max(8, trackH * VISIBLE_ROWS / targets.size());
            int thumbY = listTop + (trackH - thumbH) * scroll / maxScroll();
            graphics.fill(x + FIELD_W - 4, thumbY, x + FIELD_W - 2, thumbY + thumbH, BOX_EDGE);
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    protected void renderBlurredBackground(float partialTick) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int row = rowAt(mouseX, mouseY);
            if (row >= 0) {
                selected = row;
                expanded = false;
                return true;
            }
            if (overField(mouseX, mouseY)) {
                if (!targets.isEmpty()) {
                    expanded = !expanded;
                    if (expanded) scroll = Mth.clamp(selected - VISIBLE_ROWS / 2, 0, maxScroll());
                }
                return true;
            }
            if (expanded) {
                expanded = false;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (expanded && maxScroll() > 0) {
            scroll = Mth.clamp(scroll - (int) Math.signum(deltaY), 0, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (expanded && keyCode == 256) {
            expanded = false;
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            send();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
