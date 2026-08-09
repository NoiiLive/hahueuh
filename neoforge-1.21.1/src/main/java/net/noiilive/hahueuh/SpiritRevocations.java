package net.noiilive.hahueuh;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SpiritRevocations extends SavedData {

    private static final String FILE = "hahueuh_spirit_contracts";

    private final Set<UUID> revoked = new HashSet<>();
    private final Map<String, UUID> owners = new HashMap<>();

    public static SpiritRevocations get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(SpiritRevocations::new, SpiritRevocations::load), FILE);
    }

    public static SpiritRevocations load(CompoundTag tag, HolderLookup.Provider registries) {
        SpiritRevocations data = new SpiritRevocations();
        ListTag list = tag.getList("Revoked", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < list.size(); i++) {
            data.revoked.add(NbtUtils.loadUUID(list.get(i)));
        }
        CompoundTag ownerTag = tag.getCompound("Owners");
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (ownerTag.hasUUID(spirit.id)) {
                data.owners.put(spirit.id, ownerTag.getUUID(spirit.id));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (UUID uuid : revoked) list.add(NbtUtils.createUUID(uuid));
        tag.put("Revoked", list);
        CompoundTag ownerTag = new CompoundTag();
        owners.forEach(ownerTag::putUUID);
        tag.put("Owners", ownerTag);
        return tag;
    }

    public UUID ownerOf(NamedSpirit spirit) {
        return owners.get(spirit.id);
    }

    public void setOwner(NamedSpirit spirit, UUID owner) {
        if (owner == null) owners.remove(spirit.id);
        else owners.put(spirit.id, owner);
        setDirty();
    }

    public void clearOwner(NamedSpirit spirit, UUID owner) {
        if (owner.equals(owners.get(spirit.id))) {
            owners.remove(spirit.id);
            setDirty();
        }
    }

    public void revoke(UUID owner) {
        if (revoked.add(owner)) setDirty();
    }

    public void clear(UUID owner) {
        if (revoked.remove(owner)) setDirty();
    }

    public boolean isRevoked(UUID owner) {
        return revoked.contains(owner);
    }
}
