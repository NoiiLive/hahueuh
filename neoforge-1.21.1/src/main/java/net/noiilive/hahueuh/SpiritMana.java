package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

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

    public static int gatePercentFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> 10;
            case QUASI -> 20;
            case NORMAL -> 50;
            case GREAT -> 70;
        };
    }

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

    public static int spiritCount(Player player, MagicSchool school) {
        int count = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) count++;
        }
        return count;
    }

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
            SpiritAnchorData spent = data.withMana(have - taken);
            SpiritAnchor.write(stack, SpiritLevels.award(player, spent, SpiritLevels.progressForMana(taken)));
            remaining -= taken;
        }
        return amount - remaining;
    }

    public static void regenTick(Player player) {
        double percent = ConfigMagic.MANA_CHARGE_PERCENT_PER_SECOND.get() / 100.0;
        boolean puckHome = PuckAnchor.isHome(player);
        net.minecraft.world.level.chunk.LevelChunk chunk =
                player.level().getChunkAt(player.blockPosition());
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data == null) continue;
            if (data.named() == NamedSpirit.PUCK && !puckHome) continue;
            int capacity = data.capacity();
            int have = Math.min(data.mana(), capacity);
            if (have >= capacity) continue;
            int wanted = Math.min(Math.max(1, (int) Math.round(capacity * percent)), capacity - have);
            int gain = net.noiilive.hahueuh.ChunkManaData.drain(chunk, wanted);
            if (gain <= 0) continue;
            SpiritAnchor.write(stack, data.withMana(have + gain));
        }
    }

    public static List<MagicSchool> carriedSchools(Player player) {
        List<MagicSchool> out = new java.util.ArrayList<>();
        for (MagicSchool school : SpiritOrbOrder.DISPLAY_ORDER) {
            if (spiritCount(player, school) > 0) out.add(school);
        }
        return out;
    }
}
