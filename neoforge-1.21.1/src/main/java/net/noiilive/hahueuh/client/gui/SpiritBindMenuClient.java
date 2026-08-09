package net.noiilive.hahueuh.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.noiilive.hahueuh.network.SpiritBindMenuPayload;

import java.util.ArrayList;
import java.util.List;

/** Opens the bind screen from the server's list. Client-only entry point. */
public final class SpiritBindMenuClient {

    private SpiritBindMenuClient() {
    }

    public static void open(SpiritBindMenuPayload payload) {
        List<Component> entries = new ArrayList<>();
        for (String entry : payload.entries()) {
            entries.add(Component.literal(entry));
        }
        // The container screen opens itself when the server sends the menu, so this only has to hand
        // over what may be bound -- opening a second screen here would immediately close it.
        SpiritBindContainerScreen.setEntries(entries);
    }
}
