package net.noiilive.hahueuh.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.noiilive.hahueuh.BlessedFood;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class ContainerResultBlessingMixin {

    @Inject(method = "doClick", at = @At("HEAD"))
    private void hahueuh$blessQuickMovedResult(int slotId, int button, ClickType clickType,
                                               Player player, CallbackInfo ci) {
        if (clickType != ClickType.QUICK_MOVE || player.level().isClientSide) return;
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (slotId < 0 || slotId >= menu.slots.size()) return;

        Slot slot = menu.slots.get(slotId);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty()) return;

        if (slot instanceof ResultSlot) BlessedFood.onCrafted(player, stack);
        else if (slot instanceof FurnaceResultSlot) BlessedFood.onSmelted(player, stack);
    }
}
