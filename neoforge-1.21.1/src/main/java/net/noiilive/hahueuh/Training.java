package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class Training {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "training");

    private Training() {}

    public static boolean heldBy(Player player) {
        return DivineProtections.has(player, PROTECTION_ID);
    }

    public static double multiplier(ServerPlayer player, net.noiilive.hahueuh.network.PlayerStat stat) {
        double best = 1.0;
        if (heldBy(player)) best = Math.max(best, ConfigDivineProtection.TRAINING_MULTIPLIER.get());
        if (isImparting(player)) best = Math.max(best, ConfigDivineProtection.IMPART_MULTIPLIER.get());
        return Math.max(best, Instruction.multiplier(player, stat));
    }

    private static boolean isImparting(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return false;
        return ProtectionTimers.get(server).impartUntil(player.getUUID()) > ProtectionTimers.now(server);
    }

    public static void handleImpart(ServerPlayer player) {
        if (!heldBy(player)) return;
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.IMPART_KNOWLEDGE_ABILITY)) return;
        MinecraftServer server = player.getServer();
        if (server == null) return;

        net.minecraft.world.entity.LivingEntity looked =
                DeathGod.lookingAt(player, ConfigDivineProtection.IMPART_RANGE.get());
        if (!(looked instanceof ServerPlayer student) || student == player) {
            player.displayClientMessage(Component.translatable("hahueuh.message.impart_no_target")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (heldBy(student)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.impart_already_trained",
                    student.getName()).withStyle(ChatFormatting.RED), true);
            return;
        }

        int seconds = ConfigDivineProtection.IMPART_DURATION_SECONDS.getAsInt();
        ProtectionTimers.get(server).setImpart(student.getUUID(), ProtectionTimers.now(server) + seconds * 20L);
        ProtectionCooldowns.start(player, HahUeuhAbilities.IMPART_KNOWLEDGE_ABILITY,
                ConfigDivineProtection.IMPART_COOLDOWN_SECONDS.getAsInt());

        student.level().playSound(null, student, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.2f);
        player.displayClientMessage(Component.translatable("hahueuh.message.impart_given",
                student.getName(), seconds / 60).withStyle(ChatFormatting.AQUA), false);
        student.displayClientMessage(Component.translatable("hahueuh.message.impart_started", seconds / 60)
                .withStyle(ChatFormatting.AQUA), false);
    }

    public static void tick(MinecraftServer server) {
        Map<UUID, Long> impart = ProtectionTimers.get(server).allImpart();
        if (impart.isEmpty()) return;
        long now = ProtectionTimers.now(server);
        Iterator<Map.Entry<UUID, Long>> iterator = impart.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            if (entry.getValue() > now) continue;
            iterator.remove();
            ProtectionTimers.get(server).setDirty();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player != null) {
                player.displayClientMessage(Component.translatable("hahueuh.message.impart_ended")
                        .withStyle(ChatFormatting.GRAY), true);
            }
        }
    }
}
