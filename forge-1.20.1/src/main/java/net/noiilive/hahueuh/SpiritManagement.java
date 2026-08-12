package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SpiritManagement {

    public record Entry(SpiritRecord record, NamedSpirit named) {

        public boolean isNamed() {
            return named != null;
        }

        public Component displayName() {
            return named != null ? Component.translatable(named.translationKey) : record.displayName();
        }
    }

    private static final Map<UUID, List<Entry>> OFFERED = new ConcurrentHashMap<>();

    private SpiritManagement() {}

    public static List<Entry> manageable(ServerPlayer player) {
        List<Entry> entries = new ArrayList<>();
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (SpiritArts.holdsNamed(player, spirit)) entries.add(new Entry(null, spirit));
        }
        for (SpiritRecord record : SpiritData.roster(player)) entries.add(new Entry(record, null));
        return entries;
    }

    public static void remember(ServerPlayer player, List<Entry> entries) {
        OFFERED.put(player.getUUID(), entries);
    }

    public static void forget(ServerPlayer player) {
        OFFERED.remove(player.getUUID());
    }

    private static Entry offered(ServerPlayer player, int index) {
        List<Entry> entries = OFFERED.get(player.getUUID());
        if (entries == null || index < 0 || index >= entries.size()) return null;
        return entries.get(index);
    }

    public static void rename(ServerPlayer player, int index, String name) {
        Entry entry = offered(player, index);
        if (entry == null || entry.isNamed()) return;

        SpiritRecord live = SpiritRoster.find(SpiritData.roster(player), entry.record().id());
        if (live == null) return;

        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() > 32) trimmed = trimmed.substring(0, 32);

        if (!trimmed.isEmpty() && nameTaken(player, live.id(), trimmed)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.spirit_name_taken")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        SpiritData.update(player, live.withName(trimmed));
        SpiritManagementFlow.open(player);
    }

    public static void sever(ServerPlayer player, int index) {
        Entry entry = offered(player, index);
        if (entry == null) return;
        MinecraftServer server = player.getServer();
        if (server == null) return;

        Component name = entry.displayName();
        if (entry.isNamed()) {
            NamedSpirit spirit = entry.named();
            int mask = net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits();
            if (!SpiritContracts.hasNamed(mask, spirit)) return;
            net.noiilive.hahueuh.capability.PlayerData.get(player)
                    .setNamedSpirits(SpiritContracts.withNamed(mask, spirit, false));
            net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
            SpiritAbilityLocks.clear(player, spirit);
            SpiritRevocations.get(server).clearOwner(spirit, player.getUUID());
            SpiritSummons.onNamedReleased(server, player.getUUID(), spirit);
        } else {
            List<SpiritRecord> roster = new ArrayList<>(SpiritData.roster(player));
            SpiritRecord live = SpiritRoster.find(roster, entry.record().id());
            if (live == null) return;
            if (live.anchored()) SpiritAnchor.clearBound(player, live.id());
            roster.removeIf(record -> record.id().equals(live.id()));
            SpiritData.setRoster(player, roster);
        }

        player.displayClientMessage(Component.translatable("hahueuh.message.spirit_contract_severed", name)
                .withStyle(ChatFormatting.GRAY), true);
        SpiritManagementFlow.open(player);
    }

    public static void toggleAbility(ServerPlayer player, int namedOrdinal, int abilityIndex, boolean enabled) {
        NamedSpirit[] values = NamedSpirit.values();
        if (namedOrdinal < 0 || namedOrdinal >= values.length) return;
        NamedSpirit spirit = values[namedOrdinal];
        if (!SpiritArts.holdsNamed(player, spirit)) return;

        List<MobSpells.Entry> catalogue = MobSpells.catalogueFor(spirit);
        boolean known = false;
        for (MobSpells.Entry entry : catalogue) {
            if (MobSpells.catalogueIndex(entry.id()) == abilityIndex) {
                known = true;
                break;
            }
        }
        if (!known) return;

        SpiritAbilityLocks.setLocked(player, spirit, abilityIndex, !enabled);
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
}
