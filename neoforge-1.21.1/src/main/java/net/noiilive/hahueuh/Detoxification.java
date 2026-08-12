package net.noiilive.hahueuh;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class Detoxification {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "detoxification");

    private Detoxification() {}

    public static boolean blocks(LivingEntity entity, MobEffectInstance instance) {
        if (!DivineProtections.has(entity, PROTECTION_ID)) return false;
        return listed(instance.getEffect().value());
    }

    public static boolean listed(MobEffect effect) {
        ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
        if (id == null) return false;
        String key = id.toString();
        for (String entry : ConfigDivineProtection.DETOXIFICATION_EFFECTS.get()) {
            if (key.equals(entry)) return true;
        }
        return false;
    }

    public static void onGained(ServerPlayer player) {
        List<net.minecraft.core.Holder<MobEffect>> purge = new ArrayList<>();
        for (MobEffectInstance instance : player.getActiveEffects()) {
            if (listed(instance.getEffect().value())) purge.add(instance.getEffect());
        }
        for (net.minecraft.core.Holder<MobEffect> effect : purge) player.removeEffect(effect);
    }
}
