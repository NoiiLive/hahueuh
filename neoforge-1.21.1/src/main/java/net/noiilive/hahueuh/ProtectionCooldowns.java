package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.noiilive.hahueuh.network.AbilityCooldownPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ProtectionCooldowns {

    private ProtectionCooldowns() {}

    public static boolean ready(ServerPlayer player, ResourceLocation abilityId) {
        if (PlayerExemptions.skipsCooldowns(player)) return true;
        int remaining = remainingTicks(player.getServer(), player.getUUID(), abilityId);
        if (remaining <= 0) return true;
        player.displayClientMessage(Component.translatable("hahueuh.message.protection_ability_cooldown",
                (int) Math.ceil(remaining / 20.0)).withStyle(ChatFormatting.RED), true);
        return false;
    }

    public static void start(ServerPlayer player, ResourceLocation abilityId, int seconds) {
        MinecraftServer server = player.getServer();
        if (server == null || PlayerExemptions.skipsCooldowns(player) || seconds <= 0) return;
        int ticks = seconds * 20;
        ProtectionTimers.get(server).setCooldown(abilityId, player.getUUID(),
                ProtectionTimers.now(server) + ticks);
        PacketDistributor.sendToPlayer(player, new AbilityCooldownPayload(abilityId, ticks));
    }

    public static void clearFor(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        ProtectionTimers timers = ProtectionTimers.get(server);
        java.util.List<ResourceLocation> had = new java.util.ArrayList<>();
        for (ResourceLocation abilityId : timers.allCooldowns().keySet()) {
            if (remainingTicks(server, player.getUUID(), abilityId) > 0) had.add(abilityId);
        }
        timers.clearFor(player.getUUID());
        for (ResourceLocation abilityId : had) {
            PacketDistributor.sendToPlayer(player, new AbilityCooldownPayload(abilityId, 0));
        }
    }

    private static int remainingTicks(MinecraftServer server, UUID uuid, ResourceLocation abilityId) {
        if (server == null) return 0;
        long remaining = ProtectionTimers.get(server).cooldownUntil(abilityId, uuid) - ProtectionTimers.now(server);
        return remaining <= 0 ? 0 : (int) Math.min(Integer.MAX_VALUE, remaining);
    }

    public static Map<UUID, Integer> captureCooldownRemaining(MinecraftServer server, ResourceLocation abilityId) {
        Map<UUID, Integer> result = new HashMap<>();
        if (server == null) return result;
        Map<UUID, Long> byPlayer = ProtectionTimers.get(server).allCooldowns().get(abilityId);
        if (byPlayer == null) return result;
        long now = ProtectionTimers.now(server);
        byPlayer.forEach((uuid, until) -> {
            long remaining = until - now;
            if (remaining > 0) result.put(uuid, (int) Math.min(Integer.MAX_VALUE, remaining));
        });
        return result;
    }

    public static void resend(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        for (ResourceLocation abilityId : ProtectionTimers.get(server).allCooldowns().keySet()) {
            int remaining = remainingTicks(server, player.getUUID(), abilityId);
            if (remaining > 0) {
                PacketDistributor.sendToPlayer(player, new AbilityCooldownPayload(abilityId, remaining));
            }
        }
    }
}
