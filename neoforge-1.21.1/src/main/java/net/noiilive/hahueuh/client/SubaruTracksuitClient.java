package net.noiilive.hahueuh.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.noiilive.hahueuh.HahUeuh;
import net.noiilive.hahueuh.ModItems;
import net.noiilive.hahueuh.client.model.SubaruTracksuitModel;

@EventBusSubscriber(modid = HahUeuh.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SubaruTracksuitClient {

    private static SubaruTracksuitModel model;
    private static boolean bakeFailed;

    private SubaruTracksuitClient() {}

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SubaruTracksuitModel.LAYER, SubaruTracksuitModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(EXTENSIONS,
                ModItems.SUBARU_JACKET.get(),
                ModItems.SUBARU_PANTS.get(),
                ModItems.SUBARU_SHOES.get());
    }

    private static SubaruTracksuitModel model() {
        if (bakeFailed) return null;
        if (model != null) return model;
        try {
            model = new SubaruTracksuitModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(SubaruTracksuitModel.LAYER));
            return model;
        } catch (Exception e) {
            bakeFailed = true;
            return null;
        }
    }

    private static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        @SuppressWarnings("unchecked")
        public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                      EquipmentSlot slot, HumanoidModel<?> original) {
            SubaruTracksuitModel suit = model();
            if (suit == null) return original;
            ((HumanoidModel<LivingEntity>) original).copyPropertiesTo(suit);
            suit.applySlot(slot);
            return suit;
        }
    };
}
