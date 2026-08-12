package net.noiilive.hahueuh;

import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.PlayerStatBlock;
import net.noiilive.hahueuh.network.StatEntry;

public final class StatBonuses {
    private StatBonuses() {}

    public static PlayerStatBlock blockOf(IAttachmentHolder holder) {
        if (holder instanceof net.minecraft.world.entity.Mob mob) return MobStats.of(mob);
        return holder.getData(ModAttachments.PLAYER_STATS.get());
    }

    public static StatEntry entryOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        return entry(entity, stat);
    }

    public static double ratioOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        return ratio(entity, stat);
    }

    public static double bonusOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat, double maxBonus) {
        return ratioOf(entity, stat) * maxBonus;
    }

    public static StatEntry entry(IAttachmentHolder holder, PlayerStat stat) {
        StatEntry entry = blockOf(holder).get(stat);
        if (!entry.rolled()) return entry;
        if (stat == PlayerStat.MAGIC && OdLagna.heldBy(holder)) {
            return new StatEntry(1, 1, entry.level(), entry.progress());
        }
        boolean mastered = stat == PlayerStat.MAGIC
                ? Sorcery.heldBy(holder)
                : StatMastery.masters(holder, stat);
        if (!mastered) return entry;
        return new StatEntry(ConfigPlayer.STAT_PROFICIENCY_MAX.getAsInt(),
                ConfigPlayer.STAT_CAPACITY_MAX.getAsInt(), entry.level(), entry.progress());
    }

    public static int levelCap(StatEntry entry) {
        return entry.capacity() * ConfigPlayer.STAT_CAP_PER_CAPACITY.getAsInt();
    }

    public static boolean atCap(StatEntry entry) {
        return entry.rolled() && entry.level() >= levelCap(entry);
    }

    public static double ratio(StatEntry entry) {
        if (!entry.rolled() || !ConfigPlayer.STATS_ENABLED.get()) return 0.0;
        int maxProficiency = Math.max(1, ConfigPlayer.STAT_PROFICIENCY_MAX.getAsInt());
        int maxCapacity = Math.max(1, ConfigPlayer.STAT_CAPACITY_MAX.getAsInt());
        int maxLevel = maxCapacity * Math.max(1, ConfigPlayer.STAT_CAP_PER_CAPACITY.getAsInt());
        double denominator = (double) maxProficiency * maxLevel;
        if (denominator <= 0.0) return 0.0;
        return (entry.level() * (double) entry.proficiency()) / denominator;
    }

    public static double reductionOf(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat,
                                     double maxReduction) {
        return Math.min(maxReduction, bonusOf(entity, stat, maxReduction));
    }

    public static double ratio(IAttachmentHolder holder, PlayerStat stat) {
        StatEntry entry = entry(holder, stat);
        int temporary = TemporaryStats.bonus(holder, stat);
        if (holder instanceof net.minecraft.world.entity.Mob mob) temporary += CombatTempStats.liveBonus(mob, stat);
        if (temporary != 0) {
            entry = entry.withLevelAndProgress(Math.max(0, entry.level() + temporary), entry.progress());
        }
        return ratio(entry);
    }

    public static double bonus(IAttachmentHolder holder, PlayerStat stat, double maxBonus) {
        return ratio(holder, stat) * maxBonus;
    }

    public static double multiplier(IAttachmentHolder holder, PlayerStat stat, double maxBonus) {
        return 1.0 + bonus(holder, stat, maxBonus);
    }

    public static double manaCapacityMultiplier(IAttachmentHolder holder) {
        return multiplier(holder, PlayerStat.MAGIC, ConfigPlayer.MAGIC_CAPACITY_BONUS.get());
    }

    public static double manaChargeMultiplier(IAttachmentHolder holder) {
        return multiplier(holder, PlayerStat.MAGIC, ConfigPlayer.MAGIC_CHARGE_BONUS.get());
    }

    public static double gateMultiplier(IAttachmentHolder holder) {
        return multiplier(holder, PlayerStat.MAGIC, ConfigPlayer.MAGIC_GATE_BONUS.get());
    }

    public static int effectiveGateOutput(IAttachmentHolder holder) {
        int base = MagicGate.baseOutput(holder);
        return Math.max(1, (int) Math.round(base * gateMultiplier(holder)));
    }

    public static int effectiveGateEfficiency(IAttachmentHolder holder) {
        int base = MagicGate.baseEfficiency(holder);
        return Math.max(1, (int) Math.round(base * gateMultiplier(holder)));
    }
}
