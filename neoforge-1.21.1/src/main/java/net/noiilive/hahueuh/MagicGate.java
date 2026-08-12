package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.noiilive.hahueuh.network.GateDefectiveVariant;
import net.noiilive.hahueuh.network.GateStatus;

public final class MagicGate {

    private MagicGate() {}

    public static GateStatus statusOf(IAttachmentHolder holder) {
        return holder.getData(ModAttachments.PLAYER_GATE_STATUS.get());
    }

    public static int baseOutput(IAttachmentHolder holder) {
        return Math.max(1, holder.getData(ModAttachments.PLAYER_GATE_OUTPUT.get()));
    }

    public static int baseEfficiency(IAttachmentHolder holder) {
        return Math.max(1, holder.getData(ModAttachments.PLAYER_GATE_EFFICIENCY.get()));
    }

    public static void openFor(ServerPlayer player) {
        if (OdLagna.heldBy(player)) return;
        player.setData(ModAttachments.PLAYER_GATE_STATUS.get(), GateStatus.OPEN);
        player.setData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get(), -1);
    }

    public static void perfectFor(ServerPlayer player) {
        openFor(player);
        GateStrain.setStrain(player, 0);
        player.setData(ModAttachments.PLAYER_GATE_OUTPUT.get(), ConfigMagic.GATE_OUTPUT_MAX.getAsInt());
        player.setData(ModAttachments.PLAYER_GATE_EFFICIENCY.get(), ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt());
    }

    public static void crippleFor(ServerPlayer player) {
        player.setData(ModAttachments.PLAYER_GATE_STATUS.get(), GateStatus.DEFECTIVE);
        player.setData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get(),
                GateDefectiveVariant.NO_RELEASE.ordinal());
        player.setData(ModAttachments.PLAYER_GATE_OUTPUT.get(), 1);
        player.setData(ModAttachments.PLAYER_GATE_EFFICIENCY.get(), 1);
    }
}
