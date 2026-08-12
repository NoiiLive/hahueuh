package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.noiilive.hahueuh.capability.MobWitchFactorData;

import java.util.List;

public final class MobProtections {

    private static final String HELD_KEY = "Held";
    private static final String ROLLED_KEY = "Rolled";

    private MobProtections() {}

    public static List<ResourceLocation> held(Entity entity) {
        if (!(entity instanceof Mob mob)) return List.of();
        return DivineProtections.heldIn(MobWitchFactorData.get(mob).getDivineProtections());
    }

    public static boolean has(Entity entity, ResourceLocation id) {
        return held(entity).contains(id);
    }

    public static boolean hasAny(Entity entity) {
        if (!(entity instanceof Mob mob)) return false;
        return !MobWitchFactorData.get(mob).getDivineProtections()
                .getList(HELD_KEY, net.minecraft.nbt.Tag.TAG_STRING).isEmpty();
    }

    public static boolean eligible(Mob mob) {
        net.minecraft.resources.ResourceLocation id =
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        for (String allowed : ConfigDivineProtection.MOB_PROTECTION_ELIGIBLE_ENTITIES.get()) {
            if (allowed.equals(id.toString())) return true;
        }
        return false;
    }

    public static void ensureRolled(Mob mob) {
        if (mob.level().isClientSide) return;
        if (!ConfigDivineProtection.ENABLED.get()) return;
        if (!ConfigDivineProtection.MOB_PROTECTIONS_ENABLED.get()) return;
        if (!eligible(mob)) return;
        if (HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().hasAnyWitchFactor(mob.getUUID())) return;
        if (MobWitchFactorData.get(mob).getDivineProtections().getBoolean(ROLLED_KEY)) return;

        List<ResourceLocation> granted = DivineProtections.roll(mob.getRandom(), mob.getServer(),
                true, ConfigDivineProtection.MOB_PROTECTION_CHANCE.get());
        store(mob, granted);
        claimUniques(mob, granted);
    }

    public static void add(Mob mob, ResourceLocation id) {
        List<ResourceLocation> current = new java.util.ArrayList<>(held(mob));
        if (current.contains(id)) return;
        current.add(id);
        store(mob, current);
    }

    public static boolean consume(Mob mob, ResourceLocation id) {
        List<ResourceLocation> current = new java.util.ArrayList<>(held(mob));
        if (!current.remove(id)) return false;
        store(mob, current);
        releaseUnique(mob, id);
        return true;
    }

    public static void transferTo(Mob from, Mob to) {
        onDeath(to);
        List<ResourceLocation> ids = held(from);
        onDeath(from);
        MobWitchFactorData.get(to).setDivineProtections(
                MobWitchFactorData.get(from).getDivineProtections().copy());
        claimUniques(to, ids);
    }

    public static void clear(Mob mob) {
        onDeath(mob);
        store(mob, List.of());
    }

    public static void onDeath(Mob mob) {
        for (ResourceLocation id : held(mob)) releaseUnique(mob, id);
    }

    private static void releaseUnique(Mob mob, ResourceLocation id) {
        net.minecraft.server.MinecraftServer server = mob.getServer();
        if (server == null) return;
        DivineProtections.DivineProtection protection = DivineProtections.get(id);
        if (protection != null && protection.unique()) {
            DivineProtectionOwners.get(server).clearOwner(id, mob.getUUID());
        }
    }

    private static void claimUniques(Mob mob, List<ResourceLocation> ids) {
        net.minecraft.server.MinecraftServer server = mob.getServer();
        if (server == null) return;
        DivineProtectionOwners owners = DivineProtectionOwners.get(server);
        for (ResourceLocation id : ids) {
            DivineProtections.DivineProtection protection = DivineProtections.get(id);
            if (protection != null && protection.unique()) owners.setOwner(id, mob.getUUID());
        }
    }

    private static void store(Mob mob, List<ResourceLocation> ids) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ResourceLocation id : ids) list.add(StringTag.valueOf(id.toString()));
        tag.put(HELD_KEY, list);
        tag.putBoolean(ROLLED_KEY, true);
        MobWitchFactorData.get(mob).setDivineProtections(tag);
    }
}
