package net.noiilive.hahueuh.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ProtectionManageListPacket {

    private final List<String> entries;
    private final List<Boolean> enabled;

    public ProtectionManageListPacket(List<String> entries, List<Boolean> enabled) {
        this.entries = entries;
        this.enabled = enabled;
    }

    public ProtectionManageListPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<String> readEntries = new ArrayList<>(size);
        List<Boolean> readEnabled = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            readEntries.add(buf.readUtf());
            readEnabled.add(buf.readBoolean());
        }
        this.entries = readEntries;
        this.enabled = readEnabled;
    }

    public List<String> entries() {
        return entries;
    }

    public List<Boolean> enabled() {
        return enabled;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            buf.writeUtf(entries.get(i));
            buf.writeBoolean(enabled.get(i));
        }
    }

    public static void handle(ProtectionManageListPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> net.noiilive.hahueuh.client.gui.ProtectionManageScreen.open(packet)));
        ctx.setPacketHandled(true);
    }
}
