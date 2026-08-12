package net.noiilive.hahueuh;

import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.noiilive.hahueuh.network.GateStatus;

public final class MagicGate {

    private MagicGate() {}

    public static boolean forcedOpen(IAttachmentHolder holder) {
        if (OdLagna.heldBy(holder)) return false;
        if (Sorcery.heldBy(holder)) return true;
        if (!(holder instanceof net.minecraft.world.entity.player.Player player)) return false;
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            if (DivineProtections.has(player, school.affinityProtectionId())) return true;
        }
        return false;
    }

    public static GateStatus statusOf(IAttachmentHolder holder) {
        if (OdLagna.heldBy(holder)) return GateStatus.DEFECTIVE;
        if (forcedOpen(holder)) return GateStatus.OPEN;
        return holder.getData(ModAttachments.PLAYER_GATE_STATUS.get());
    }

    public static int baseOutput(IAttachmentHolder holder) {
        if (OdLagna.heldBy(holder)) return 1;
        if (Sorcery.heldBy(holder)) return ConfigMagic.GATE_OUTPUT_MAX.getAsInt();
        return Math.max(1, holder.getData(ModAttachments.PLAYER_GATE_OUTPUT.get()));
    }

    public static int baseEfficiency(IAttachmentHolder holder) {
        if (OdLagna.heldBy(holder)) return 1;
        if (Sorcery.heldBy(holder)) return ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt();
        return Math.max(1, holder.getData(ModAttachments.PLAYER_GATE_EFFICIENCY.get()));
    }
}
