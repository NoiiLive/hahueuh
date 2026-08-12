package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AttackMemory {

    private record Memory(long lastTick, Set<String> seen) {}

    private static final Map<UUID, Memory> memories = new ConcurrentHashMap<>();

    private AttackMemory() {}

    public static void forgetAll() {
        memories.clear();
    }

    public static String keyOf(DamageSource source) {
        ResourceLocation type = source.typeHolder().unwrapKey()
                .map(net.minecraft.resources.ResourceKey::location).orElse(null);
        Entity direct = source.getDirectEntity();
        EntityType<?> kind = direct == null ? null : direct.getType();
        return (type == null ? "?" : type.toString())
                + "|" + (kind == null ? "?" : EntityType.getKey(kind).toString());
    }

    private static Memory live(LivingEntity entity) {
        long now = entity.level().getGameTime();
        Memory memory = memories.get(entity.getUUID());
        long window = ConfigDivineProtection.SECOND_COMING_MEMORY_SECONDS.getAsInt() * 20L;
        if (memory == null || now - memory.lastTick() > window) return new Memory(now, new HashSet<>());
        return memory;
    }

    public static boolean knows(LivingEntity victim, DamageSource source) {
        return live(victim).seen().contains(keyOf(source));
    }

    public static void remember(LivingEntity victim, DamageSource source) {
        Memory memory = live(victim);
        Set<String> seen = new HashSet<>(memory.seen());
        seen.add(keyOf(source));
        memories.put(victim.getUUID(), new Memory(victim.level().getGameTime(), seen));
    }

    public static void touch(LivingEntity entity) {
        Memory memory = live(entity);
        memories.put(entity.getUUID(), new Memory(entity.level().getGameTime(), memory.seen()));
    }
}
