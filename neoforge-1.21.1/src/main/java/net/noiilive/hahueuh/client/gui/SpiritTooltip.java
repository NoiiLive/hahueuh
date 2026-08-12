package net.noiilive.hahueuh.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.noiilive.hahueuh.MagicSchool;
import net.noiilive.hahueuh.SpiritRank;
import net.noiilive.hahueuh.SpiritStats;

import java.util.ArrayList;
import java.util.List;

public final class SpiritTooltip {

    private SpiritTooltip() {}

    public static List<Component> lines(List<Integer> stats, int index) {
        int base = index * SpiritStats.FIELDS;
        if (stats == null || base + SpiritStats.FIELDS > stats.size()) return List.of();

        int school = stats.get(base);
        int rank = stats.get(base + 1);
        int level = stats.get(base + 2);
        int maxLevel = stats.get(base + 3);
        int exp = stats.get(base + 4);
        int expPerLevel = stats.get(base + 5);
        int output = stats.get(base + 6);
        int efficiency = stats.get(base + 7);

        List<Component> lines = new ArrayList<>();
        if (school >= 0 && school < MagicSchool.values().length) {
            lines.add(Component.translatable("hahueuh.gui.spirit_info.element",
                    Component.translatable(MagicSchool.values()[school].translationKey))
                    .withStyle(ChatFormatting.AQUA));
        }
        lines.add(Component.translatable("hahueuh.gui.spirit_info.type",
                rank >= 0 && rank < SpiritRank.values().length
                        ? Component.translatable(SpiritRank.values()[rank].translationKey)
                        : Component.translatable("hahueuh.gui.spirit_info.named"))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.add(Component.translatable("hahueuh.gui.spirit_info.level", level, maxLevel)
                .withStyle(ChatFormatting.YELLOW));
        lines.add(level >= maxLevel
                ? Component.translatable("hahueuh.gui.spirit_info.exp_max").withStyle(ChatFormatting.GREEN)
                : Component.translatable("hahueuh.gui.spirit_info.exp", exp, expPerLevel)
                        .withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("hahueuh.gui.spirit_info.output", output)
                .withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("hahueuh.gui.spirit_info.efficiency", efficiency)
                .withStyle(ChatFormatting.GOLD));
        return lines;
    }
}
