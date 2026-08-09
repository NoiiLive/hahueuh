package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Renaming a contracted spirit.
 *
 * <p>Same trust model as binding: the server publishes the list, the client returns an INDEX into
 * it plus the new text. The client never names which spirit it means, so it cannot rename one the
 * player does not hold.
 */
public final class SpiritRenaming {

    /** Only graded spirits can be renamed; a named spirit already has a name of its own. */
    private static final Map<UUID, List<SpiritRecord>> OFFERED = new ConcurrentHashMap<>();

    private SpiritRenaming() {
    }

    public static List<SpiritRecord> renameable(ServerPlayer player) {
        return new ArrayList<>(SpiritData.roster(player));
    }

    public static void remember(ServerPlayer player, List<SpiritRecord> options) {
        OFFERED.put(player.getUUID(), options);
    }

    /** An empty name clears back to the generic "Lesser Water" form. */
    public static void apply(ServerPlayer player, int index, String name) {
        List<SpiritRecord> offered = OFFERED.get(player.getUUID());
        if (offered == null || index < 0 || index >= offered.size()) return;

        SpiritRecord chosen = offered.get(index);
        SpiritRecord live = SpiritRoster.find(SpiritData.roster(player), chosen.id());
        if (live == null) return;

        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() > 32) trimmed = trimmed.substring(0, 32);

        // Names must be unique, or the unanchor command and the anchor tooltips become ambiguous.
        // Clearing to the empty default is exempt: several spirits sharing "Lesser Yin Spirit" is
        // normal, and that generic form is not a chosen name.
        if (!trimmed.isEmpty() && nameTaken(player, live.id(), trimmed)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.message.spirit_name_taken")
                    .withStyle(net.minecraft.ChatFormatting.RED), true);
            return;
        }
        SpiritData.update(player, live.withName(trimmed));
        OFFERED.remove(player.getUUID());
    }

    private static boolean nameTaken(ServerPlayer player, UUID self, String wanted) {
        for (SpiritRecord record : SpiritData.roster(player)) {
            if (record.id().equals(self) || record.name().isEmpty()) continue;
            if (record.name().equalsIgnoreCase(wanted)) return true;
        }
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (spirit.translationKey.equalsIgnoreCase(wanted)) return true;
        }
        return false;
    }

    public static void forget(ServerPlayer player) {
        OFFERED.remove(player.getUUID());
    }
}
