package net.noiilive.hahueuh;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.noiilive.hahueuh.magic.Spells;

import java.util.ArrayList;
import java.util.List;

public final class MobSpells {

    private static final int CLOUD_EXPAND_TICKS = 24;
    private static final int MINYA_STAKE_COUNT = 3;
    private static final int MINYA_WINDUP_TICKS = 13;
    private static final double UL_SHAMAK_CAST_RANGE = 20.0;
    private static final double AL_KARUM_CAST_RANGE = 24.0;

    public record Entry(ResourceLocation id, MagicSchool school, java.util.function.DoubleSupplier chance) {}

    private static final List<Entry> ALLOWED = List.of(
            new Entry(Spells.SHAMAK, MagicSchool.YIN, () -> ConfigMagicYin.MOB_SHAMAK_CHANCE.get()),
            new Entry(Spells.EL_SHAMAK, MagicSchool.YIN, () -> ConfigMagicYin.MOB_EL_SHAMAK_CHANCE.get()),
            new Entry(Spells.UL_SHAMAK, MagicSchool.YIN, () -> ConfigMagicYin.MOB_UL_SHAMAK_CHANCE.get()),
            new Entry(Spells.MINYA, MagicSchool.YIN, () -> ConfigMagicYin.MOB_MINYA_CHANCE.get()),
            new Entry(Spells.EL_MINYA, MagicSchool.YIN, () -> ConfigMagicYin.MOB_EL_MINYA_CHANCE.get()),
            new Entry(Spells.UL_MINYA, MagicSchool.YIN, () -> ConfigMagicYin.MOB_UL_MINYA_CHANCE.get()),
            new Entry(Spells.AL_KARUM, MagicSchool.YIN, () -> ConfigMagicYin.MOB_AL_KARUM_CHANCE.get()),
            new Entry(Spells.VITA, MagicSchool.YIN, () -> ConfigMagicYin.MOB_VITA_CHANCE.get()),
            new Entry(Spells.EL_VITA, MagicSchool.YIN, () -> ConfigMagicYin.MOB_EL_VITA_CHANCE.get()));

    private MobSpells() {}

    public static List<Entry> allowedFor(Mob mob) {
        List<Entry> list = new ArrayList<>();
        for (int i = 0; i < ALLOWED.size(); i++) {
            Entry entry = ALLOWED.get(i);
            if (!MobMagic.hasSchool(mob, entry.school())) continue;
            if (SpiritAbilityLocks.isLockedFor(mob, i)) continue;
            list.add(entry);
        }
        return list;
    }

    public static List<Entry> catalogue() {
        return ALLOWED;
    }

    public static List<Entry> catalogueFor(NamedSpirit spirit) {
        List<Entry> list = new ArrayList<>();
        for (Entry entry : ALLOWED) {
            if (spirit.commands(entry.school())) list.add(entry);
        }
        return list;
    }

    public static int catalogueIndex(ResourceLocation id) {
        for (int i = 0; i < ALLOWED.size(); i++) {
            if (ALLOWED.get(i).id().equals(id)) return i;
        }
        return -1;
    }

    public static boolean isAllowed(ResourceLocation id) {
        for (Entry entry : ALLOWED) {
            if (entry.id().equals(id)) return true;
        }
        return false;
    }

    public static void cast(Mob caster, ResourceLocation id, LivingEntity target) {
        if (!isAllowed(id)) return;
        if (!(caster.level() instanceof ServerLevel level)) return;

        if (id.equals(Spells.SHAMAK)) {
            cloud(level, caster, ConfigMagicYin.SHAMAK_RADIUS.getAsInt(),
                    ConfigMagicYin.SHAMAK_EFFECT_SECONDS.getAsInt() * 20,
                    ModEffects.SENSORY_DEPRIVATION, ModSounds.SHAMAK_USE.get(), 1.2f, 0.6f);
        } else if (id.equals(Spells.EL_SHAMAK)) {
            cloud(level, caster, ConfigMagicYin.EL_SHAMAK_RADIUS.getAsInt(),
                    ConfigMagicYin.EL_SHAMAK_EFFECT_SECONDS.getAsInt() * 20,
                    ModEffects.BODILY_DISCONNECT, ModSounds.EL_SHAMAK_USE.get(), 1.4f, 0.5f);
        } else if (id.equals(Spells.UL_SHAMAK)) {
            blackHole(level, caster, target, UL_SHAMAK_CAST_RANGE, false);
        } else if (id.equals(Spells.AL_KARUM)) {
            blackHole(level, caster, target, AL_KARUM_CAST_RANGE, true);
        } else if (id.equals(Spells.MINYA)) {
            minya(level, caster, target);
        } else if (id.equals(Spells.EL_MINYA)) {
            elMinya(level, caster, target);
        } else if (id.equals(Spells.UL_MINYA)) {
            ulMinya(level, caster, target);
        } else if (id.equals(Spells.VITA)) {
            if (target != null) {
                HahUeuh.VITA.applyTo(target, ConfigMagicYin.VITA_TARGET_DURATION_SECONDS.get() * 20);
            }
        } else if (id.equals(Spells.EL_VITA)) {
            if (target != null) {
                HahUeuh.EL_VITA.applyTo(target, ConfigMagicYin.EL_VITA_TARGET_DURATION_SECONDS.get() * 20);
            }
        }
    }

