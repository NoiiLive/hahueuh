package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.ProtectionManagement;

import java.util.function.Supplier;

public class ProtectionManageTogglePacket {

    private final int index;
    private final boolean enabled;

    public ProtectionManageTogglePacket(int index, boolean enabled) {
        this.index = index;
        this.enabled = enabled;
    }

    public ProtectionManageTogglePacket(FriendlyByteBuf buf) {
        this.index = buf.readVarInt();
        this.enabled = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(index);
        buf.writeBoolean(enabled);
    }

    public static void handle(ProtectionManageTogglePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) ProtectionManagement.toggle(sender, packet.index, packet.enabled);
        });
        ctx.setPacketHandled(true);
    }
}
