package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Aggregates the BODILESS spirits a player is carrying, by school.
 *
 * <p>Named spirits are excluded throughout: Puck and Beatrice cast for themselves while summoned and
 * fund a spell through the bodied-spirit phase at their own gate, so counting their anchor here too
 * would spend the same mana twice and show a pool the caster cannot actually draw on.
 *
 * <p>A contract is now only a record of entitlement; the spirit itself lives in an anchor item, and
 * mana is stored per anchor. Nothing here touches the player directly any more -- leave the crystal
 * at home and the spirit may as well not exist. That is deliberate: it is what makes anchors a real
 * decision rather than a formality.
 *
 * <p>Pools stay separate per school and are never merged, so yin anchors do nothing for a fire spell.
 * Every method takes a plain {@link Player} so the client HUD and the server share one implementation.
 */
public final class SpiritMana {

    private SpiritMana() {
    }

    public static int poolFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> ConfigMagic.SPIRIT_POOL_LESSER.getAsInt();
            case QUASI -> ConfigMagic.SPIRIT_POOL_QUASI.getAsInt();
            case NORMAL -> ConfigMagic.SPIRIT_POOL_NORMAL.getAsInt();
            case GREAT -> ConfigMagic.SPIRIT_POOL_GREAT.getAsInt();
        };
    }

    /**
     * Share of the configured gate maximum a single spirit of this rank contributes. Spirits stack
     * ADDITIVELY, so a handful of lesser spirits can out-perform one great one.
     */
    public static int gatePercentFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> 10;
            case QUASI -> 20;
            case NORMAL -> 50;
            case GREAT -> 70;
        };
    }

    /** The costliest spell a spirit of this grade can teach. */
    public static int spellCapFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> ConfigMagic.SPIRIT_SPELL_CAP_LESSER.getAsInt();
            case QUASI -> ConfigMagic.SPIRIT_SPELL_CAP_QUASI.getAsInt();
            case NORMAL -> ConfigMagic.SPIRIT_SPELL_CAP_NORMAL.getAsInt();
            case GREAT -> ConfigMagic.SPIRIT_SPELL_CAP_GREAT.getAsInt();
        };
    }

    public static int gateShare(SpiritRank rank, int max) {
        return Math.max(1, Math.round(max * gatePercentFor(rank) / 100.0f));
    }

    public static int capacity(Player player, MagicSchool school) {
        int total = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) total += data.capacity();
        }
        return total;
    }

    public static int current(Player player, MagicSchool school) {
        int total = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) total += Math.min(data.mana(), data.capacity());
        }
        return total;
    }

    /** How many carried spirits of this school there are, which is how many motes a cast shows. */
    public static int spiritCount(Player player, MagicSchool school) {
        int count = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) count++;
        }
        return count;
    }

    /**
     * Combined gate of the carried spirits of a school, halved: they stack additively, so an
     * unbounded sum let a pile of cheap lesser spirits outclass any single great one outright.
     */
    public static int outputOf(Player player, MagicSchool school) {
        return Math.max(1, gateTotal(player, school, true) / 2);
    }

    public static int efficiencyOf(Player player, MagicSchool school) {
        return Math.max(1, gateTotal(player, school, false) / 2);
    }

    private static int gateTotal(Player player, MagicSchool school, boolean output) {
        int total = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) {
                total += output ? data.output() : data.efficiency();
            }
        }
        return total;
    }

    /** Spends across every carried anchor of the school in turn, reporting what it covered. */
    public static int drain(Player player, MagicSchool school, int amount) {
        if (amount <= 0) return 0;
        int remaining = amount;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            if (remaining <= 0) break;
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data == null || data.isNamed() || data.school() != school) continue;
            int have = Math.min(data.mana(), data.capacity());
            if (have <= 0) continue;
            int taken = Math.min(have, remaining);
            // Spending is how a spirit learns, on the same terms a player's Magic Mastery grows.
            SpiritAnchorData spent = data.withMana(have - taken);
            SpiritAnchor.write(stack, SpiritLevels.award(player, spent, SpiritLevels.progressForMana(taken)));
            remaining -= taken;
        }
        return amount - remaining;
    }

    /**
     * A spirit replenishes only from inside its anchor, drawing on the atmosphere itself rather than
     * siphoning from its contractor. Called once a second for players who are not mid-cast.
     */
    public static void regenTick(Player player) {
        double percent = ConfigMagic.MANA_CHARGE_PERCENT_PER_SECOND.get() / 100.0;
        boolean puckHome = PuckAnchor.isHome(player);
        net.minecraft.world.level.chunk.LevelChunk chunk =
                player.level().getChunkAt(player.blockPosition());
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data == null) continue;
            // Puck refills only from inside his crystal, so leaving him summoned costs him.
            if (data.named() == NamedSpirit.PUCK && !puckHome) continue;
            int capacity = data.capacity();
            int have = Math.min(data.mana(), capacity);
            if (have >= capacity) continue;
            int wanted = Math.min(Math.max(1, (int) Math.round(capacity * percent)), capacity - have);
            // Spirits pull from the SAME atmosphere players do, so a chunk can be drained dry and a
            // large pool cannot be filled while standing in one spot.
            int gain = net.noiilive.hahueuh.ChunkManaData.drain(chunk, wanted);
            if (gain <= 0) continue;
            SpiritAnchor.write(stack, data.withMana(have + gain));
        }
    }

    /** The schools the player is carrying at least one anchor for, used to size the orb row. */
    public static List<MagicSchool> carriedSchools(Player player) {
        List<MagicSchool> out = new java.util.ArrayList<>();
        for (MagicSchool school : SpiritOrbOrder.DISPLAY_ORDER) {
            if (spiritCount(player, school) > 0) out.add(school);
        }
        return out;
    }
}
