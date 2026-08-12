package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class SpiritBinding {

    private SpiritBinding() {
    }

    public static List<SpiritAnchorData> unbound(ServerPlayer player) {
        int named = net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits();
        List<SpiritAnchorData> out = new ArrayList<>();

        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (spirit.usesAnchor && SpiritContracts.hasNamed(named, spirit)
                    && countBound(player, spirit.school, null, spirit) == 0) {
                out.add(SpiritAnchorData.named(spirit, 0));
            }
        }
        for (SpiritRecord record : SpiritRoster.unanchored(SpiritData.roster(player))) {
            out.add(SpiritAnchorData.elemental(record.school(), record.rank(), 0)
                    .identified(record.id(), player.getUUID(), record.name())
                    .withLevel(record.level(), record.exp())
                    .withName(record.name(), record.renamed()));
        }
        return out;
    }

    private static int countBound(ServerPlayer player, MagicSchool school, SpiritRank rank, NamedSpirit named) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            count += matches(stack, school, rank, named) ? 1 : 0;
        }
        for (ItemStack stack : player.getInventory().offhand) {
            count += matches(stack, school, rank, named) ? 1 : 0;
        }
        return count;
    }

    private static boolean matches(ItemStack stack, MagicSchool school, SpiritRank rank, NamedSpirit named) {
        SpiritAnchorData data = SpiritAnchor.read(stack);
        if (data == null) return false;
        if (named != null) return data.named() == named;
        return !data.isNamed() && data.school() == school && data.rank() == rank;
    }

    private static final java.util.Map<java.util.UUID, java.util.List<SpiritAnchorData>> OFFERED =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<java.util.UUID, net.minecraft.world.InteractionHand> OFFER_HAND =
            new java.util.concurrent.ConcurrentHashMap<>();

    public static void rememberOffer(ServerPlayer player, java.util.List<SpiritAnchorData> options,
                                     net.minecraft.world.InteractionHand hand) {
        OFFERED.put(player.getUUID(), options);
        OFFER_HAND.put(player.getUUID(), hand);
    }

    public static void openMenu(ServerPlayer player) {
        java.util.List<SpiritAnchorData> options = unbound(player);
        if (options.isEmpty()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.message.anchor_no_spirits")
                    .withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return;
        }
        java.util.List<String> names = new java.util.ArrayList<>();
        java.util.List<Integer> stats = new java.util.ArrayList<>();
        for (SpiritAnchorData option : options) {
            names.add(option.displayName().getString());
            SpiritStats.append(stats, option.school(), option.rank(), option.named(),
                    option.level(), option.exp());
        }
        rememberOffer(player, options, net.minecraft.world.InteractionHand.MAIN_HAND);
        net.noiilive.hahueuh.network.ModNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new net.noiilive.hahueuh.network.SpiritBindMenuPacket(names, stats));
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (id, inv, p) -> new net.noiilive.hahueuh.menu.SpiritBindMenu(id, inv),
                net.minecraft.network.chat.Component.translatable("hahueuh.screen.bind_spirit")));
    }

    public static void completeFromMenu(ServerPlayer player, int index) {
        java.util.List<SpiritAnchorData> offered = OFFERED.get(player.getUUID());
        if (offered == null) return;
        if (index < 0 || index >= offered.size()) return;

        SpiritAnchorData chosen = offered.get(index);
        if (!unbound(player).contains(chosen)) return;

        if (!(player.containerMenu instanceof net.noiilive.hahueuh.menu.SpiritBindMenu menu)) return;
        net.minecraft.world.item.ItemStack stack = menu.anchorStack();
        if (!SpiritAnchor.isValidAnchorItem(stack) || SpiritAnchor.isAnchor(stack)) return;

        if (bindSlot(player, menu, chosen)) {
            OFFERED.remove(player.getUUID());
            OFFER_HAND.remove(player.getUUID());
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.message.spirit_bound", chosen.displayName())
                    .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE), true);
            player.level().playSound(null, player.blockPosition(),
                    net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.7f, 1.4f);
            player.closeContainer();
        }
    }

    private static boolean bindSlot(ServerPlayer player,
                                   net.noiilive.hahueuh.menu.SpiritBindMenu menu, SpiritAnchorData data) {
        net.minecraft.world.item.ItemStack stack = menu.anchorStack();
        if (stack.getCount() != 1) return false;
        if (data.spiritId() != null) {
            SpiritRecord record = SpiritRoster.find(SpiritData.roster(player), data.spiritId());
            if (record == null || record.anchored()) return false;
            SpiritData.update(player, record.withAnchored(true));
        }
        SpiritAnchor.write(stack, data);
        menu.anchorContainer().setChanged();
        menu.broadcastChanges();
        return true;
    }

    public static boolean bind(ServerPlayer player, net.minecraft.world.InteractionHand hand, SpiritAnchorData data) {
        ItemStack held = player.getItemInHand(hand);
        if (!SpiritAnchor.isValidAnchorItem(held) || SpiritAnchor.isAnchor(held)) return false;

        ItemStack anchor = held.copy();
        anchor.setCount(1);
        SpiritAnchor.write(anchor, data.withMana(0));
        held.shrink(1);
        if (!player.getInventory().add(anchor)) player.drop(anchor, false);
        return true;
    }
}
