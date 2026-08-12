package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class SpiritMana {

    private SpiritMana() {
    }

    public static int poolFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> ConfigSpirit.SPIRIT_POOL_LESSER.getAsInt();
            case QUASI -> ConfigSpirit.SPIRIT_POOL_QUASI.getAsInt();
            case NORMAL -> ConfigSpirit.SPIRIT_POOL_NORMAL.getAsInt();
            case GREAT -> ConfigSpirit.SPIRIT_POOL_GREAT.getAsInt();
        };
    }

    public static int gatePercentFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> ConfigSpirit.SPIRIT_GATE_PERCENT_LESSER.getAsInt();
            case QUASI -> ConfigSpirit.SPIRIT_GATE_PERCENT_QUASI.getAsInt();
            case NORMAL -> ConfigSpirit.SPIRIT_GATE_PERCENT_NORMAL.getAsInt();
            case GREAT -> ConfigSpirit.SPIRIT_GATE_PERCENT_GREAT.getAsInt();
        };
    }

    public static int spellCapFor(SpiritRank rank) {
        return switch (rank) {
            case LESSER -> ConfigSpirit.SPIRIT_SPELL_CAP_LESSER.getAsInt();
            case QUASI -> ConfigSpirit.SPIRIT_SPELL_CAP_QUASI.getAsInt();
            case NORMAL -> ConfigSpirit.SPIRIT_SPELL_CAP_NORMAL.getAsInt();
            case GREAT -> ConfigSpirit.SPIRIT_SPELL_CAP_GREAT.getAsInt();
        };
    }

    public static int gateShare(SpiritRank rank, int max) {
        return Math.max(1, (int) (max * gatePercentFor(rank) / 100.0));
    }

    public static int capacity(Player player, MagicSchool school) {
        int total = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) total += data.capacity();
        }
        return total + TempSpirits.capacity(player, school);
    }

    public static int current(Player player, MagicSchool school) {
        int total = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) total += Math.min(data.mana(), data.capacity());
        }
        return total + TempSpirits.current(player, school);
    }

    public static int spiritCount(Player player, MagicSchool school) {
        int count = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) count++;
        }
        return count + TempSpirits.count(player, school);
    }

    public static int outputOf(Player player, MagicSchool school) {
        return Math.max(1, gateTotal(player, school, true));
    }

    public static int efficiencyOf(Player player, MagicSchool school) {
        return Math.max(1, gateTotal(player, school, false));
    }

    private static int gateTotal(Player player, MagicSchool school, boolean output) {
        int total = 0;
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && !data.isNamed() && data.school() == school) {
                total += output ? data.output() : data.efficiency();
            }
        }
        return total + TempSpirits.gateTotal(player, school, output);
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
        if (remaining > 0) remaining -= TempSpirits.drain(player, school, remaining);
        return amount - remaining;
    }

    public static void regenTick(Player player) {
        double percent = ConfigMagic.MANA_CHARGE_PERCENT_PER_SECOND.get() / 100.0;
        net.minecraft.world.level.chunk.LevelChunk chunk =
                player.level().getChunkAt(player.blockPosition());
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data == null) continue;
            if (data.named() == NamedSpirit.PUCK) {
                if (player instanceof net.minecraft.server.level.ServerPlayer served) {
                    PuckSiphon.tick(served, stack, data);
                }
                continue;
            }
            int capacity = data.capacity();
            int have = Math.min(data.mana(), capacity);
            if (have >= capacity) continue;
            int wanted = Math.min(Math.max(1, (int) Math.round(capacity * percent)), capacity - have);
            int gain = net.noiilive.hahueuh.ChunkManaData.drain(chunk, wanted);
            if (gain <= 0) continue;
            SpiritAnchor.write(stack, data.withMana(have + gain));
        }
        TempSpirits.regenTick(player);
    }

    public static List<MagicSchool> carriedSchools(Player player) {
        List<MagicSchool> out = new java.util.ArrayList<>();
        for (MagicSchool school : SpiritOrbOrder.DISPLAY_ORDER) {
            if (spiritCount(player, school) > 0) out.add(school);
        }
        return out;
    }
}
