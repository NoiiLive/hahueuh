package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out which contracted spirits are still unbound, and binds one to an anchor.
 *
 * <p>A spirit is "bound" when some anchor in the player's inventory already carries it. Counting is
 * per (school, rank) because contracts stack -- five lesser water contracts allow five bound anchors.
 */
public final class SpiritBinding {

    private SpiritBinding() {
    }

    /** One entry per still-bindable spirit, in the orb display order. */
    public static List<SpiritAnchorData> unbound(ServerPlayer player) {
        int named = net.noiilive.hahueuh.capability.PlayerData.get(player).getNamedSpirits();
        List<SpiritAnchorData> out = new ArrayList<>();

        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (SpiritContracts.hasNamed(named, spirit)
                    && countBound(player, spirit.school, null, spirit) == 0) {
                out.add(SpiritAnchorData.named(spirit, 0));
            }
        }
        // Elemental spirits are offered from the ROSTER, using each spirit's own anchored flag. The
        // old inventory scan let a player drop a bound crystal, see the spirit as free again, and
        // bind it a second time -- duplicating its pool indefinitely.
        for (SpiritRecord record : SpiritRoster.unanchored(SpiritData.roster(player))) {
            // The anchor MIRRORS the spirit's own level; rebinding must not reset what it has learned.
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

    /** Records what was offered so the client only ever sends back an index into THAT list. */
    public static void rememberOffer(ServerPlayer player, java.util.List<SpiritAnchorData> options,
                                     net.minecraft.world.InteractionHand hand) {
        OFFERED.put(player.getUUID(), options);
        OFFER_HAND.put(player.getUUID(), hand);
    }

    /**
     * Binds the entry the player clicked. The list is re-derived and compared, so a stale or forged
     * index cannot conjure a spirit the player never had a contract for.
     */
    /**
     * Opens the bind menu from the Anchor Spirit skill. Until the menu grows its own crystal slot the
     * anchor is taken from the main hand, so the player still has to be holding one.
     */
    /** Opens the bind container. The Glintstone goes in its slot, not the player's hand. */
    public static void openMenu(ServerPlayer player) {
        java.util.List<SpiritAnchorData> options = unbound(player);
        if (options.isEmpty()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.message.anchor_no_spirits")
                    .withStyle(net.minecraft.ChatFormatting.GRAY), true);
            return;
        }
        java.util.List<String> names = new java.util.ArrayList<>();
        for (SpiritAnchorData option : options) names.add(option.displayName().getString());
        rememberOffer(player, options, net.minecraft.world.InteractionHand.MAIN_HAND);
        net.noiilive.hahueuh.network.ModNetworking.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), new net.noiilive.hahueuh.network.SpiritBindMenuPacket(names));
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

        // The stone comes from the menu's slot, so binding only works with the container open.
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
            // The job is done and the offer consumed, so leaving the menu open would only invite a
            // second click against a stale list.
            player.closeContainer();
        }
    }

    /**
     * Splits ONE item off the held stack and writes the spirit onto it, so a bound anchor can never
     * re-stack with plain crystals and quietly merge two spirits into one item.
     */
    /**
     * Writes the spirit onto ONE stone from the slot. The slot is capped at a single item, so there
     * is nothing to split -- but the data still must not land on a stack, or two anchors would share
     * one pool.
     */
    private static boolean bindSlot(ServerPlayer player,
                                   net.noiilive.hahueuh.menu.SpiritBindMenu menu, SpiritAnchorData data) {
        net.minecraft.world.item.ItemStack stack = menu.anchorStack();
        if (stack.getCount() != 1) return false;
        // Mark the SPIRIT anchored, not just the item: that is what survives the crystal being
        // dropped, and what stops it being bound to a second stone.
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
