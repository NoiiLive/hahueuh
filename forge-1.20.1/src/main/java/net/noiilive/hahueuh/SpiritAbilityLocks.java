package net.noiilive.hahueuh;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.capability.PlayerDataEvents;

public final class SpiritAbilityLocks {

    private static final int BITS_PER_SPIRIT = 32;

    private SpiritAbilityLocks() {}

    public static NamedSpirit spiritOf(Mob mob) {
        if (mob instanceof BeatriceEntity) return NamedSpirit.BEATRICE;
        if (mob instanceof PuckEntity) return NamedSpirit.PUCK;
        return null;
    }

    private static long bit(NamedSpirit spirit, int abilityIndex) {
        if (abilityIndex < 0 || abilityIndex >= BITS_PER_SPIRIT) return 0L;
        return 1L << (spirit.ordinal() * BITS_PER_SPIRIT + abilityIndex);
    }

    public static boolean isLocked(Player owner, NamedSpirit spirit, int abilityIndex) {
        if (owner == null || spirit == null) return false;
        long mask = bit(spirit, abilityIndex);
        return mask != 0L && (locks(owner) & mask) != 0L;
    }

    public static boolean isLockedFor(Mob mob, int abilityIndex) {
        NamedSpirit spirit = spiritOf(mob);
        if (spirit == null) return false;
        if (!(mob instanceof TamableAnimal tamed) || !(tamed.getOwner() instanceof Player owner)) return false;
        return isLocked(owner, spirit, abilityIndex);
    }

    public static void setLocked(Player owner, NamedSpirit spirit, int abilityIndex, boolean locked) {
        long mask = bit(spirit, abilityIndex);
        if (mask == 0L) return;
        PlayerData data = PlayerData.get(owner);
        if (data == null) return;
        long current = data.getSpiritAbilityLocks();
        data.setSpiritAbilityLocks(locked ? current | mask : current & ~mask);
        if (owner instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            PlayerDataEvents.sync(serverPlayer);
        }
    }

    public static void clear(Player owner, NamedSpirit spirit) {
        long mask = 0L;
        for (int i = 0; i < BITS_PER_SPIRIT; i++) mask |= bit(spirit, i);
        PlayerData data = PlayerData.get(owner);
        if (data == null) return;
        data.setSpiritAbilityLocks(data.getSpiritAbilityLocks() & ~mask);
        if (owner instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            PlayerDataEvents.sync(serverPlayer);
        }
    }

    public static long locks(Player owner) {
        PlayerData data = PlayerData.get(owner);
        return data == null ? 0L : data.getSpiritAbilityLocks();
    }
}
