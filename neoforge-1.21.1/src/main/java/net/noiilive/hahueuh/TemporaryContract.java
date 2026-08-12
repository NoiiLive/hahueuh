package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public final class TemporaryContract {

    private TemporaryContract() {}

    public static int rollCount(ServerPlayer player) {
        int min = ConfigSpirit.TEMP_CONTRACT_ROLLS_MIN.getAsInt();
        int max = Math.max(min, ConfigSpirit.TEMP_CONTRACT_ROLLS_MAX.getAsInt());
        double ratio = SpiritCommune.affinityRatio(player);
        return Math.max(1, (int) Math.round(min + (max - min) * ratio));
    }

    public static double successChance(ServerPlayer player) {
        double chance = SpiritCommune.baseChance(SpiritCommune.affinityRatio(player))
                * SpiritCommune.chunkModifier(player);
        return Math.max(0.0, chance + ConfigSpirit.TEMP_CONTRACT_BONUS_CHANCE.get());
    }

    public static void attempt(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        int rolls = rollCount(player);
        double chance = successChance(player);
        long expiresAt = server.overworld().getGameTime()
                + (long) ConfigSpirit.TEMP_CONTRACT_DURATION_MINUTES.getAsInt() * 60L * 20L;

        List<TempSpirits.Temp> granted = new ArrayList<>();
        for (int i = 0; i < rolls; i++) {
            if (player.getRandom().nextDouble() * 100.0 >= chance) continue;
            SpiritRank rank = SpiritCommune.rollRank(player);
            MagicSchool school = SpiritCommune.rollSchool(player);
            String name = SpiritNames.generate(rank, player.getRandom());
            granted.add(new TempSpirits.Temp(school, rank, name, SpiritMana.poolFor(rank), expiresAt));
        }

        if (granted.isEmpty()) {
            player.displayClientMessage(Component.translatable("hahueuh.message.temporary_contract_failed")
                    .withStyle(ChatFormatting.DARK_GRAY), true);
            return;
        }

        TempSpirits.add(player, granted);

        if (player.level() instanceof ServerLevel level) {
            for (TempSpirits.Temp temp : granted) {
                level.sendParticles(ModParticles.get(temp.rank(), temp.school()),
                        player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.9, 0.8, 0.9, 0.02);
            }
        }

        int minutes = ConfigSpirit.TEMP_CONTRACT_DURATION_MINUTES.getAsInt();
        player.displayClientMessage(Component.translatable("hahueuh.message.temporary_contract_bound",
                        granted.size(), minutes).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        for (TempSpirits.Temp temp : granted) {
            player.displayClientMessage(Component.translatable("hahueuh.message.temporary_contract_entry",
                            temp.displayName()).withStyle(ChatFormatting.GRAY), false);
        }
    }
}
