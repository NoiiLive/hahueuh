package net.noiilive.hahueuh;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.noiilive.hahueuh.network.PlayerStat;

public final class CombatTempStats {

    private CombatTempStats() {}

    public static int liveBonus(net.minecraft.world.entity.LivingEntity entity, PlayerStat stat) {
        int amount = StatMastery.bonusFor(entity, stat) + Celestial.bonusFor(entity);
        if (stat == PlayerStat.STRENGTH || stat == PlayerStat.FORTITUDE || stat == PlayerStat.COMBAT) {
            amount += Fireplay.bonusFor(entity) + SheddingBlood.bonusFor(entity);
        }
        return amount;
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            for (PlayerStat stat : PlayerStat.ORDERED) {
                TemporaryStats.set(player, stat, liveBonus(player, stat));
            }
        }
    }
}
