package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.StatEntry;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class Instruction {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "instruction");

    private Instruction() {}

    public static boolean heldBy(Player player) {
        return DivineProtections.has(player, PROTECTION_ID);
    }

    public static double multiplier(ServerPlayer player, PlayerStat stat) {
        MinecraftServer server = player.getServer();
        if (server == null) return 1.0;
        ProtectionTimers.TutorGrant grant = ProtectionTimers.get(server).tutorGrant(player.getUUID());
        if (grant == null || grant.until() <= ProtectionTimers.now(server)) return 1.0;
        return Math.max(1.0, grant.byStat()[stat.ordinal()]);
    }

    public static void handleTutor(ServerPlayer tutor) {
        if (!DivineProtections.owns(tutor, PROTECTION_ID)) return;
        if (!ProtectionCooldowns.ready(tutor, HahUeuhAbilities.TUTORING_ABILITY)) return;
        MinecraftServer server = tutor.getServer();
        if (server == null) return;

        net.minecraft.world.entity.LivingEntity looked =
                DeathGod.lookingAt(tutor, ConfigDivineProtection.TUTORING_RANGE.get());
        if (!(looked instanceof ServerPlayer student) || student == tutor) {
            tutor.displayClientMessage(Component.translatable("hahueuh.message.tutoring_no_target")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        double ceiling = Math.max(1.0, ConfigDivineProtection.TUTORING_MAX_MULTIPLIER.get());
        int proficiencyMax = Math.max(1, ConfigPlayer.STAT_PROFICIENCY_MAX.getAsInt());
        double[] byStat = new double[PlayerStat.ORDERED.length];
        for (PlayerStat stat : PlayerStat.ORDERED) {
            StatEntry entry = StatBonuses.entry(tutor, stat);
            double ratio = Math.min(1.0, Math.max(0.0, entry.proficiency() / (double) proficiencyMax));
            byStat[stat.ordinal()] = 1.0 + ratio * (ceiling - 1.0);
        }

        int seconds = ConfigDivineProtection.TUTORING_DURATION_SECONDS.getAsInt();
        ProtectionTimers.get(server).setTutor(student.getUUID(),
                new ProtectionTimers.TutorGrant(ProtectionTimers.now(server) + seconds * 20L, byStat));
        ProtectionCooldowns.start(tutor, HahUeuhAbilities.TUTORING_ABILITY,
                ConfigDivineProtection.TUTORING_COOLDOWN_SECONDS.getAsInt());

        student.level().playSound(null, student, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 0.9f);
        tutor.displayClientMessage(Component.translatable("hahueuh.message.tutoring_given",
                student.getName(), seconds / 60).withStyle(ChatFormatting.AQUA), false);
        student.displayClientMessage(Component.translatable("hahueuh.message.tutoring_started",
                tutor.getName(), seconds / 60).withStyle(ChatFormatting.AQUA), false);
        for (PlayerStat stat : PlayerStat.ORDERED) {
            student.displayClientMessage(Component.translatable("hahueuh.message.tutoring_stat",
                    Component.translatable(stat.translationKey),
                    String.format("%.2f", byStat[stat.ordinal()])).withStyle(ChatFormatting.GRAY), false);
        }
    }

    public static void tick(MinecraftServer server) {
        Map<UUID, ProtectionTimers.TutorGrant> grants = ProtectionTimers.get(server).allTutor();
        if (grants.isEmpty()) return;
        long now = ProtectionTimers.now(server);
        Iterator<Map.Entry<UUID, ProtectionTimers.TutorGrant>> iterator = grants.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ProtectionTimers.TutorGrant> entry = iterator.next();
            if (entry.getValue().until() > now) continue;
            iterator.remove();
            ProtectionTimers.get(server).setDirty();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player != null) {
                player.displayClientMessage(Component.translatable("hahueuh.message.tutoring_ended")
                        .withStyle(ChatFormatting.GRAY), true);
            }
        }
    }
}
