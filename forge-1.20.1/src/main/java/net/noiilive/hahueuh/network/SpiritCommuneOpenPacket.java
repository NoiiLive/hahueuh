package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.noiilive.hahueuh.HahUeuh;
import net.noiilive.hahueuh.magic.SpellRegistry;
import net.noiilive.hahueuh.magic.Spells;

import java.util.function.Supplier;

public class SpiritCommuneOpenPacket {

    public SpiritCommuneOpenPacket() {
    }

    public SpiritCommuneOpenPacket(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(SpiritCommuneOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender == null) return;
            SpellRegistry.get(Spells.SPIRIT_COMMUNE)
                    .ifPresent(spell -> HahUeuh.SPELL_CASTING.tryStart(sender, spell));
        });
        ctx.setPacketHandled(true);
    }
}
