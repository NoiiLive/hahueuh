package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Initiative {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "initiative");

    private record Memory(long lastTick, boolean incomingSpent, boolean outgoingSpent) {}

    private static final Map<UUID, Memory> memories = new ConcurrentHashMap<>();

    private Initiative() {}

    public static void forgetAll() {
        memories.clear();
    }

    private static boolean heldBy(Entity entity) {
        return entity instanceof LivingEntity living && DivineProtections.has(living, PROTECTION_ID);
    }

    private static Memory live(LivingEntity entity) {
        long now = entity.level().getGameTime();
        Memory memory = memories.get(entity.getUUID());
        long window = ConfigDivineProtection.INITIATIVE_MEMORY_SECONDS.getAsInt() * 20L;
        if (memory == null || now - memory.lastTick() > window) return new Memory(now, false, false);
        return memory;
    }

    public static boolean strikeGuaranteed(Entity attacker) {
        if (!heldBy(attacker)) return false;
        return !live((LivingEntity) attacker).outgoingSpent();
    }

    public static boolean negates(LivingEntity victim, Entity attacker) {
        if (attacker == null || attacker == victim || !heldBy(victim)) return false;
        if (strikeGuaranteed(attacker)) return false;
        return !live(victim).incomingSpent();
    }

    public static void resolve(LivingEntity victim, Entity attacker, boolean negated) {
        long now = victim.level().getGameTime();
        if (heldBy(victim)) {
            Memory memory = live(victim);
            memories.put(victim.getUUID(), new Memory(now,
                    memory.incomingSpent() || negated, memory.outgoingSpent()));
        }
        if (heldBy(attacker)) {
            LivingEntity striker = (LivingEntity) attacker;
            Memory memory = live(striker);
            memories.put(striker.getUUID(), new Memory(now, memory.incomingSpent(), true));
        }
    }

    public static void playDodge(LivingEntity victim, Entity attacker) {
        DodgeEffects.playFor(victim, attacker);
    }
}
