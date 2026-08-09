package net.noiilive.hahueuh;

import net.minecraft.util.RandomSource;

/**
 * Spirits grow. They earn progress on the same terms a player's Magic Mastery does, and crossing a
 * grade threshold promotes them outright -- so a lesser spirit kept and used long enough becomes a
 * great one rather than staying a starter forever.
 */
public final class SpiritLevels {

    private SpiritLevels() {
    }

    public static int maxLevel() {
        return Math.max(1, ConfigMagic.SPIRIT_LEVEL_MAX.getAsInt());
    }

    public static int progressPerLevel() {
        return Math.max(1, ConfigPlayer.STAT_PROGRESS_PER_LEVEL.getAsInt());
    }

    /** The lowest level of each grade; also the promotion thresholds. */
    public static int floorFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> 1;
            case QUASI -> ConfigMagic.SPIRIT_LEVEL_QUASI.getAsInt();
            case NORMAL -> ConfigMagic.SPIRIT_LEVEL_NORMAL.getAsInt();
            case GREAT -> ConfigMagic.SPIRIT_LEVEL_GREAT.getAsInt();
        };
    }

    /** The grade a level belongs to, which is what drives promotion. */
    public static SpiritRank rankForLevel(int level) {
        if (level >= floorFor(SpiritRank.GREAT)) return SpiritRank.GREAT;
        if (level >= floorFor(SpiritRank.NORMAL)) return SpiritRank.NORMAL;
        if (level >= floorFor(SpiritRank.QUASI)) return SpiritRank.QUASI;
        return SpiritRank.LESSER;
    }

    /**
     * A starting level somewhere inside the grade's own band, so two lesser spirits are not identical
     * and one may be noticeably closer to promotion than the other.
     */
    public static int rollStartingLevel(SpiritRank rank, RandomSource random) {
        int floor = floorFor(rank);
        int ceiling = switch (rank) {
            case LESSER -> floorFor(SpiritRank.QUASI) - 1;
            case QUASI -> floorFor(SpiritRank.NORMAL) - 1;
            case NORMAL -> floorFor(SpiritRank.GREAT) - 1;
            case GREAT -> maxLevel();
        };
        if (ceiling <= floor) return floor;
        return floor + random.nextInt(ceiling - floor + 1);
    }

    /** Progress awarded for mana a spirit spent, on the player's Magic Mastery terms. */
    public static int progressForMana(int manaSpent) {
        if (manaSpent <= 0) return 0;
        return (int) Math.round(manaSpent / 100.0 * ConfigPlayer.STAT_XP_PER_100_MANA_CHARGED.get());
    }

    /**
     * Folds progress in, levelling and promoting as far as it carries. Returns the updated data; the
     * caller writes it back to the stack.
     */
    public static SpiritAnchorData award(net.minecraft.world.entity.player.Player owner,
                                        SpiritAnchorData data, int progress) {
        if (progress <= 0 || data.isNamed()) return data;

        int startLevel = data.level();
        SpiritRank startRank = data.rank();
        int level = data.level();
        int exp = data.exp() + progress;
        int perLevel = progressPerLevel();
        int max = maxLevel();

        while (level < max && exp >= perLevel) {
            exp -= perLevel;
            level++;
        }
        if (level >= max) {
            level = max;
            exp = 0;
        }

        SpiritRank rank = rankForLevel(level);
        // Promotion is derived from the level rather than stored separately, so the two can never
        // disagree after a config change.
        SpiritAnchorData grown = data.withLevel(level, exp).withRank(rank);

        if (rank != startRank && !grown.renamed() && !grown.name().isEmpty()) {
            // An unrenamed spirit grows its own name, so evolution is visible without opening a menu.
            grown = grown.withName(SpiritNames.extend(grown.name(), owner.getRandom()), false);
        }
        // The ROSTER is authoritative -- the anchor only mirrors it, so progress survives unanchoring.
        writeBack(owner, grown);
        announce(owner, data, grown, startLevel, startRank);
        return grown;
    }

    private static void writeBack(net.minecraft.world.entity.player.Player owner, SpiritAnchorData data) {
        if (!(owner instanceof net.minecraft.server.level.ServerPlayer player)) return;
        if (data.spiritId() == null) return;
        SpiritRecord record = SpiritRoster.find(SpiritData.roster(player), data.spiritId());
        if (record == null) return;
        SpiritRecord updated = record.withLevel(data.level(), data.exp()).withRank(data.rank());
        if (!record.renamed()) updated = updated.withGeneratedName(data.name());
        SpiritData.update(player, updated);
    }

    private static void announce(net.minecraft.world.entity.player.Player owner, SpiritAnchorData before,
                                 SpiritAnchorData after, int startLevel, SpiritRank startRank) {
        if (!(owner instanceof net.minecraft.server.level.ServerPlayer player)) return;
        if (after.rank() != startRank) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.message.spirit_evolved", before.displayName(), after.displayName(),
                            SpiritContracts.elementalName(after.school(), after.rank()))
                    .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE), true);
        } else if (after.level() != startLevel) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.message.spirit_levelled", after.displayName(), startLevel, after.level())
                    .withStyle(net.minecraft.ChatFormatting.AQUA), true);
        }
    }
}
