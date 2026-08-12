package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class Clouds {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "clouds");

    private Clouds() {}

    public static boolean heldBy(Player player) {
        return DivineProtections.has(player, PROTECTION_ID);
    }

    public static double cloudLevel() {
        return ConfigDivineProtection.CLOUDS_LEVEL.get();
    }

    public static boolean canWalk(Player player) {
        return !player.isSpectator() && heldBy(player) && player.getY() >= cloudLevel();
    }
}
