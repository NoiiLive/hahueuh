package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class SlicedBlit {

    private SlicedBlit() {}

    public static void horizontal(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height,
                                  float u, float v, int sliceWidth, int sliceHeight, int cap,
                                  int textureWidth, int textureHeight) {
        if (width <= cap * 2) {
            graphics.blit(texture, x, y, width, height, u, v, sliceWidth, sliceHeight, textureWidth, textureHeight);
            return;
        }
        graphics.blit(texture, x, y, cap, height,
                u, v, cap, sliceHeight, textureWidth, textureHeight);
        graphics.blit(texture, x + width - cap, y, cap, height,
                u + sliceWidth - cap, v, cap, sliceHeight, textureWidth, textureHeight);
        graphics.blit(texture, x + cap, y, width - cap * 2, height,
                u + cap, v, sliceWidth - cap * 2, sliceHeight, textureWidth, textureHeight);
    }

    public static void vertical(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height,
                                float u, float v, int sliceWidth, int sliceHeight, int cap,
                                int textureWidth, int textureHeight) {
        if (height <= cap * 2) {
            graphics.blit(texture, x, y, width, height, u, v, sliceWidth, sliceHeight, textureWidth, textureHeight);
            return;
        }
        graphics.blit(texture, x, y, width, cap,
                u, v, sliceWidth, cap, textureWidth, textureHeight);
        graphics.blit(texture, x, y + height - cap, width, cap,
                u, v + sliceHeight - cap, sliceWidth, cap, textureWidth, textureHeight);
        graphics.blit(texture, x, y + cap, width, height - cap * 2,
                u, v + cap, sliceWidth, sliceHeight - cap * 2, textureWidth, textureHeight);
    }
}
