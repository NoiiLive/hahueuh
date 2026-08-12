package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.noiilive.hahueuh.network.SpiritBindMenuPacket;

import java.util.ArrayList;
import java.util.List;

public final class SpiritBindMenuClient {

    private SpiritBindMenuClient() {
    }

    public static void open(SpiritBindMenuPacket packet) {
        List<Component> entries = new ArrayList<>();
        for (String entry : packet.entries()) {
            entries.add(Component.literal(entry));
        }
        SpiritBindContainerScreen.setEntries(entries);
        SpiritBindContainerScreen.setStats(packet.stats());
    }
}
