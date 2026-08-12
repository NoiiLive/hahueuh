package net.noiilive.hahueuh;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DivineProtectionOwners extends SavedData {

    private static final String FILE = "hahueuh_divine_protection_owners";

    private final Map<ResourceLocation, UUID> owners = new HashMap<>();

    public static DivineProtectionOwners get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(DivineProtectionOwners::new, DivineProtectionOwners::load), FILE);
    }

    public static DivineProtectionOwners load(CompoundTag tag, HolderLookup.Provider registries) {
        DivineProtectionOwners data = new DivineProtectionOwners();
        for (String key : tag.getAllKeys()) {
            ResourceLocation id = ResourceLocation.tryParse(key);
            if (id != null && tag.hasUUID(key)) data.owners.put(id, tag.getUUID(key));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        owners.forEach((id, owner) -> tag.putUUID(id.toString(), owner));
        return tag;
    }

    public UUID ownerOf(ResourceLocation id) {
        return owners.get(id);
    }

    public void setOwner(ResourceLocation id, UUID owner) {
        if (owner == null) owners.remove(id);
        else owners.put(id, owner);
        setDirty();
    }

    public void clearOwner(ResourceLocation id, UUID expected) {
        UUID current = owners.get(id);
        if (current != null && current.equals(expected)) {
            owners.remove(id);
            setDirty();
        }
    }
}
