package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.SpiritManagement;

import java.util.function.Supplier;

public class SpiritManageTogglePacket {

    private final int namedOrdinal;
    private final int abilityIndex;
    private final boolean enabled;

    public SpiritManageTogglePacket(int namedOrdinal, int abilityIndex, boolean enabled) {
        this.namedOrdinal = namedOrdinal;
        this.abilityIndex = abilityIndex;
        this.enabled = enabled;
    }

    public SpiritManageTogglePacket(FriendlyByteBuf buf) {
        this.namedOrdinal = buf.readVarInt();
        this.abilityIndex = buf.readVarInt();
        this.enabled = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(namedOrdinal);
        buf.writeVarInt(abilityIndex);
        buf.writeBoolean(enabled);
    }

    public static void handle(SpiritManageTogglePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) {
                SpiritManagement.toggleAbility(sender, packet.namedOrdinal, packet.abilityIndex, packet.enabled);
            }
        });
        ctx.setPacketHandled(true);
    }
}
