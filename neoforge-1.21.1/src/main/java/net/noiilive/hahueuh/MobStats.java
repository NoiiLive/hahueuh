package net.noiilive.hahueuh;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.PlayerStatBlock;
import net.noiilive.hahueuh.network.StatEntry;

public final class MobStats {

    private MobStats() {}

    public static PlayerStatBlock of(Entity entity) {
        if (!(entity instanceof Mob mob)) return PlayerStatBlock.UNROLLED;
        return mob.getData(ModAttachments.MOB_STATS.get());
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
        boolean fresh = !mob.getData(ModAttachments.MOB_STATS.get()).rolled();
        if (fresh) mob.setData(ModAttachments.MOB_STATS.get(), roll(mob.getRandom()));
        StatEffects.applyAttributes(mob);
        if (fresh) mob.setHealth(mob.getMaxHealth());
    }

    static void store(Mob mob, PlayerStatBlock block) {
        mob.setData(ModAttachments.MOB_STATS.get(), block);
    }

    public static PlayerStatBlock roll(RandomSource random) {
        int proficiencyMax = ConfigPlayer.STAT_PROFICIENCY_MAX.getAsInt();
        int capacityMax = ConfigPlayer.STAT_CAPACITY_MAX.getAsInt();
        int perCapacity = Math.max(1, ConfigPlayer.STAT_CAP_PER_CAPACITY.getAsInt());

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
