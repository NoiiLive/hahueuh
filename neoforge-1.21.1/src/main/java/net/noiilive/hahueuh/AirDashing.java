package net.noiilive.hahueuh;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class AirDashing {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "air_dashing");

    private AirDashing() {}

    public static boolean heldBy(net.minecraft.world.entity.LivingEntity entity) {
        return DivineProtections.has(entity, PROTECTION_ID);
    }

    public static void handleDash(ServerPlayer player) {
        if (!DivineProtections.owns(player, PROTECTION_ID)) return;
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.AIR_DASH_ABILITY)) return;

        Vec3 push = player.getLookAngle().normalize()
                .scale(ConfigDivineProtection.AIR_DASH_STRENGTH.get());
        player.setDeltaMovement(push);
        player.hurtMarked = true;
        player.resetFallDistance();

        int slowFall = ConfigDivineProtection.AIR_DASH_SLOW_FALL_TICKS.getAsInt();
        if (slowFall > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, slowFall, 0, false, true, true));
        }
        burst(player);
        ProtectionCooldowns.start(player, HahUeuhAbilities.AIR_DASH_ABILITY,
                ConfigDivineProtection.AIR_DASH_COOLDOWN_SECONDS.getAsInt());
    }

    public static boolean absorbFall(LivingEntity entity, float distance, float damageMultiplier) {
        if (!heldBy(entity)) return false;
        int damage = (int) Math.ceil((distance - 3.0f) * damageMultiplier);
        if (damage > 0) landingDash(entity);
        entity.resetFallDistance();
        return true;
    }

    private static void landingDash(LivingEntity player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0e-6) flat = new Vec3(0.0, 0.0, 1.0);
        Vec3 push = flat.normalize().scale(ConfigDivineProtection.AIR_DASH_LANDING_STRENGTH.get());
        player.setDeltaMovement(push.x, 0.1, push.z);
        player.hurtMarked = true;
        burst(player);
    }

    private static void burst(LivingEntity player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        level.sendParticles(ParticleTypes.CLOUD,
                player.getX(), player.getY() + player.getBbHeight() * 0.3, player.getZ(),
                14, player.getBbWidth() * 0.4, 0.2, player.getBbWidth() * 0.4, 0.03);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.9f, 1.5f);
    }
}
