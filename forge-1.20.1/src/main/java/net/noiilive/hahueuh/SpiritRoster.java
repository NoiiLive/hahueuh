package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    public static List<SpiritRecord> migrate(int[] counts) {
        List<SpiritRecord> out = new ArrayList<>();
        if (counts == null) return out;
        for (MagicSchool school : MagicSchool.ELEMENTS) {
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

    public static List<SpiritRecord> replace(List<SpiritRecord> records, SpiritRecord updated) {
        List<SpiritRecord> out = new ArrayList<>(records.size());
        for (SpiritRecord record : records) {
            out.add(record.id().equals(updated.id()) ? updated : record);
        }
        return out;
    }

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

    public static int bestSpellCap(List<SpiritRecord> records, MagicSchool school) {
        int best = 0;
        for (SpiritRecord record : records) {
            if (record.school() != school) continue;
            best = Math.max(best, SpiritMana.spellCapFor(record.rank()));
        }
        return best;
    }

    public static List<net.minecraft.network.chat.Component> describe(List<SpiritRecord> records, int namedMask) {
        List<net.minecraft.network.chat.Component> list = new ArrayList<>();
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (SpiritContracts.hasNamed(namedMask, spirit)) {
                list.add(net.minecraft.network.chat.Component.translatable(spirit.translationKey));
            }
        }
        for (MagicSchool school : SpiritOrbOrder.DISPLAY_ORDER) {
            for (SpiritRank rank : SpiritRank.values()) {
                for (SpiritRecord record : records) {
                    if (record.school() != school || record.rank() != rank) continue;
                    list.add(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.command.spirit_entry", record.displayName(),
                            SpiritContracts.elementalName(school, rank)));
                }
            }
        }
        return list;
    }

    public static boolean hasSchool(List<SpiritRecord> records, MagicSchool school) {
        for (SpiritRecord record : records) {
            if (record.school() == school) return true;
        }
        return false;
    }
}
