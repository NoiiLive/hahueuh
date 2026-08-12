package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.network.GateDefectiveVariant;
import net.noiilive.hahueuh.network.GateStatus;

public final class MagicGate {

    private MagicGate() {}

    public static GateStatus statusOf(PlayerData data) {
        return data == null ? GateStatus.OPEN : data.getGateStatus();
    }

    public static int baseOutput(PlayerData data) {
        return data == null ? 1 : Math.max(1, data.getGateOutput());
    }

    public static int baseEfficiency(PlayerData data) {
        return data == null ? 1 : Math.max(1, data.getGateEfficiency());
    }

    public static void openFor(ServerPlayer player) {
        PlayerData data = PlayerData.get(player);
        if (OdLagna.heldBy(data)) return;
        data.setGateStatus(GateStatus.OPEN);
        data.setGateDefectiveVariant(-1);
        net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
    }

    public static void perfectFor(ServerPlayer player) {
        openFor(player);
        GateStrain.setStrain(player, 0);
        PlayerData data = PlayerData.get(player);
        data.setGateOutput(ConfigMagic.GATE_OUTPUT_MAX.get());
        data.setGateEfficiency(ConfigMagic.GATE_EFFICIENCY_MAX.get());
        net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
    }

    public static void crippleFor(ServerPlayer player) {
        PlayerData data = PlayerData.get(player);
        data.setGateStatus(GateStatus.DEFECTIVE);
        data.setGateDefectiveVariant(GateDefectiveVariant.NO_RELEASE.ordinal());
        data.setGateOutput(1);
        data.setGateEfficiency(1);
        net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
    }
}
