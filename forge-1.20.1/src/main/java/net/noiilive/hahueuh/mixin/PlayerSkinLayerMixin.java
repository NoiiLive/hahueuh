package net.noiilive.hahueuh.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.noiilive.hahueuh.client.SubaruSkinLayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerSkinLayerMixin {

    @Inject(method = "setModelProperties", at = @At("TAIL"))
    private void hahueuh$hideLayersUnderTracksuit(AbstractClientPlayer player, CallbackInfo ci) {
        SubaruSkinLayers.apply((PlayerRenderer) (Object) this, player);
    }
}
