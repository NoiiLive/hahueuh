package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class SpiritEffects {

    private SpiritEffects() {
    }

    public static void spawnCastParticles(ServerPlayer player, MagicSchool school) {
        if (!(player.level() instanceof ServerLevel level)) return;
        for (SpiritRank rank : SpiritRank.values()) {
            int count = SpiritAnchor.carriedCount(player, school, rank);
            if (count <= 0) continue;
            level.sendParticles(ModParticles.get(rank, school),
                    player.getX(), player.getY() + player.getBbHeight() * 0.6, player.getZ(),
                    count, 0.8, 0.6, 0.8, 0.01);
        }
    }

    public static void announceAssist(ServerPlayer player, MagicSchool school) {
        player.displayClientMessage(Component.translatable("hahueuh.message.spirit_assist",
                        Component.translatable(school.translationKey))
                .withStyle(ChatFormatting.AQUA), true);
    }
}
