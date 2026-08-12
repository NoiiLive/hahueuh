package net.noiilive.hahueuh;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class EternalBleedingEffect extends MobEffect {

    public EternalBleedingEffect(MobEffectCategory category, int colour) {
        super(category, colour);
    }

    @Override
    public void fillEffectCures(java.util.Set<net.neoforged.neoforge.common.EffectCure> cures,
                                net.minecraft.world.effect.MobEffectInstance instance) {
        cures.clear();
    }
}
