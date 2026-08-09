package net.noiilive.hahueuh.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.noiilive.hahueuh.PuckEntity;
import net.noiilive.hahueuh.client.model.PuckModel;

public class PuckRenderer extends MobRenderer<PuckEntity, PuckModel> {

    public PuckRenderer(EntityRendererProvider.Context context) {
        super(context, new PuckModel(context.bakeLayer(PuckModel.LAYER)), 0.3f);
    }

    @Override
    public ResourceLocation getTextureLocation(PuckEntity entity) {
        return PuckModel.TEXTURE;
    }

    /**
     * Condenses in over the first few ticks of his life and melts away again once recalled, so the
     * body reads as forming out of mana rather than blinking into place.
     */
    private static float alphaFor(PuckEntity entity, float partialTick) {
        if (entity.isDissolving()) {
            float t = (entity.dissolveTicks() + partialTick) / PuckEntity.FADE_TICKS;
            return Mth.clamp(1.0f - t, 0.0f, 1.0f);
        }
        float t = (entity.tickCount + partialTick) / PuckEntity.FADE_TICKS;
        return Mth.clamp(t, 0.0f, 1.0f);
    }

    @Override
    protected RenderType getRenderType(PuckEntity entity, boolean bodyVisible,
                                       boolean translucent, boolean glowing) {
        // Always the translucent type: the opaque one ignores alpha, so a fade would do nothing.
        return RenderType.entityTranslucent(getTextureLocation(entity));
    }

    @Override
    public void render(PuckEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        this.model.puckAlpha = alphaFor(entity, partialTick);
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
}
