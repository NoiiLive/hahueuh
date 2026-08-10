package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;

public final class PlayerExemptions {

    private PlayerExemptions() {
    }

    public static boolean skipsCooldowns(Player player) {
        return player.isCreative() || !net.noiilive.hahueuh.capability.PlayerData.get(player).isCooldownsEnabled();
    }

    public static boolean skipsCosts(Player player) {
        return player.isCreative() || !net.noiilive.hahueuh.capability.PlayerData.get(player).isManaCostEnabled();
    }

    public static boolean cooldownsEnabled(Player player) {
        return net.noiilive.hahueuh.capability.PlayerData.get(player).isCooldownsEnabled();
    }

    public static boolean manaCostEnabled(Player player) {
        return net.noiilive.hahueuh.capability.PlayerData.get(player).isManaCostEnabled();
    }

    public static void setCooldownsEnabled(Player player, boolean value) {
        net.noiilive.hahueuh.capability.PlayerData.get(player).setCooldownsEnabled(value);
    }

    public static void setManaCostEnabled(Player player, boolean value) {
        net.noiilive.hahueuh.capability.PlayerData.get(player).setManaCostEnabled(value);
    }
}