    private static void cloud(ServerLevel level, Mob caster, double radius, int effectTicks,
                              net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                              net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        Vec3 center = caster.position();
        HahUeuh.SPELL_CASTING.spawnExpandingCloud(level, center, ParticleTypes.SQUID_INK,
                radius, CLOUD_EXPAND_TICKS);

        AABB box = caster.getBoundingBox().inflate(radius);
        double r2 = radius * radius;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != caster && e.isAlive() && e.distanceToSqr(center) <= r2)) {
            if (victim instanceof net.minecraft.world.entity.player.Player p && p.isCreative()) continue;
            victim.addEffect(new MobEffectInstance(effect, effectTicks, 0, false, true, true));
            if (victim instanceof Mob other) MobTargetUtil.clearTarget(other);
        }
        level.playSound(null, caster.blockPosition(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    private static void blackHole(ServerLevel level, Mob caster, LivingEntity target,
                                  double castRange, boolean empowered) {
        Vec3 eye = caster.getEyePosition();
        Vec3 aim = target != null
                ? target.position().add(0.0, target.getBbHeight() * 0.5, 0.0).subtract(eye).normalize()
                : caster.getViewVector(1.0f);
        Vec3 end = eye.add(aim.scale(castRange));
        BlockHitResult hit = level.clip(new ClipContext(eye, end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, caster));
        Vec3 spawn = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();

        BlackHoleEntity hole = new BlackHoleEntity(ModEntities.BLACK_HOLE.get(), level);
        hole.setPos(spawn.x, spawn.y, spawn.z);
        hole.setCaster(caster.getUUID());
        hole.setEmpowered(empowered);
        level.addFreshEntity(hole);

        level.playSound(null, hole.blockPosition(), ModSounds.BLACKHOLE_SUMMON.get(),
                SoundSource.HOSTILE, empowered ? 1.9f : 1.6f, empowered ? 0.3f : 0.4f);
    }

    private static void minya(ServerLevel level, Mob caster, LivingEntity target) {
        float damage = (float) ConfigMagicYin.MINYA_DAMAGE.get().doubleValue();
        for (int i = 0; i < MINYA_STAKE_COUNT; i++) {
            MinyaSpikeEntity stake = new MinyaSpikeEntity(level, caster);
            stake.setDamage(damage);
            if (target != null) stake.setHomingTarget(target);
            double side = (i - 1) * 0.85;
            double back = 1.4 + 0.3 * Math.abs(i - 1);
            if (i == 0) stake.markLaunchSoundEmitter();
            stake.beginCharge(caster, side, 1.35, back, MINYA_WINDUP_TICKS);
            level.addFreshEntity(stake);
        }
        level.playSound(null, caster.blockPosition(), ModSounds.MINYA_SUMMON.get(),
                SoundSource.HOSTILE, 1.2f, 1.0f);
    }

    private static void elMinya(ServerLevel level, Mob caster, LivingEntity target) {
        int count = ConfigMagicYin.EL_MINYA_STAKE_COUNT.getAsInt();
        float damage = (float) ConfigMagicYin.EL_MINYA_DAMAGE.get().doubleValue();
        for (int i = 0; i < count; i++) {
            MinyaSpikeEntity stake = new MinyaSpikeEntity(level, caster);
            stake.setElMinya(true);
            stake.setDamage(damage);
            if (target != null) stake.setHomingTarget(target);

            double angle = (Math.PI * 2.0 / Math.max(1, count)) * i;
            double radius = 1.3 + caster.getRandom().nextDouble() * 2.1;
            double side = Math.cos(angle) * radius;
            double back = Math.sin(angle) * radius;
            double up = 0.1 + caster.getRandom().nextDouble() * 2.3;
            if (i == 0) stake.markLaunchSoundEmitter();
            stake.beginCharge(caster, side, up, back, MINYA_WINDUP_TICKS);
            level.addFreshEntity(stake);
        }
        level.playSound(null, caster.blockPosition(), ModSounds.MINYA_SUMMON.get(),
                SoundSource.HOSTILE, 1.3f, 0.8f);
    }

    private static void ulMinya(ServerLevel level, Mob caster, LivingEntity target) {
        if (target == null) {
            minya(level, caster, null);
            return;
        }
        float damage = (float) ConfigMagicYin.UL_MINYA_DAMAGE.get().doubleValue();
        for (int i = 0; i < MINYA_STAKE_COUNT * 2; i++) {
            MinyaSpikeEntity stake = new MinyaSpikeEntity(level, caster);
            stake.setDamage(damage);
            stake.setHomingTarget(target);
            double side = (i % 3 - 1) * 1.1;
            double back = 1.6 + 0.35 * (i / 3);
            if (i == 0) stake.markLaunchSoundEmitter();
            stake.beginCharge(caster, side, 1.6, back, MINYA_WINDUP_TICKS);
            level.addFreshEntity(stake);
        }
        level.playSound(null, caster.blockPosition(), ModSounds.MINYA_SUMMON.get(),
                SoundSource.HOSTILE, 1.4f, 0.7f);
    }
}
