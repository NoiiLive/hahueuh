package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.noiilive.hahueuh.magic.Spell;
import net.noiilive.hahueuh.magic.SpellRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MobMagicAI {

    private static final double CAST_RANGE = 24.0;

    private final MobSpellCasting casting = new MobSpellCasting();
    private final Map<UUID, Integer> retaliationUntilTick = new ConcurrentHashMap<>();

    public MobSpellCasting casting() {
        return casting;
    }

    @SubscribeEvent
    public void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) return;
        boolean spirit = mob instanceof BeatriceEntity;
        if (!spirit && !ConfigMagic.MOB_MAGIC_ENABLED.get()) return;

        if (mob.getData(ModAttachments.MOB_MAGIC_ROLLED.get()) == 0) {
            if (!MobMagic.isEligibleType(mob)) return;
            MobMagic.ensureRolled(mob);
        }
        if (!MobMagic.isMagicUser(mob)) return;

        if (mob.tickCount % 20 == 0) MobMagic.chargeTick(mob);

        LivingEntity current = mob.getTarget();
        if (current != null && MobMagic.isProtectedTarget(mob, current)) {
            mob.setTarget(null);
            current = null;
        }
        if (mob instanceof net.minecraft.world.entity.TamableAnimal tamed && tamed.isOrderedToSit()) {
            if (current != null) mob.setTarget(null);
            casting.cancel(mob);
            return;
        }

        casting.tick(mob);
        expireRetaliation(level, mob);
        if (casting.isCasting(mob)) return;

        int interval = Math.max(1, ConfigMagic.MOB_CAST_ATTEMPT_SECONDS.getAsInt() * 20);
        if (mob.tickCount % interval != 0) return;

        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive()) return;
        if (MobMagic.isProtectedTarget(mob, target)) return;
        if (mob.distanceToSqr(target) > CAST_RANGE * CAST_RANGE) return;
        if (!mob.hasLineOfSight(target)) return;

        tryCast(mob, target);
    }

    private void tryCast(Mob mob, LivingEntity target) {
        long gameTime = mob.level().getGameTime();
        List<MobSpells.Entry> options = MobSpells.allowedFor(mob);
        if (options.isEmpty()) return;

        List<Spell> affordable = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0.0;
        for (MobSpells.Entry entry : options) {
            Spell spell = SpellRegistry.get(entry.id()).orElse(null);
            if (spell == null) continue;
            double weight = entry.chance().getAsDouble();
            if (weight <= 0.0) continue;
            if (casting.isOnCooldown(mob, spell, gameTime)) continue;
            if (!casting.canAfford(mob, spell)) continue;
            affordable.add(spell);
            weights.add(weight);
            total += weight;
        }
        if (affordable.isEmpty()) return;

        double roll = mob.getRandom().nextDouble() * 100.0;
        if (roll >= total) return;

        double cumulative = 0.0;
        for (int i = 0; i < affordable.size(); i++) {
            cumulative += weights.get(i);
            if (roll < cumulative) {
                casting.tryStart(mob, affordable.get(i), target);
                return;
            }
        }
    }

    @SubscribeEvent
    public void onMagicMobHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) return;
        if (!MobMagic.isMagicUser(mob)) return;
        casting.cancel(mob);

        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == mob) return;
        if (MobMagic.isProtectedTarget(mob, attacker)) return;
        int seconds = ConfigMagic.MOB_MAGIC_RETALIATION_SECONDS.getAsInt();
        if (seconds <= 0 || hasNativeTargetGoal(mob)) return;

        ensureRetaliationGoal(mob);
        MobAbilityAI.ensureMeleeRetaliation(mob);
        retaliationUntilTick.put(mob.getUUID(), level.getServer().getTickCount() + seconds * 20);
        LivingEntity current = mob.getTarget();
        if (current == null || !current.isAlive()) mob.setTarget(attacker);
    }

    @SubscribeEvent
    public void onContractorAttack(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player owner)) return;
        if (owner.level().isClientSide) return;
        LivingEntity victim = event.getEntity();
        if (victim == owner) return;
        for (BeatriceEntity spirit : owner.level().getEntitiesOfClass(BeatriceEntity.class,
                owner.getBoundingBox().inflate(32.0),
                s -> s.isAlive() && s.isOwnedBy(owner) && !s.isOrderedToSit())) {
            if (MobMagic.isProtectedTarget(spirit, victim)) continue;
            spirit.setTarget(victim);
        }
    }

    @SubscribeEvent
    public void onMagicMobDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            casting.forget(mob);
            retaliationUntilTick.remove(mob.getUUID());
        }
    }

    @SubscribeEvent
    public void onServerStopping(net.neoforged.neoforge.event.server.ServerStoppingEvent event) {
        casting.clearAll();
        retaliationUntilTick.clear();
    }

    private void expireRetaliation(ServerLevel level, Mob mob) {
        Integer until = retaliationUntilTick.get(mob.getUUID());
        if (until == null || level.getServer().getTickCount() < until) return;
        retaliationUntilTick.remove(mob.getUUID());
        if (mob.getTarget() != null) mob.setTarget(null);
    }

    private static boolean hasNativeTargetGoal(Mob mob) {
        for (WrappedGoal wrapped : mob.targetSelector.getAvailableGoals()) {
            if (wrapped.getGoal() instanceof NearestAttackableTargetGoal<?>) return true;
        }
        return false;
    }

    private static void ensureRetaliationGoal(Mob mob) {
        if (!(mob instanceof net.minecraft.world.entity.PathfinderMob pathfinder)) return;
        for (WrappedGoal wrapped : mob.targetSelector.getAvailableGoals()) {
            if (wrapped.getGoal() instanceof net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal) return;
        }
        mob.targetSelector.addGoal(1,
                new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(pathfinder));
    }
}
