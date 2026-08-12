package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class TempSpirits {

    private static final String KEY = "Temporary";

    private TempSpirits() {}

    public record Temp(MagicSchool school, SpiritRank rank, String name, int mana, long expiresAtTick) {

        public int capacity() {
            return SpiritMana.poolFor(rank);
        }

        public int output() {
            return SpiritMana.gateShare(rank, ConfigMagic.GATE_OUTPUT_MAX.get());
        }

        public int efficiency() {
            return SpiritMana.gateShare(rank, ConfigMagic.GATE_EFFICIENCY_MAX.get());
        }

        public Temp withMana(int value) {
            return new Temp(school, rank, name, Math.max(0, Math.min(value, capacity())), expiresAtTick);
        }

        public Component displayName() {
            return name.isEmpty() ? SpiritContracts.elementalName(school, rank) : Component.literal(name);
        }

        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putString("School", school.id);
            tag.putString("Rank", rank.id);
            tag.putString("Name", name);
            tag.putInt("Mana", mana);
            tag.putLong("Expires", expiresAtTick);
            return tag;
        }

        public static Temp load(CompoundTag tag) {
            MagicSchool school = MagicSchool.byId(tag.getString("School"));
            SpiritRank rank = SpiritRank.byId(tag.getString("Rank"));
            if (school == null || rank == null) return null;
            return new Temp(school, rank, tag.getString("Name"), tag.getInt("Mana"), tag.getLong("Expires"));
        }
    }

    private static long now(Player player) {
        MinecraftServer server = player.level().getServer();
        return server == null ? player.level().getGameTime() : server.overworld().getGameTime();
    }

    public static List<Temp> all(Player player) {
        CompoundTag tag = net.noiilive.hahueuh.capability.PlayerData.get(player).getTempSpirits();
        ListTag list = tag.getList(KEY, Tag.TAG_COMPOUND);
        List<Temp> out = new ArrayList<>(list.size());
        long tick = now(player);
        for (int i = 0; i < list.size(); i++) {
            Temp temp = Temp.load(list.getCompound(i));
            if (temp != null && temp.expiresAtTick() > tick) out.add(temp);
        }
        return out;
    }

    public static void set(Player player, List<Temp> temps) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (Temp temp : temps) list.add(temp.save());
        tag.put(KEY, list);
        net.noiilive.hahueuh.capability.PlayerData.get(player).setTempSpirits(tag);
    }

    public static void add(Player player, List<Temp> granted) {
        List<Temp> current = all(player);
        current.addAll(granted);
        set(player, current);
    }

    public static void clear(Player player) {
        set(player, List.of());
    }

    public static int capacity(Player player, MagicSchool school) {
        int total = 0;
        for (Temp temp : all(player)) {
            if (temp.school() == school) total += temp.capacity();
        }
        return total;
    }

    public static int current(Player player, MagicSchool school) {
        int total = 0;
        for (Temp temp : all(player)) {
            if (temp.school() == school) total += Math.min(temp.mana(), temp.capacity());
        }
        return total;
    }

    public static int count(Player player, MagicSchool school) {
        int count = 0;
        for (Temp temp : all(player)) {
            if (temp.school() == school) count++;
        }
        return count;
    }

    public static int gateTotal(Player player, MagicSchool school, boolean output) {
        int total = 0;
        for (Temp temp : all(player)) {
            if (temp.school() != school) continue;
            total += output ? temp.output() : temp.efficiency();
        }
        return total;
    }

    public static int bestSpellCap(Player player, MagicSchool school) {
        int best = 0;
        for (Temp temp : all(player)) {
            if (temp.school() != school) continue;
            best = Math.max(best, SpiritMana.spellCapFor(temp.rank()));
        }
        return best;
    }

    public static int drain(Player player, MagicSchool school, int amount) {
        if (amount <= 0) return 0;
        List<Temp> temps = all(player);
        int remaining = amount;
        boolean changed = false;
        for (int i = 0; i < temps.size() && remaining > 0; i++) {
            Temp temp = temps.get(i);
            if (temp.school() != school) continue;
            int have = Math.min(temp.mana(), temp.capacity());
            if (have <= 0) continue;
            int taken = Math.min(have, remaining);
            temps.set(i, temp.withMana(have - taken));
            remaining -= taken;
            changed = true;
        }
        if (changed) set(player, temps);
        return amount - remaining;
    }

    private static int rawCount(Player player) {
        return net.noiilive.hahueuh.capability.PlayerData.get(player).getTempSpirits().getList(KEY, Tag.TAG_COMPOUND).size();
    }

    public static boolean hasSchoolIn(CompoundTag tag, MagicSchool school) {
        ListTag list = tag.getList(KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            Temp temp = Temp.load(list.getCompound(i));
            if (temp != null && temp.school() == school) return true;
        }
        return false;
    }

    public static void pruneExpired(Player player) {
        List<Temp> live = all(player);
        if (live.size() != rawCount(player)) set(player, live);
    }

    public static void regenTick(Player player) {
        List<Temp> temps = all(player);
        if (temps.isEmpty()) return;
        double percent = ConfigMagic.MANA_CHARGE_PERCENT_PER_SECOND.get() / 100.0;
        net.minecraft.world.level.chunk.LevelChunk chunk = player.level().getChunkAt(player.blockPosition());
        boolean changed = false;
        for (int i = 0; i < temps.size(); i++) {
            Temp temp = temps.get(i);
            int capacity = temp.capacity();
            int have = Math.min(temp.mana(), capacity);
            if (have >= capacity) continue;
            int wanted = Math.min(Math.max(1, (int) Math.round(capacity * percent)), capacity - have);
            int gain = ChunkManaData.drain(chunk, wanted);
            if (gain <= 0) continue;
            temps.set(i, temp.withMana(have + gain));
            changed = true;
        }
        if (changed) set(player, temps);
    }

    public static void tick(MinecraftServer server) {
        long tick = server.overworld().getGameTime();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CompoundTag tag = net.noiilive.hahueuh.capability.PlayerData.get(player).getTempSpirits();
            ListTag list = tag.getList(KEY, Tag.TAG_COMPOUND);
            if (list.isEmpty()) continue;

            List<Temp> alive = new ArrayList<>(list.size());
            List<Component> expired = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                Temp temp = Temp.load(list.getCompound(i));
                if (temp == null) continue;
                if (temp.expiresAtTick() > tick) {
                    alive.add(temp);
                } else {
                    expired.add(temp.displayName());
                }
            }
            if (expired.isEmpty()) continue;

            set(player, alive);
            for (Component name : expired) {
                player.displayClientMessage(Component.translatable(
                        "hahueuh.message.temporary_contract_expired", name)
                        .withStyle(ChatFormatting.GRAY), true);
            }
        }
    }
}
