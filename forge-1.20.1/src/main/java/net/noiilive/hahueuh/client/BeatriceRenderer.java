package net.noiilive.hahueuh.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.noiilive.hahueuh.BeatriceEntity;
import net.noiilive.hahueuh.client.model.BeatriceModel;

public class BeatriceRenderer extends MobRenderer<BeatriceEntity, BeatriceModel> {

    private static final float MODEL_SCALE = 0.9375F;

    public BeatriceRenderer(EntityRendererProvider.Context context) {
        super(context, new BeatriceModel(context.bakeLayer(BeatriceModel.LAYER)), 0.4F * MODEL_SCALE);
    }

    @Override
    public ResourceLocation getTextureLocation(BeatriceEntity entity) {
        return BeatriceModel.TEXTURE;
    }

    @Override
    protected void scale(BeatriceEntity entity, com.mojang.blaze3d.vertex.PoseStack poseStack,
                         float partialTick) {
        poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
    }
}
