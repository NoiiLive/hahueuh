package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MobAbilities {

    private static final Map<UUID, Long> dashReady = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> usurpReady = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> backupReady = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> jockeyReady = new ConcurrentHashMap<>();

    private static boolean callingBackup = false;

    private MobAbilities() {}

    public static void forgetAll() {
        dashReady.clear();
        usurpReady.clear();
        backupReady.clear();
        jockeyReady.clear();
        callingBackup = false;
    }

    public static void tick(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        List<ResourceLocation> held = MobProtections.held(mob);
        if (held.isEmpty()) return;

        if (held.contains(Clouds.PROTECTION_ID)) tickClouds(mob);
        if (held.contains(Vegetation.PROTECTION_ID)) tickRevitalize(level, mob);
        if (held.contains(AirDashing.PROTECTION_ID)) tickAirDash(level, mob);
        if (held.contains(Usurpation.PROTECTION_ID)) tickUsurp(level, mob, held);
        if (held.contains(RidingAnimals.PROTECTION_ID)) tickJockey(level, mob);
    }

    public static void callBackup(Mob caller, LivingEntity target) {
        if (callingBackup) return;
        if (target == null || target == caller || !target.isAlive()) return;
        if (!(caller.level() instanceof ServerLevel level)) return;
        if (!MobProtections.hasAny(caller)) return;
        if (!MobProtections.has(caller, Telepathy.PROTECTION_ID)) return;

        int limit = ConfigDivineProtection.MOB_TELEPATHY_MAX_ALLIES.getAsInt();
        double range = ConfigDivineProtection.MOB_TELEPATHY_RANGE.get();
        if (limit <= 0 || range <= 0.0) return;
        int cooldown = ConfigDivineProtection.MOB_TELEPATHY_COOLDOWN_SECONDS.getAsInt();
        if (!ready(backupReady, caller, cooldown)) return;
        start(backupReady, caller, cooldown);

        boolean callerHostile = hostile(caller);
        List<Mob> allies = level.getEntitiesOfClass(Mob.class, caller.getBoundingBox().inflate(range),
                other -> other != caller && other != target && other.isAlive()
                        && other.getType() == caller.getType()
                        && (other.getTarget() == null || !other.getTarget().isAlive())
                        && (callerHostile || empowered(other)));
        if (allies.isEmpty()) return;

        callingBackup = true;
        int called = 0;
        try {
            for (Mob ally : allies) {
                if (called >= limit) break;
                if (target == ally || MobAbilityAI.isProtectedFrom(ally, target)) continue;
                MobAbilityAI.ensureMeleeRetaliation(ally);
                ally.setTarget(target);
                called++;
            }
        } finally {
            callingBackup = false;
        }
        if (called == 0) return;

        level.sendParticles(ParticleTypes.ENCHANT,
                caller.getX(), caller.getEyeY(), caller.getZ(),
                12, 0.4, 0.3, 0.4, 0.05);
        level.playSound(null, caller.getX(), caller.getY(), caller.getZ(),
                SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 0.8f, 0.8f);
    }

    private static boolean hostile(Mob mob) {
        return mob instanceof net.minecraft.world.entity.monster.Enemy;
    }

    private static boolean empowered(Mob mob) {
        return MobProtections.hasAny(mob)
                || MobWitchFactor.authorityOf(mob) != net.noiilive.hahueuh.network.WitchFactorAuthority.NONE
                || mob.getData(ModAttachments.MOB_FINGER_HANDS.get()) > 0
                || MobMagic.isMagicUser(mob);
    }

    private static void tickJockey(ServerLevel level, Mob mob) {
        boolean weakened = mob.getHealth() < mob.getMaxHealth() * 0.5f;
        if (mob.isPassenger()) {
            if (weakened && isMount(mob.getVehicle())) mob.stopRiding();
            return;
        }
        if (weakened) return;

        int cooldown = ConfigDivineProtection.MOB_JOCKEY_COOLDOWN_SECONDS.getAsInt();
        if (!ready(jockeyReady, mob, cooldown)) return;
        start(jockeyReady, mob, cooldown);

        double range = ConfigDivineProtection.MOB_JOCKEY_RANGE.get();
        if (range <= 0.0) return;
        List<Mob> mounts = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(range),
                candidate -> isMount(candidate) && candidate.isAlive()
                        && !candidate.isPassenger() && candidate.getPassengers().isEmpty()
                        && !RidingAnimals.blacklisted(candidate));
        if (mounts.isEmpty()) return;

        Mob mount = mounts.get(0);
        for (Mob candidate : mounts) {
            if (mob.distanceToSqr(candidate) < mob.distanceToSqr(mount)) mount = candidate;
        }
        if (!mob.startRiding(mount, true)) return;
        if (mount instanceof net.minecraft.world.entity.animal.Chicken chicken) {
            chicken.setChickenJockey(true);
        }
        level.playSound(null, mount.getX(), mount.getY(), mount.getZ(),
                SoundEvents.HORSE_SADDLE, SoundSource.HOSTILE, 0.6f, 1.3f);
    }

    private static boolean isMount(net.minecraft.world.entity.Entity entity) {
        return entity instanceof net.minecraft.world.entity.monster.Spider
                || entity instanceof net.minecraft.world.entity.animal.Chicken;
    }

    private static void tickClouds(Mob mob) {
        if (mob.getY() < Clouds.cloudLevel()) return;
        Vec3 motion = mob.getDeltaMovement();
        if (motion.y > 0.0) return;
        mob.setDeltaMovement(motion.x, 0.0, motion.z);
        mob.setOnGround(true);
        mob.resetFallDistance();
    }

    private static void tickRevitalize(ServerLevel level, Mob mob) {
        if (mob.getRandom().nextDouble() * 100.0 >= ConfigDivineProtection.MOB_REVITALIZE_CHANCE.get()) return;
        BlockPos at = mob.blockPosition();
        BlockPos[] candidates = {at.below(), at, at.north(), at.south(), at.east(), at.west()};
        for (BlockPos pos : candidates) {
            if (!bonemeal(level, pos)) continue;
            level.levelEvent(1505, pos, 15);
            return;
        }
    }

    private static boolean bonemeal(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BonemealableBlock bonemealable)) return false;
        if (!bonemealable.isValidBonemealTarget(level, pos, state)) return false;
        if (bonemealable.isBonemealSuccess(level, level.random, pos, state)) {
            bonemealable.performBonemeal(level, level.random, pos, state);
        }
        return true;
    }

    private static void tickAirDash(ServerLevel level, Mob mob) {
        if (!ready(dashReady, mob, ConfigDivineProtection.AIR_DASH_COOLDOWN_SECONDS.getAsInt())) return;

        Vec3 direction;
        LivingEntity target = mob.getTarget();
        if (target != null && target.isAlive()) {
            direction = target.position().subtract(mob.position());
        } else {
            LivingEntity threat = mob.getLastHurtByMob();
            if (threat == null || !threat.isAlive()) return;
            if (mob.tickCount - mob.getLastHurtByMobTimestamp() > 40) return;
            direction = mob.position().subtract(threat.position());
        }

        Vec3 flat = new Vec3(direction.x, 0.0, direction.z);
        if (flat.lengthSqr() < 9.0) return;

        Vec3 push = flat.normalize().scale(ConfigDivineProtection.AIR_DASH_STRENGTH.get());
        mob.setDeltaMovement(push.x, 0.4, push.z);
        mob.hasImpulse = true;
        start(dashReady, mob, ConfigDivineProtection.AIR_DASH_COOLDOWN_SECONDS.getAsInt());

        level.sendParticles(ParticleTypes.CLOUD,
                mob.getX(), mob.getY() + mob.getBbHeight() * 0.3, mob.getZ(),
                14, mob.getBbWidth() * 0.4, 0.2, mob.getBbWidth() * 0.4, 0.03);
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 0.9f, 1.5f);
    }

    private static void tickUsurp(ServerLevel level, Mob mob, List<ResourceLocation> held) {
        if (!ready(usurpReady, mob, ConfigDivineProtection.USURP_COOLDOWN_SECONDS.getAsInt())) return;
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) return;
        double range = ConfigDivineProtection.USURP_RANGE.get();
        if (mob.distanceToSqr(target) > range * range) return;

        List<ResourceLocation> stealable = new ArrayList<>();
        for (ResourceLocation id : DivineProtections.heldBy(target)) {
            if (id.equals(Usurpation.PROTECTION_ID) || held.contains(id)) continue;
            DivineProtections.DivineProtection protection = DivineProtections.get(id);
            if (protection == null || protection.unique()) continue;
            stealable.add(id);
        }
        if (stealable.isEmpty()) return;

        ResourceLocation taken = stealable.get(mob.getRandom().nextInt(stealable.size()));
        if (!DivineProtections.revokeFrom(target, taken)) return;
        MobProtections.add(mob, taken);
        start(usurpReady, mob, ConfigDivineProtection.USURP_COOLDOWN_SECONDS.getAsInt());

        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 0.7f, 1.4f);
        if (target instanceof ServerPlayer victim) {
            DivineProtections.DivineProtection protection = DivineProtections.get(taken);
            victim.displayClientMessage(Component.translatable("hahueuh.message.usurp_stolen_from",
                    protection.displayName(), mob.getName()).withStyle(ChatFormatting.RED), false);
        }
    }

    private static boolean ready(Map<UUID, Long> timers, Mob mob, int cooldownSeconds) {
        if (cooldownSeconds <= 0) return true;
        Long until = timers.get(mob.getUUID());
        return until == null || mob.level().getGameTime() >= until;
    }

    private static void start(Map<UUID, Long> timers, Mob mob, int cooldownSeconds) {
        if (cooldownSeconds <= 0) return;
        timers.put(mob.getUUID(), mob.level().getGameTime() + cooldownSeconds * 20L);
    }
}
