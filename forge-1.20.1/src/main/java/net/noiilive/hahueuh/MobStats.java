package net.noiilive.hahueuh;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.noiilive.hahueuh.capability.MobWitchFactorData;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.PlayerStatBlock;
import net.noiilive.hahueuh.network.StatEntry;

public final class MobStats {

    private MobStats() {}

    public static PlayerStatBlock of(Entity entity) {
        if (!(entity instanceof Mob mob)) return PlayerStatBlock.UNROLLED;
        return MobWitchFactorData.get(mob).getStats();
    }

    public static StatEntry get(Entity entity, PlayerStat stat) {
        return of(entity).get(stat);
    }

    public static int level(Entity entity, PlayerStat stat) {
        return get(entity, stat).level();
    }

    public static boolean eligible(Mob mob) {
        net.minecraft.resources.ResourceLocation id =
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        for (String allowed : ConfigPlayer.MOB_STATS_ELIGIBLE_ENTITIES.get()) {
            if (allowed.equals(id.toString())) return true;
        }
        return false;
    }

    public static void ensureRolled(Mob mob) {
        if (mob.level().isClientSide) return;
        if (!ConfigPlayer.STATS_ENABLED.get() || !ConfigPlayer.MOB_STATS_ENABLED.get()) return;
        if (!eligible(mob)) return;
        boolean fresh = !MobWitchFactorData.get(mob).getStats().rolled();
        if (fresh) MobWitchFactorData.get(mob).setStats(roll(mob.getRandom()));
        StatEffects.applyAttributes(mob);
        if (fresh) mob.setHealth(mob.getMaxHealth());
    }

    static void store(Mob mob, PlayerStatBlock block) {
        MobWitchFactorData.get(mob).setStats(block);
    }

    public static PlayerStatBlock roll(RandomSource random) {
        int proficiencyMax = ConfigPlayer.STAT_PROFICIENCY_MAX.get();
        int capacityMax = ConfigPlayer.STAT_CAPACITY_MAX.get();
        int perCapacity = Math.max(1, ConfigPlayer.STAT_CAP_PER_CAPACITY.get());

        PlayerStatBlock block = PlayerStatBlock.UNROLLED;
        for (PlayerStat stat : PlayerStat.ORDERED) {
            int proficiency = 1 + random.nextInt(proficiencyMax);
            int capacity = 1 + random.nextInt(capacityMax);
            int level = 1 + random.nextInt(Math.max(1, capacity * perCapacity));
            block = block.with(stat, new StatEntry(proficiency, capacity, level, 0));
        }
        return block;
    }
}
