package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;

public final class SpiritAnchor {

    private static final String TAG = "HahUeuhSpirit";
    private static final String SIPHON_KEY = "Siphon";

    private SpiritAnchor() {
    }

    public static boolean isValidAnchorItem(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.GLINTSTONE.get());
    }

    private static String existingSiphon(ItemStack stack) {
        net.minecraft.world.item.component.CustomData custom =
                stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (custom == null) return null;
        CompoundTag tag = custom.copyTag().getCompound(TAG);
        return tag.contains(SIPHON_KEY) ? tag.getString(SIPHON_KEY) : null;
    }

    public static PuckSiphon readSiphon(ItemStack stack) {
        String stored = existingSiphon(stack);
        return stored == null ? PuckSiphon.PLAYER : PuckSiphon.byId(stored);
    }

    public static void writeSiphon(ItemStack stack, PuckSiphon mode) {
        if (stack.isEmpty()) return;
        net.minecraft.world.item.component.CustomData existing =
                stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.EMPTY);
        CompoundTag root = existing.copyTag();
        CompoundTag tag = root.getCompound(TAG);
        tag.putString(SIPHON_KEY, mode.id);
        root.put(TAG, tag);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.of(root));
    }

    public static SpiritAnchorData read(ItemStack stack) {
        if (stack.isEmpty()) return null;
        net.minecraft.world.item.component.CustomData custom =
                stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (custom == null) return null;
        CompoundTag tag = custom.copyTag().getCompound(TAG);
        if (tag.isEmpty()) return null;
        int mana = tag.getInt("Mana");
        int level = tag.getInt("Level");
        int exp = tag.getInt("Exp");
        boolean renamed = tag.getBoolean("Renamed");
        java.util.UUID spiritId = tag.hasUUID("SpiritId") ? tag.getUUID("SpiritId") : null;
        java.util.UUID owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        String label = tag.getString("Label");
        if (tag.contains("Named")) {
            NamedSpirit named = NamedSpirit.byId(tag.getString("Named"));
            return named == null ? null
                    : new SpiritAnchorData(named, named.school, null, mana, spiritId, owner, label,
                            SpiritLevels.maxLevel(), 0, false);
        }
        MagicSchool school = MagicSchool.byId(tag.getString("School"));
        SpiritRank rank = SpiritRank.byId(tag.getString("Rank"));
        if (school == null || rank == null) return null;
        return new SpiritAnchorData(null, school, rank, mana, spiritId, owner, label,
                level > 0 ? level : SpiritLevels.floorFor(rank), exp, renamed);
    }

    public static void write(ItemStack stack, SpiritAnchorData data) {
        if (stack.isEmpty()) return;
        CompoundTag tag = new CompoundTag();
        String siphon = existingSiphon(stack);
        if (siphon != null) tag.putString(SIPHON_KEY, siphon);
        if (data.isNamed()) {
            tag.putString("Named", data.named().id);
        } else {
            tag.putString("School", data.school().id);
            tag.putString("Rank", data.rank().id);
        }
        tag.putInt("Mana", data.mana());
        tag.putInt("Level", data.level());
        tag.putInt("Exp", data.exp());
        tag.putBoolean("Renamed", data.renamed());
        if (data.spiritId() != null) tag.putUUID("SpiritId", data.spiritId());
        if (data.owner() != null) tag.putUUID("Owner", data.owner());
        if (!data.name().isEmpty()) tag.putString("Label", data.name());
        net.minecraft.world.item.component.CustomData existing =
                stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.EMPTY);
        CompoundTag root = existing.copyTag();
        root.put(TAG, tag);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.of(root));
    }

    public static void clearBound(Player player, java.util.UUID spiritId) {
        if (spiritId == null) return;
        for (ItemStack stack : player.getInventory().items) {
            SpiritAnchorData data = read(stack);
            if (data != null && spiritId.equals(data.spiritId())) clear(stack);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            SpiritAnchorData data = read(stack);
            if (data != null && spiritId.equals(data.spiritId())) clear(stack);
        }
    }

    public static void clear(ItemStack stack) {
        net.minecraft.world.item.component.CustomData existing =
                stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (existing == null) return;
        CompoundTag root = existing.copyTag();
        root.remove(TAG);
        if (root.isEmpty()) {
            stack.remove(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        } else {
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.of(root));
        }
    }

    public static boolean isAnchor(ItemStack stack) {
        return read(stack) != null;
    }

    public static int carriedCount(Player player, MagicSchool school, SpiritRank rank) {
        int count = 0;
        for (ItemStack stack : carriedAnchors(player)) {
            SpiritAnchorData data = read(stack);
            if (data != null && !data.isNamed() && data.school() == school && data.rank() == rank) count++;
        }
        return count;
    }

    public static List<ItemStack> carriedAnchors(Player player) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack stack : player.getInventory().items) {
            if (usableBy(stack, player)) out.add(stack);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (usableBy(stack, player)) out.add(stack);
        }
        return out;
    }

    public static void collapseDuplicates(Player player) {
        java.util.Set<java.util.UUID> seen = new java.util.HashSet<>();
        for (ItemStack stack : player.getInventory().items) {
            dedupe(stack, seen);
        }
        for (ItemStack stack : player.getInventory().offhand) {
            dedupe(stack, seen);
        }
    }

    private static void dedupe(ItemStack stack, java.util.Set<java.util.UUID> seen) {
        SpiritAnchorData data = read(stack);
        if (data == null || data.spiritId() == null) return;
        if (!seen.add(data.spiritId())) clear(stack);
    }

    public static boolean usableBy(ItemStack stack, Player player) {
        SpiritAnchorData data = read(stack);
        return data != null && (data.owner() == null || data.owner().equals(player.getUUID()));
    }
}
