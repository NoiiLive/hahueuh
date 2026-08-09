package net.noiilive.hahueuh.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.noiilive.hahueuh.client.model.SubaruTracksuitModel;

public final class SubaruTracksuitClient {

    private static SubaruTracksuitModel suit;
    private static boolean bakeFailed;

    private SubaruTracksuitClient() {}

    @SuppressWarnings("unchecked")
    public static HumanoidModel<?> model(EquipmentSlot slot, HumanoidModel<?> original) {
        SubaruTracksuitModel model = baked();
        if (model == null) return original;
        ((HumanoidModel<LivingEntity>) original).copyPropertiesTo(model);
        model.applySlot(slot);
        return model;
    }

    private static SubaruTracksuitModel baked() {
        if (bakeFailed) return null;
        if (suit != null) return suit;
        try {
            suit = new SubaruTracksuitModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(SubaruTracksuitModel.LAYER));
            return suit;
        } catch (Exception e) {
            bakeFailed = true;
            return null;
        }
    }
}
