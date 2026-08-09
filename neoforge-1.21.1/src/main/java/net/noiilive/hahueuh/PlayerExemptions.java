package net.noiilive.hahueuh;

import net.minecraft.world.entity.player.Player;

/**
 * Per-player waivers for skill cooldowns and casting costs, set by command.
 *
 * <p>Separate from creative mode on purpose: an operator may want a survival player exempted for
 * testing or an event without handing them creative, and equally a creative player is still exempt
 * whether or not a waiver was ever set. Both conditions are checked in one place so no call site
 * has to remember both.
 */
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
