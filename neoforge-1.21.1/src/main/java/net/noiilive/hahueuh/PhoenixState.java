package net.noiilive.hahueuh;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PhoenixState extends SavedData {

    private static final String FILE = "hahueuh_phoenix";

    private final Map<UUID, Integer> nextCounts = new HashMap<>();

    public static PhoenixState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(PhoenixState::new, PhoenixState::load), FILE);
    }

    public static PhoenixState load(CompoundTag tag, HolderLookup.Provider registries) {
        PhoenixState data = new PhoenixState();
        for (String key : tag.getAllKeys()) {
            try {
                data.nextCounts.put(UUID.fromString(key), tag.getInt(key));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        nextCounts.forEach((uuid, count) -> tag.putInt(uuid.toString(), count));
        return tag;
    }

    public int countFor(UUID player) {
        return Math.max(0, nextCounts.getOrDefault(player, 0));
    }

    public void setCount(UUID player, int count) {
        if (count <= 0) nextCounts.remove(player);
        else nextCounts.put(player, count);
        setDirty();
    }
}
