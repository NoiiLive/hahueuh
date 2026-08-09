package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.UUID;

/**
 * One contracted spirit, with an identity of its own.
 *
 * <p>This replaces counting spirits by (school, rank): two lesser water spirits used to be
 * indistinguishable, so "is this one already bound to a crystal?" could only be answered by hunting
 * through the player's inventory -- and dropping the crystal made a bound spirit look free again,
 * which let the same spirit be anchored over and over for unlimited mana.
 *
 * <p>{@code anchored} therefore lives HERE and not on the item. Losing track of the crystal must not
 * be enough to free the spirit; only an explicit unanchor, or the anchor being destroyed, may do it.
 *
 * @param id       assigned once at contract time and never reused; what an anchor stores
 * @param school   element
 * @param rank     grade
 * @param name     player-chosen, empty when unnamed
 * @param anchored whether this spirit currently occupies a Glintstone
 */
// level, exp and renamed live HERE rather than on the anchor: a spirit keeps what it has learned
// when it is unanchored and rebound, and renaming is a property of the spirit, not of the crystal.
public record SpiritRecord(UUID id, MagicSchool school, SpiritRank rank, String name,
                           boolean anchored, int level, int exp, boolean renamed) {

    public static SpiritRecord create(MagicSchool school, SpiritRank rank, UUID id) {
        return new SpiritRecord(id, school, rank, "", false, SpiritLevels.floorFor(rank), 0, false);
    }

    public SpiritRecord withLevel(int newLevel, int newExp) {
        return new SpiritRecord(id, school, rank, name, anchored,
                Math.max(1, newLevel), Math.max(0, newExp), renamed);
    }

    /** Promotion: grade follows level, so the two can never disagree. */
    public SpiritRecord withRank(SpiritRank newRank) {
        return new SpiritRecord(id, school, newRank, name, anchored, level, exp, renamed);
    }

    /** Used by evolution to grow a generated name without marking it player-chosen. */
    public SpiritRecord withGeneratedName(String value) {
        return new SpiritRecord(id, school, rank, value == null ? "" : value, anchored, level, exp, false);
    }

    public SpiritRecord withName(String value) {
        return new SpiritRecord(id, school, rank, value == null ? "" : value, anchored, level, exp, true);
    }

    public SpiritRecord withAnchored(boolean value) {
        return new SpiritRecord(id, school, rank, name, value, level, exp, renamed);
    }

    /** The player's own name for it if they set one, otherwise the generic "Lesser Water" form. */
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

    /** Returns null for a malformed entry rather than throwing, so one bad record cannot wipe a save. */
    public static SpiritRecord load(CompoundTag tag) {
        if (!tag.hasUUID("Id")) return null;
        MagicSchool school = MagicSchool.byId(tag.getString("School"));
        SpiritRank rank = SpiritRank.byId(tag.getString("Rank"));
        if (school == null || rank == null) return null;
        int level = tag.getInt("Level");
        return new SpiritRecord(tag.getUUID("Id"), school, rank,
                tag.getString("Name"), tag.getBoolean("Anchored"),
                // Records written before levels existed read as 0; floor to the grade, not to 1, or an
                // existing great spirit would demote itself on its first scrap of progress.
                level > 0 ? level : SpiritLevels.floorFor(rank),
                tag.getInt("Exp"), tag.getBoolean("Renamed"));
    }
}
