package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.noiilive.hahueuh.network.ModNetworking;
import net.noiilive.hahueuh.network.ProtectionManageListPacket;

import java.util.ArrayList;
import java.util.List;

public final class ProtectionManagement {

    private ProtectionManagement() {}

    private static final java.util.Set<ResourceLocation> ACTIVE_ONLY = java.util.Set.of(
            Telepathy.PROTECTION_ID, Judgement.PROTECTION_ID,
            Usurpation.PROTECTION_ID, Instruction.PROTECTION_ID);

    public static List<ResourceLocation> listed(ServerPlayer player) {
        List<ResourceLocation> out = new ArrayList<>();
        for (ResourceLocation id : DivineProtections.held(player)) {
            if (ACTIVE_ONLY.contains(id)) continue;
            if (DivineProtections.get(id) != null) out.add(id);
        }
        return out;
    }

    public static void open(ServerPlayer player) {
        List<ResourceLocation> ids = listed(player);
        List<String> entries = new ArrayList<>(ids.size());
        List<Boolean> enabled = new ArrayList<>(ids.size());
        for (ResourceLocation id : ids) {
            entries.add(id.toString());
            enabled.add(!DivineProtections.isDisabled(player, id));
        }
        ModNetworking.sendToPlayer(player, new ProtectionManageListPacket(entries, enabled));
    }

    public static void toggle(ServerPlayer player, int index, boolean on) {
        List<ResourceLocation> ids = listed(player);
        if (index < 0 || index >= ids.size()) return;
        DivineProtections.setDisabled(player, ids.get(index), !on);
    }
}
