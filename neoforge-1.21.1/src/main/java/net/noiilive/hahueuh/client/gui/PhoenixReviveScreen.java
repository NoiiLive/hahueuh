package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import net.noiilive.hahueuh.network.PhoenixRevivePayload;

public final class PhoenixReviveScreen extends Screen {
    private static final int FIELD_W = 60;
    private static final int FIELD_H = 18;
    private static final int GAP = 6;
    private static final int BUTTON_W = 92;
    private static final int BUTTON_H = 20;

    private final BlockPos spawn;

    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;
    private boolean submitted;

    public PhoenixReviveScreen(BlockPos spawn) {
        super(Component.translatable("hahueuh.gui.phoenix.title"));
        this.spawn = spawn;
    }

    public static void open(int spawnX, int spawnY, int spawnZ) {
        net.minecraft.client.Minecraft.getInstance().setScreen(
                new PhoenixReviveScreen(new BlockPos(spawnX, spawnY, spawnZ)));
    }

    private BlockPos here() {
        return minecraft != null && minecraft.player != null
                ? minecraft.player.blockPosition() : BlockPos.ZERO;
    }

    @Override
    protected void init() {
        BlockPos here = here();

        int presetY = height / 2 - 44;
        int presetX = (width - (BUTTON_W * 2 + GAP)) / 2;
        addRenderableWidget(Button.builder(Component.translatable("hahueuh.gui.phoenix.here"),
                        b -> setFields(here()))
                .bounds(presetX, presetY, BUTTON_W, BUTTON_H).build());
        addRenderableWidget(Button.builder(Component.translatable("hahueuh.gui.phoenix.spawn"),
                        b -> setFields(spawn))
                .bounds(presetX + BUTTON_W + GAP, presetY, BUTTON_W, BUTTON_H).build());

        int totalW = FIELD_W * 3 + GAP * 2;
        int fieldX = (width - totalW) / 2;
        int fieldY = presetY + BUTTON_H + 10;
        xBox = coordinateBox(fieldX, fieldY, "hahueuh.gui.teleport.x", here.getX());
        yBox = coordinateBox(fieldX + FIELD_W + GAP, fieldY, "hahueuh.gui.teleport.y", here.getY());
        zBox = coordinateBox(fieldX + (FIELD_W + GAP) * 2, fieldY, "hahueuh.gui.teleport.z", here.getZ());
        addRenderableWidget(xBox);
        addRenderableWidget(yBox);
        addRenderableWidget(zBox);
        setInitialFocus(xBox);

        addRenderableWidget(Button.builder(Component.translatable("hahueuh.gui.phoenix.revive"),
                        b -> submit(readFields()))
                .bounds((width - BUTTON_W) / 2, fieldY + FIELD_H + 10, BUTTON_W, BUTTON_H).build());
    }

    private void setFields(BlockPos pos) {
        xBox.setValue(Integer.toString(pos.getX()));
        yBox.setValue(Integer.toString(pos.getY()));
        zBox.setValue(Integer.toString(pos.getZ()));
    }

    private EditBox coordinateBox(int x, int y, String hintKey, int current) {
        EditBox box = new EditBox(font, x, y, FIELD_W, FIELD_H, Component.translatable(hintKey));
        box.setMaxLength(12);
        box.setHint(Component.translatable(hintKey));
        box.setFilter(value -> value.matches("-?\\d{0,9}"));
        box.setValue(Integer.toString(current));
        return box;
    }

    private BlockPos readFields() {
        Integer x = parse(xBox.getValue());
        Integer y = parse(yBox.getValue());
        Integer z = parse(zBox.getValue());
        if (x == null || y == null || z == null) return here();
        return new BlockPos(x, y, z);
    }

    private static Integer parse(String raw) {
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void submit(BlockPos pos) {
        if (submitted) return;
        submitted = true;
        PacketDistributor.sendToServer(new PhoenixRevivePayload(pos.getX(), pos.getY(), pos.getZ()));
        if (minecraft != null) minecraft.setScreen(null);
    }

    @Override
    public void onClose() {
        submit(here());
        super.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 68, 0xFFFFD070);
        graphics.drawCenteredString(font, Component.translatable("hahueuh.gui.phoenix.hint"),
                width / 2, height / 2 - 56, 0xFFAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
