package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/** Reads and writes a player's spirit roster, migrating the old count array on first access. */
public final class SpiritData {

    private static final String KEY = "Spirits";
    private static final String MIGRATED = "Migrated";

    private SpiritData() {
    }

    public static List<SpiritRecord> roster(Player player) {
        CompoundTag tag = net.noiilive.hahueuh.capability.PlayerData.get(player).getSpiritRoster();
        if (!tag.getBoolean(MIGRATED)) {
            // One-time conversion: without this every existing player silently loses their contracts.
            List<SpiritRecord> migrated =
                    SpiritRoster.migrate(net.noiilive.hahueuh.capability.PlayerData.get(player).getSpiritContracts());
            setRoster(player, migrated);
            return migrated;
        }
        return SpiritRoster.load(tag.getList(KEY, net.minecraft.nbt.Tag.TAG_COMPOUND));
    }

    /** Reads a roster straight from its tag, for callers that hold no Player reference. */
    public static List<SpiritRecord> rosterOf(CompoundTag tag) {
        return tag == null ? new java.util.ArrayList<>()
                : SpiritRoster.load(tag.getList(KEY, net.minecraft.nbt.Tag.TAG_COMPOUND));
    }

    public static void setRoster(Player player, List<SpiritRecord> records) {
        CompoundTag tag = new CompoundTag();
        tag.put(KEY, SpiritRoster.save(records));
        tag.putBoolean(MIGRATED, true);
        net.noiilive.hahueuh.capability.PlayerData.get(player).setSpiritRoster(tag);
    }

    public static void update(Player player, SpiritRecord updated) {
        setRoster(player, SpiritRoster.replace(roster(player), updated));
    }
}
