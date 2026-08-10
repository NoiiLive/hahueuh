package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.UUID;

public record SpiritRecord(UUID id, MagicSchool school, SpiritRank rank, String name,
                           boolean anchored, int level, int exp, boolean renamed) {

    public static SpiritRecord create(MagicSchool school, SpiritRank rank, UUID id) {
        return new SpiritRecord(id, school, rank, "", false, SpiritLevels.floorFor(rank), 0, false);
    }

    public SpiritRecord withLevel(int newLevel, int newExp) {
        return new SpiritRecord(id, school, rank, name, anchored,
                Math.max(1, newLevel), Math.max(0, newExp), renamed);
    }

    public SpiritRecord withRank(SpiritRank newRank) {
        return new SpiritRecord(id, school, newRank, name, anchored, level, exp, renamed);
    }

    public SpiritRecord withGeneratedName(String value) {
        return new SpiritRecord(id, school, rank, value == null ? "" : value, anchored, level, exp, false);
    }

    public SpiritRecord withName(String value) {
        return new SpiritRecord(id, school, rank, value == null ? "" : value, anchored, level, exp, true);
    }

    public SpiritRecord withAnchored(boolean value) {
        return new SpiritRecord(id, school, rank, name, value, level, exp, renamed);
    }

    public Component displayName() {
        return name.isEmpty() ? SpiritContracts.elementalName(school, rank) : Component.literal(name);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Id", id);
        tag.putString("School", school.id);
        tag.putString("Rank", rank.id);
        tag.putString("Name", name);
        tag.putBoolean("Anchored", anchored);
        tag.putInt("Level", level);
        tag.putInt("Exp", exp);
        tag.putBoolean("Renamed", renamed);
        return tag;
    }

    public static SpiritRecord load(CompoundTag tag) {
        if (!tag.hasUUID("Id")) return null;
        MagicSchool school = MagicSchool.byId(tag.getString("School"));
        SpiritRank rank = SpiritRank.byId(tag.getString("Rank"));
        if (school == null || rank == null) return null;
        int level = tag.getInt("Level");
        return new SpiritRecord(tag.getUUID("Id"), school, rank,
                tag.getString("Name"), tag.getBoolean("Anchored"),
                level > 0 ? level : SpiritLevels.floorFor(rank),
                tag.getInt("Exp"), tag.getBoolean("Renamed"));
    }
}
