package net.noiilive.hahueuh;

import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.StatEntry;

public final class StatBonuses {
    private StatBonuses() {}

    private static StatEntry maxed(StatEntry entry) {
        return new StatEntry(ConfigPlayer.STAT_PROFICIENCY_MAX.get(),
                ConfigPlayer.STAT_CAPACITY_MAX.get(), entry.level(), entry.progress());
    }

    public static StatEntry entry(PlayerData data, PlayerStat stat) {
        StatEntry entry = data.getStats().get(stat);
        if (!entry.rolled()) return entry;
        if (stat == PlayerStat.MAGIC && OdLagna.heldBy(data)) {
            return new StatEntry(1, 1, entry.level(), entry.progress());
        }
        boolean mastered = stat == PlayerStat.MAGIC
                ? Sorcery.heldBy(data)
                : StatMastery.masters(data, stat);
        return mastered ? maxed(entry) : entry;
    }

    public static StatEntry entryOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        if (entity instanceof net.minecraft.world.entity.Mob mob) {
            StatEntry entry = MobStats.get(mob, stat);
            if (!entry.rolled()) return entry;
            boolean mastered = stat == PlayerStat.MAGIC
                    ? Sorcery.heldBy(mob)
                    : StatMastery.masters(mob, stat);
            return mastered ? maxed(entry) : entry;
        }
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            return entry(PlayerData.get(player), stat);
        }
        return StatEntry.UNROLLED;
    }

    public static double ratioOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        StatEntry entry = entryOf(entity, stat);
        int temporary = entity instanceof net.minecraft.world.entity.player.Player player
                ? TemporaryStats.bonus(PlayerData.get(player), stat)
                : CombatTempStats.liveBonus(entity, stat);
        if (temporary != 0) {
            entry = entry.withLevelAndProgress(Math.max(0, entry.level() + temporary), entry.progress());
        }
        return ratio(entry);
    }

    public static double bonusOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat, double maxBonus) {
        return ratioOf(entity, stat) * maxBonus;
    }

    public static int levelCap(StatEntry entry) {
        return entry.capacity() * ConfigPlayer.STAT_CAP_PER_CAPACITY.get();
    }

    public static boolean atCap(StatEntry entry) {
        return entry.rolled() && entry.level() >= levelCap(entry);
    }

    public static double ratio(StatEntry entry) {
        if (!entry.rolled() || !ConfigPlayer.STATS_ENABLED.get()) return 0.0;
        int maxProficiency = Math.max(1, ConfigPlayer.STAT_PROFICIENCY_MAX.get());
        int maxCapacity = Math.max(1, ConfigPlayer.STAT_CAPACITY_MAX.get());
        int maxLevel = maxCapacity * Math.max(1, ConfigPlayer.STAT_CAP_PER_CAPACITY.get());
        double denominator = (double) maxProficiency * maxLevel;
        if (denominator <= 0.0) return 0.0;
        return (entry.level() * (double) entry.proficiency()) / denominator;
    }

    public static double reductionOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat,
                                     double maxReduction) {
        return Math.min(maxReduction, bonusOf(entity, stat, maxReduction));
    }

    public static double reduction(PlayerData data, PlayerStat stat, double maxReduction) {
        return Math.min(maxReduction, bonus(data, stat, maxReduction));
    }

    public static double ratio(PlayerData data, PlayerStat stat) {
        StatEntry entry = entry(data, stat);
        int temporary = TemporaryStats.bonus(data, stat);
        if (temporary != 0) {
            entry = entry.withLevelAndProgress(Math.max(0, entry.level() + temporary), entry.progress());
        }
        return ratio(entry);
    }

    public static double bonus(PlayerData data, PlayerStat stat, double maxBonus) {
        return ratio(data, stat) * maxBonus;
    }

    public static double multiplier(PlayerData data, PlayerStat stat, double maxBonus) {
        return 1.0 + bonus(data, stat, maxBonus);
    }

    public static double manaCapacityMultiplier(PlayerData data) {
        return multiplier(data, PlayerStat.MAGIC, ConfigPlayer.MAGIC_CAPACITY_BONUS.get());
    }

    public static double manaChargeMultiplier(PlayerData data) {
        return multiplier(data, PlayerStat.MAGIC, ConfigPlayer.MAGIC_CHARGE_BONUS.get());
    }

    public static double gateMultiplier(PlayerData data) {
        return multiplier(data, PlayerStat.MAGIC, ConfigPlayer.MAGIC_GATE_BONUS.get());
    }

    public static int effectiveGateOutput(PlayerData data) {
        int base = MagicGate.baseOutput(data);
        return Math.max(1, (int) Math.round(base * gateMultiplier(data)));
    }

    public static int effectiveGateEfficiency(PlayerData data) {
        int base = MagicGate.baseEfficiency(data);
        return Math.max(1, (int) Math.round(base * gateMultiplier(data)));
    }
}
