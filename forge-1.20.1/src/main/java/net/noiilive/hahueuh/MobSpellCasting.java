package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.noiilive.hahueuh.magic.Spell;
import net.noiilive.hahueuh.magic.SpellRegistry;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mob-side mirror of {@link net.noiilive.hahueuh.magic.SpellCasting}. Mobs obey the same rules players
 * do — the cast charges over time at the gate's output, efficiency scales the mana cost, and being hit
 * mid-cast cancels it — but never accrue strain, since mobs have no gate health.
 */
public final class MobSpellCasting {

    private static final int TICKS_PER_SECOND = 20;

    private static final class ActiveCast {
        final ResourceLocation spellId;
        final int targetId;
        final int totalTicks;
        final int effectiveCost;
        int elapsed;
        int drainedSoFar;

        ActiveCast(ResourceLocation spellId, int targetId, int totalTicks, int effectiveCost) {
            this.spellId = spellId;
            this.targetId = targetId;
            this.totalTicks = totalTicks;
            this.effectiveCost = effectiveCost;
        }
    }

    private final Map<UUID, ActiveCast> activeCasts = new HashMap<>();
    private final Map<UUID, Map<ResourceLocation, Long>> cooldownEnd = new HashMap<>();

    public boolean isCasting(Mob mob) {
        return activeCasts.containsKey(mob.getUUID());
    }

    /** Cancels an in-progress cast; mana already spent is not refunded, matching the player path. */
    public void cancel(Mob mob) {
        if (activeCasts.remove(mob.getUUID()) == null) return;
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.FIRE_EXTINGUISH,
                SoundSource.HOSTILE, 0.6f, 1.1f);
    }

    public void forget(Mob mob) {
        activeCasts.remove(mob.getUUID());
        cooldownEnd.remove(mob.getUUID());
    }

    public void clearAll() {
        activeCasts.clear();
        cooldownEnd.clear();
    }

    public boolean canAfford(Mob mob, Spell spell) {
        int cost = effectiveManaCost(spell.totalMana(), MobMagic.efficiency(mob));
        return MobMagic.mana(mob) >= cost;
    }

    public boolean isOnCooldown(Mob mob, Spell spell, long gameTime) {
        Map<ResourceLocation, Long> map = cooldownEnd.get(mob.getUUID());
        if (map == null) return false;
        Long end = map.get(spell.cooldownId());
        return end != null && gameTime < end;
    }

    public boolean tryStart(Mob mob, Spell spell, LivingEntity target) {
        if (isCasting(mob)) return false;
        long gameTime = mob.level().getGameTime();
        if (isOnCooldown(mob, spell, gameTime)) return false;

        int output = MobMagic.output(mob);
        int manaPerTick = spell.manaPerTick();
        // Same hard failure rule players face: a spell demanding far more per tick than the gate can
        // push simply cannot be attempted.
        if ((double) manaPerTick / output >= ConfigMagic.CAST_FAIL_RATIO.get()) return false;

        int effectiveCost = effectiveManaCost(spell.totalMana(), MobMagic.efficiency(mob));
        if (MobMagic.mana(mob) < effectiveCost) return false;

        int duration = Math.max(1, (int) Math.ceil((double) spell.totalMana() / output));
        activeCasts.put(mob.getUUID(),
                new ActiveCast(spell.id(), target.getId(), duration, effectiveCost));

        if (mob.level() instanceof ServerLevel level) {
            level.playSound(null, mob.blockPosition(), net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                    SoundSource.HOSTILE, 0.7f, 0.6f);
        }
        // Spirits chant like a player would. Ordinary magic-using mobs stay silent -- every zombie
        // announcing itself would drown the chat.
        if (mob instanceof ContractedSpirit) SpellChant.broadcast(mob, spell.id());
        return true;
    }

    public void tick(Mob mob) {
        ActiveCast cast = activeCasts.get(mob.getUUID());
        if (cast == null) return;
        if (!(mob.level() instanceof ServerLevel level)) return;

        if (!mob.isAlive()) {
            activeCasts.remove(mob.getUUID());
            return;
        }

        cast.elapsed++;
        int targetDrain = (int) Math.round((double) cast.effectiveCost * cast.elapsed / cast.totalTicks);
        int drainNow = targetDrain - cast.drainedSoFar;
        if (drainNow > 0) {
            MobMagic.setMana(mob, MobMagic.mana(mob) - drainNow);
            cast.drainedSoFar = targetDrain;
        }

        if (cast.elapsed < cast.totalTicks) return;

        activeCasts.remove(mob.getUUID());
        Spell spell = SpellRegistry.get(cast.spellId).orElse(null);
        if (spell == null) return;

        LivingEntity target = null;
        if (level.getEntity(cast.targetId) instanceof LivingEntity found && found.isAlive()) {
            target = found;
        }
        MobSpells.cast(mob, cast.spellId, target);

        int seconds = spell.cooldownSeconds();
        if (seconds > 0) {
            cooldownEnd.computeIfAbsent(mob.getUUID(), k -> new HashMap<>())
                    .put(spell.cooldownId(), level.getGameTime() + (long) seconds * TICKS_PER_SECOND);
        }
    }

    private static int effectiveManaCost(int rawTotal, int efficiency) {
        double baseline = ConfigMagic.CAST_EFFICIENCY_BASELINE.get();
        return Math.max(1, (int) Math.round(rawTotal * baseline / efficiency));
    }
}
