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

public final class SecondComing {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "second_coming");

    private record Memory(long lastTick, Set<String> seen) {}

    private static final Map<UUID, Memory> memories = new ConcurrentHashMap<>();

    private SecondComing() {}

    public static void forgetAll() {
        memories.clear();
    }

    private static Memory live(LivingEntity entity) {
        long now = entity.level().getGameTime();
        Memory memory = memories.get(entity.getUUID());
        long window = ConfigDivineProtection.SECOND_COMING_MEMORY_SECONDS.getAsInt() * 20L;
        if (memory == null || now - memory.lastTick() > window) return new Memory(now, new HashSet<>());
        return memory;
    }

    public static String keyOf(DamageSource source) {
        ResourceLocation type = source.typeHolder().unwrapKey()
                .map(net.minecraft.resources.ResourceKey::location).orElse(null);
        Entity direct = source.getDirectEntity();
        EntityType<?> kind = direct == null ? null : direct.getType();
        return (type == null ? "?" : type.toString())
                + "|" + (kind == null ? "?" : EntityType.getKey(kind).toString());
    }

    public static boolean dodges(LivingEntity victim, DamageSource source) {
        if (victim.level().isClientSide) return false;
        if (!DivineProtections.has(victim, PROTECTION_ID)) return false;
        if (!FirstSight.isDodgeable(source) || !FirstSight.canMove(victim)) return false;
        return live(victim).seen().contains(keyOf(source));
    }

    public static void resolve(LivingEntity victim, DamageSource source, boolean landed) {
        long now = victim.level().getGameTime();
        if (DivineProtections.has(victim, PROTECTION_ID)) {
            Memory memory = live(victim);
            Set<String> seen = new HashSet<>(memory.seen());
            if (landed && FirstSight.isDodgeable(source)) seen.add(keyOf(source));
            memories.put(victim.getUUID(), new Memory(now, seen));
        }
        if (source.getEntity() instanceof LivingEntity attacker
                && DivineProtections.has(attacker, PROTECTION_ID)) {
            Memory memory = live(attacker);
            memories.put(attacker.getUUID(), new Memory(now, memory.seen()));
        }
    }
}
