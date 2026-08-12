package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.PlayerStatBlock;
import net.noiilive.hahueuh.network.StatEntry;

public final class EntityStats {

    private EntityStats() {}

    public static void ensureRolled(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) PlayerStats.ensureRolled(player);
        else if (entity instanceof Mob mob) MobStats.ensureRolled(mob);
    }

    public static StatEntry get(LivingEntity entity, PlayerStat stat) {
        if (entity instanceof ServerPlayer player) return PlayerStats.get(player, stat);
        if (entity instanceof Mob mob) return MobStats.get(mob, stat);
        return StatEntry.UNROLLED;
    }

    public static void setLevel(LivingEntity entity, PlayerStat stat, int level) {
        if (entity instanceof ServerPlayer player) {
            PlayerStats.setLevel(player, stat, level);
            return;
        }
        if (!(entity instanceof Mob mob)) return;
        StatEntry entry = MobStats.get(mob, stat);
        int cap = StatBonuses.levelCap(entry);
        int clamped = Math.max(1, cap > 0 ? Math.min(level, cap) : level);
        write(mob, stat, new StatEntry(entry.proficiency(), entry.capacity(), clamped, 0));
    }

    public static int setProficiency(LivingEntity entity, PlayerStat stat, int proficiency) {
        if (entity instanceof ServerPlayer player) return PlayerStats.setProficiency(player, stat, proficiency);
        if (!(entity instanceof Mob mob)) return 0;
        int clamped = Math.max(1, Math.min(proficiency, ConfigPlayer.STAT_PROFICIENCY_MAX.getAsInt()));
        StatEntry entry = MobStats.get(mob, stat);
        write(mob, stat, new StatEntry(clamped, entry.capacity(), entry.level(), entry.progress()));
        return clamped;
    }

    public static int setCapacity(LivingEntity entity, PlayerStat stat, int capacity) {
        if (entity instanceof ServerPlayer player) return PlayerStats.setCapacity(player, stat, capacity);
        if (!(entity instanceof Mob mob)) return 0;
        int clamped = Math.max(1, Math.min(capacity, ConfigPlayer.STAT_CAPACITY_MAX.getAsInt()));
        StatEntry entry = MobStats.get(mob, stat);
        int cap = clamped * Math.max(1, ConfigPlayer.STAT_CAP_PER_CAPACITY.getAsInt());
        write(mob, stat, new StatEntry(entry.proficiency(), clamped, Math.min(entry.level(), cap), entry.progress()));
        return clamped;
    }

    public static void setProgress(LivingEntity entity, PlayerStat stat, int progress) {
        if (entity instanceof ServerPlayer player) PlayerStats.setProgress(player, stat, progress);
    }

    public static void rerollStat(LivingEntity entity, PlayerStat stat) {
        if (entity instanceof ServerPlayer player) {
            PlayerStats.rerollStat(player, stat);
            return;
        }
        if (!(entity instanceof Mob mob)) return;
        PlayerStatBlock rolled = MobStats.roll(mob.getRandom());
        write(mob, stat, rolled.get(stat));
    }

    public static void reroll(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            PlayerStats.reroll(player);
            return;
        }
        if (!(entity instanceof Mob mob)) return;
        MobStats.store(mob, MobStats.roll(mob.getRandom()));
        StatEffects.applyAttributes(mob);
    }

    private static void write(Mob mob, PlayerStat stat, StatEntry entry) {
        MobStats.store(mob, MobStats.of(mob).with(stat, entry));
        StatEffects.applyAttributes(mob);
    }
}
