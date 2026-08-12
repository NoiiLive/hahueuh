package net.noiilive.hahueuh.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityDeathStateAccessor {
    @Accessor("dead")
    void hahueuh$setDead(boolean dead);

    @Accessor("dead")
    boolean hahueuh$isDead();
}
