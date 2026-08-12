package net.noiilive.hahueuh;

import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.network.GateStatus;

public final class MagicGate {

    private MagicGate() {}

    public static boolean forcedOpen(PlayerData data) {
        if (OdLagna.heldBy(data)) return false;
        if (Sorcery.heldBy(data)) return true;
        if (data == null) return false;
        java.util.List<net.minecraft.resources.ResourceLocation> held =
                DivineProtections.heldIn(data.getDivineProtections());
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            if (held.contains(school.affinityProtectionId())) return true;
        }
        return false;
    }

    public static GateStatus statusOf(PlayerData data) {
        if (OdLagna.heldBy(data)) return GateStatus.DEFECTIVE;
        if (forcedOpen(data)) return GateStatus.OPEN;
        return data.getGateStatus();
    }

    public static int baseOutput(PlayerData data) {
        if (OdLagna.heldBy(data)) return 1;
        if (Sorcery.heldBy(data)) return ConfigMagic.GATE_OUTPUT_MAX.get();
        return Math.max(1, data.getGateOutput());
    }

    public static int baseEfficiency(PlayerData data) {
        if (OdLagna.heldBy(data)) return 1;
        if (Sorcery.heldBy(data)) return ConfigMagic.GATE_EFFICIENCY_MAX.get();
        return Math.max(1, data.getGateEfficiency());
    }
}
