package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PhoenixReviveOpenPacket {
    private final int spawnX;
    private final int spawnY;
    private final int spawnZ;

    public PhoenixReviveOpenPacket(int spawnX, int spawnY, int spawnZ) {
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.spawnZ = spawnZ;
    }

    public PhoenixReviveOpenPacket(FriendlyByteBuf buf) {
        this.spawnX = buf.readVarInt();
        this.spawnY = buf.readVarInt();
        this.spawnZ = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(spawnX);
        buf.writeVarInt(spawnY);
        buf.writeVarInt(spawnZ);
    }

    public static void handle(PhoenixReviveOpenPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.PhoenixReviveScreen.open(
                        packet.spawnX, packet.spawnY, packet.spawnZ)));
        ctx.setPacketHandled(true);
    }
}
