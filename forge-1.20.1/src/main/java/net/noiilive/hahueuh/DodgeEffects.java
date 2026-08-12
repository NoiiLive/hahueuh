package net.noiilive.hahueuh;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class DodgeEffects {

    private static final double PUSH_STRENGTH = 0.7;

    private DodgeEffects() {}

    public static void playFor(LivingEntity target, Entity attacker) {
        if (target == null || !(target.level() instanceof ServerLevel level)) return;

        if (attacker != null) {
            target.knockback(PUSH_STRENGTH, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            target.hurtMarked = true;
            if (!(target instanceof ServerPlayer)) target.hasImpulse = true;
        }

        level.sendParticles(ParticleTypes.POOF,
                target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                12, target.getBbWidth() * 0.4, 0.35, target.getBbWidth() * 0.4, 0.02);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.2f);
    }

    public static void play(ServerPlayer target, Entity attacker) {
        playFor(target, attacker);
    }
}
