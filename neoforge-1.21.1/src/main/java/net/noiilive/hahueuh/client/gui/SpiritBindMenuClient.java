package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.noiilive.hahueuh.network.SpiritBindMenuPayload;

import java.util.ArrayList;
import java.util.List;

public final class SpiritBindMenuClient {

    private SpiritBindMenuClient() {
    }

    public static void open(SpiritBindMenuPayload payload) {
        List<Component> entries = new ArrayList<>();
        for (String entry : payload.entries()) {
            entries.add(Component.literal(entry));
        }
        SpiritBindContainerScreen.setEntries(entries);
        SpiritBindContainerScreen.setStats(payload.stats());
    }
}
