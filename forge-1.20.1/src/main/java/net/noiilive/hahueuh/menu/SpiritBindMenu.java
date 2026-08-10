package net.noiilive.hahueuh.menu;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.noiilive.hahueuh.ModMenus;
import net.noiilive.hahueuh.SpiritAnchor;

public class SpiritBindMenu extends AbstractContainerMenu {

    public static final int ANCHOR_SLOT = 0;
    private static final int INVENTORY_START = 1;
    private static final int INVENTORY_END = INVENTORY_START + 36;

    private final Container anchor = new SimpleContainer(1);
    private final Player owner;

    public SpiritBindMenu(int containerId, Inventory inventory) {
        super(ModMenus.SPIRIT_BIND.get(), containerId);
        this.owner = inventory.player;

        this.addSlot(new Slot(anchor, 0, 80, 109) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return SpiritAnchor.isValidAnchorItem(stack) && !SpiritAnchor.isAnchor(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 133 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 193));
        }
    }

    public Container anchorContainer() {
        return anchor;
    }

    public ItemStack anchorStack() {
        return anchor.getItem(0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == ANCHOR_SLOT) {
            if (!this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(stack, ANCHOR_SLOT, ANCHOR_SLOT + 1, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.clearContainer(player, anchor);
    }

    @Override
    public boolean stillValid(Player player) {
        return player == owner && player.isAlive();
    }
}
