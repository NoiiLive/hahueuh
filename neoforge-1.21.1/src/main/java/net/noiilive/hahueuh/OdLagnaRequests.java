package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.List;

public final class OdLagnaRequests {

    public static final int MODE_REQUEST = 0;
    public static final int MODE_REMOVE = 1;

    private OdLagnaRequests() {}

    public static boolean requestBlocked(ResourceLocation id) {
        if (OdLagna.PROTECTION_ID.equals(id)) return true;
        String key = id.toString();
        for (String listed : ConfigDivineProtection.OD_LAGNA_REQUEST_BLOCKED.get()) {
            if (key.equals(listed)) return true;
        }
        return false;
    }

    public static List<ResourceLocation> requestable(ServerPlayer player) {
        List<ResourceLocation> out = new ArrayList<>();
        MinecraftServer server = player.getServer();
        for (DivineProtections.DivineProtection protection : DivineProtections.all()) {
            ResourceLocation id = protection.id();
            if (requestBlocked(id) || DivineProtections.owns(player, id)) continue;
            if (protection.unique() && server != null) {
                java.util.UUID owner = DivineProtectionOwners.get(server).ownerOf(id);
                if (owner != null && !owner.equals(player.getUUID())) continue;
            }
            out.add(id);
        }
        return out;
    }

    public static List<ResourceLocation> removable(ServerPlayer player) {
        List<ResourceLocation> out = new ArrayList<>();
        for (ResourceLocation id : DivineProtections.held(player)) {
            if (OdLagna.PROTECTION_ID.equals(id)) continue;
            if (DivineProtections.get(id) != null) out.add(id);
        }
        return out;
    }

    public static void openRequest(ServerPlayer player) {
        if (!OdLagna.heldBy(player)) return;
        if (!ConfigDivineProtection.OD_LAGNA_CAN_REQUEST.get()) {
            player.displayClientMessage(Component.translatable("hahueuh.message.od_lagna_request_disabled")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.REQUEST_PROTECTION_ABILITY)) return;
        send(player, MODE_REQUEST, requestable(player));
    }

    public static void openRemove(ServerPlayer player) {
        if (!OdLagna.heldBy(player)) return;
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.REMOVE_PROTECTION_ABILITY)) return;
        send(player, MODE_REMOVE, removable(player));
    }

    public static void choose(ServerPlayer player, int mode, int index) {
        if (!OdLagna.heldBy(player)) return;
        if (mode == MODE_REQUEST) resolveRequest(player, index);
        else resolveRemove(player, index);
    }

    private static void resolveRequest(ServerPlayer player, int index) {
        if (!ConfigDivineProtection.OD_LAGNA_CAN_REQUEST.get()) return;
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.REQUEST_PROTECTION_ABILITY)) return;
        List<ResourceLocation> ids = requestable(player);
        if (index < 0 || index >= ids.size()) return;
        ResourceLocation id = ids.get(index);
        DivineProtections.DivineProtection protection = DivineProtections.get(id);
        if (protection == null) return;

        ProtectionCooldowns.start(player, HahUeuhAbilities.REQUEST_PROTECTION_ABILITY,
                ConfigDivineProtection.OD_LAGNA_REQUEST_COOLDOWN_MINUTES.getAsInt() * 60);

        boolean accepted = player.getRandom().nextDouble() * 100.0
                < ConfigDivineProtection.OD_LAGNA_REQUEST_CHANCE.get();
        if (!accepted || !DivineProtections.grant(player, id)) {
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 0.7f, 0.7f);
            player.displayClientMessage(Component.translatable("hahueuh.message.od_lagna_request_refused",
                    protection.displayName()).withStyle(ChatFormatting.RED), false);
            return;
        }
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, 1.4f);
        player.displayClientMessage(Component.translatable("hahueuh.message.od_lagna_request_granted",
                protection.displayName()).withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }

    private static void resolveRemove(ServerPlayer player, int index) {
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.REMOVE_PROTECTION_ABILITY)) return;
        List<ResourceLocation> ids = removable(player);
        if (index < 0 || index >= ids.size()) return;
        ResourceLocation id = ids.get(index);
        DivineProtections.DivineProtection protection = DivineProtections.get(id);
        if (protection == null) return;
        if (!DivineProtections.revoke(player, id)) return;

        ProtectionCooldowns.start(player, HahUeuhAbilities.REMOVE_PROTECTION_ABILITY,
                ConfigDivineProtection.OD_LAGNA_REMOVE_COOLDOWN_MINUTES.getAsInt() * 60);
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 0.8f, 1.0f);
        player.displayClientMessage(Component.translatable("hahueuh.message.od_lagna_removed",
                protection.displayName()).withStyle(ChatFormatting.GRAY), false);
    }

    private static void send(ServerPlayer player, int mode, List<ResourceLocation> ids) {
        List<String> entries = new ArrayList<>(ids.size());
        for (ResourceLocation id : ids) entries.add(id.toString());
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new net.noiilive.hahueuh.network.OdLagnaListPayload(mode, entries));
    }
}
