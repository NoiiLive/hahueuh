package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** S2C: a spirit answered and wants a contract. */
public class SpiritOfferPacket {

    private final String spiritName;
    private final int school;
    private final int rank;

    public SpiritOfferPacket(String spiritName, int school, int rank) {
        this.spiritName = spiritName;
        this.school = school;
        this.rank = rank;
    }

    public SpiritOfferPacket(FriendlyByteBuf buf) {
        this.spiritName = buf.readUtf();
        this.school = buf.readVarInt();
        this.rank = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(spiritName);
        buf.writeVarInt(school);
        buf.writeVarInt(rank);
    }

    public static void handle(SpiritOfferPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.SpiritOfferScreen.open(packet.spiritName, packet.school, packet.rank)));
        ctx.setPacketHandled(true);
    }
}
