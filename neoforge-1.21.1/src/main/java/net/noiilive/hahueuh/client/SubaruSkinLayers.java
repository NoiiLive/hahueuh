package net.noiilive.hahueuh.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.noiilive.hahueuh.ModItems;

public final class SubaruSkinLayers {

    private SubaruSkinLayers() {}

    public static void apply(PlayerRenderer renderer, AbstractClientPlayer player) {
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SUBARU_JACKET.get())) {
            model.jacket.visible = false;
            model.leftSleeve.visible = false;
            model.rightSleeve.visible = false;
        }
        if (player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.SUBARU_PANTS.get())
                || player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.SUBARU_SHOES.get())) {
            model.leftPants.visible = false;
            model.rightPants.visible = false;
        }
    }
}
