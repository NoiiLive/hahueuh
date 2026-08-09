package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A player's contracted spirits, each with its own identity.
 *
 * <p>Supersedes counting by (school, rank). Because every spirit has a UUID, "is this one already
 * anchored?" is answered by the spirit's own {@code anchored} flag rather than by searching the
 * inventory -- which is what closes the duplication exploit, where dropping a bound crystal made the
 * spirit look free and let it be anchored a second time.
 */
public final class SpiritRoster {

    private SpiritRoster() {
    }

    public static ListTag save(List<SpiritRecord> records) {
        ListTag list = new ListTag();
        for (SpiritRecord record : records) list.add(record.save());
        return list;
    }

    public static List<SpiritRecord> load(ListTag list) {
        List<SpiritRecord> out = new ArrayList<>();
        if (list == null) return out;
        for (Tag tag : list) {
            if (!(tag instanceof CompoundTag compound)) continue;
            SpiritRecord record = SpiritRecord.load(compound);
            if (record != null) out.add(record);
        }
        return out;
    }

    /**
     * Builds a roster from the old {@code int[24]} count array, minting a UUID per spirit. Called
     * once when a player has counts but no records, so nobody loses their contracts on update.
     */
    public static List<SpiritRecord> migrate(int[] counts) {
        List<SpiritRecord> out = new ArrayList<>();
        if (counts == null) return out;
        for (MagicSchool school : MagicSchool.values()) {
            for (SpiritRank rank : SpiritRank.values()) {
                int held = SpiritContracts.count(counts, school, rank);
                for (int i = 0; i < held; i++) {
                    out.add(SpiritRecord.create(school, rank, UUID.randomUUID()));
                }
            }
        }
        return out;
    }

    public static SpiritRecord find(List<SpiritRecord> records, UUID id) {
        if (id == null) return null;
        for (SpiritRecord record : records) {
            if (record.id().equals(id)) return record;
        }
        return null;
    }

    /** Replaces the record with this id, returning a new list; unknown ids are ignored. */
    public static List<SpiritRecord> replace(List<SpiritRecord> records, SpiritRecord updated) {
        List<SpiritRecord> out = new ArrayList<>(records.size());
        for (SpiritRecord record : records) {
            out.add(record.id().equals(updated.id()) ? updated : record);
        }
        return out;
    }

    /** Unanchored spirits in orb display order, which is what the bind menu offers. */
    public static List<SpiritRecord> unanchored(List<SpiritRecord> records) {
        List<SpiritRecord> out = new ArrayList<>();
        for (MagicSchool school : SpiritOrbOrder.DISPLAY_ORDER) {
            for (SpiritRank rank : SpiritRank.values()) {
                for (SpiritRecord record : records) {
                    if (!record.anchored() && record.school() == school && record.rank() == rank) {
                        out.add(record);
                    }
                }
            }
        }
        return out;
    }

    public static List<SpiritRecord> anchored(List<SpiritRecord> records) {
        List<SpiritRecord> out = new ArrayList<>();
        for (SpiritRecord record : records) {
            if (record.anchored()) out.add(record);
        }
        return out;
    }

    /**
     * The highest spell cost any contracted spirit of this school can grant. Zero when none is held,
     * so a caller can treat "no spirit" and "spirit too weak" through the same comparison.
     */
    public static int bestSpellCap(List<SpiritRecord> records, MagicSchool school) {
        int best = 0;
        for (SpiritRecord record : records) {
            if (record.school() != school) continue;
            best = Math.max(best, SpiritMana.spellCapFor(record.rank()));
        }
        return best;
    }

    /** True when the player holds any spirit of this school, anchored or not (school access). */
    public static boolean hasSchool(List<SpiritRecord> records, MagicSchool school) {
        for (SpiritRecord record : records) {
            if (record.school() == school) return true;
        }
        return false;
    }
}
