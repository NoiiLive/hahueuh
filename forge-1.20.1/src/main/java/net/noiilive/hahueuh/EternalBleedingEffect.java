package net.noiilive.hahueuh;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class EternalBleedingEffect extends MobEffect {

    public EternalBleedingEffect(MobEffectCategory category, int colour) {
        super(category, colour);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return List.of();
    }

}
