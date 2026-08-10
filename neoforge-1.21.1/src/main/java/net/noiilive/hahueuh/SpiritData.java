package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class SpiritData {

    private static final String KEY = "Spirits";
    private static final String MIGRATED = "Migrated";

    private SpiritData() {
    }

    public static List<SpiritRecord> roster(Player player) {
        CompoundTag tag = player.getData(ModAttachments.PLAYER_SPIRIT_ROSTER.get());
        if (!tag.getBoolean(MIGRATED)) {
            List<SpiritRecord> migrated =
                    SpiritRoster.migrate(player.getData(ModAttachments.PLAYER_SPIRIT_CONTRACTS.get()));
            setRoster(player, migrated);
            return migrated;
        }
        return SpiritRoster.load(tag.getList(KEY, net.minecraft.nbt.Tag.TAG_COMPOUND));
    }

    public static List<SpiritRecord> rosterOf(CompoundTag tag) {
        return tag == null ? new java.util.ArrayList<>()
                : SpiritRoster.load(tag.getList(KEY, net.minecraft.nbt.Tag.TAG_COMPOUND));
    }

    public static void setRoster(Player player, List<SpiritRecord> records) {
        CompoundTag tag = new CompoundTag();
        tag.put(KEY, SpiritRoster.save(records));
        tag.putBoolean(MIGRATED, true);
        player.setData(ModAttachments.PLAYER_SPIRIT_ROSTER.get(), tag);
    }

    public static void update(Player player, SpiritRecord updated) {
        setRoster(player, SpiritRoster.replace(roster(player), updated));
    }
}
