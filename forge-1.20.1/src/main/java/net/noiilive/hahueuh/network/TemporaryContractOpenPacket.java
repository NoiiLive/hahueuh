package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;


import java.util.function.Supplier;

public class TemporaryContractOpenPacket {

    public TemporaryContractOpenPacket() {
    }

    public TemporaryContractOpenPacket(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(TemporaryContractOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) net.noiilive.hahueuh.magic.SpellRegistry.get(net.noiilive.hahueuh.magic.Spells.TEMPORARY_CONTRACT).ifPresent(spell -> net.noiilive.hahueuh.HahUeuh.SPELL_CASTING.tryStart(sender, spell));
        });
        ctx.setPacketHandled(true);
    }
}
