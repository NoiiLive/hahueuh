package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.network.PlayerStat;

public final class Fireplay {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "fireplay");

    private Fireplay() {}

    public static boolean heldBy(net.minecraft.world.entity.LivingEntity entity) {
        return DivineProtections.has(entity, PROTECTION_ID);
    }

    public static boolean shrugsOff(DamageSource source) {
        return source.is(DamageTypeTags.IS_EXPLOSION);
    }

    public static int bonusFor(net.minecraft.world.entity.LivingEntity entity) {
        if (!heldBy(entity) || !entity.isOnFire()) return 0;
        return ConfigDivineProtection.FIREPLAY_STAT_BONUS.get();
    }
}
