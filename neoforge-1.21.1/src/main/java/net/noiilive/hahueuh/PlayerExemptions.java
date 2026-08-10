package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;

public final class PlayerExemptions {

    private PlayerExemptions() {
    }

    public static boolean skipsCooldowns(Player player) {
        return player.isCreative() || !player.getData(ModAttachments.PLAYER_COOLDOWNS_ENABLED.get());
    }

    public static boolean skipsCosts(Player player) {
        return player.isCreative() || !player.getData(ModAttachments.PLAYER_MANA_COST_ENABLED.get());
    }

    public static boolean cooldownsEnabled(Player player) {
        return player.getData(ModAttachments.PLAYER_COOLDOWNS_ENABLED.get());
    }

    public static boolean manaCostEnabled(Player player) {
        return player.getData(ModAttachments.PLAYER_MANA_COST_ENABLED.get());
    }

    public static void setCooldownsEnabled(Player player, boolean value) {
        player.setData(ModAttachments.PLAYER_COOLDOWNS_ENABLED.get(), value);
    }

    public static void setManaCostEnabled(Player player, boolean value) {
        player.setData(ModAttachments.PLAYER_MANA_COST_ENABLED.get(), value);
    }
}
