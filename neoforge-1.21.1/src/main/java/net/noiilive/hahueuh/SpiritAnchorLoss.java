package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class SpiritAnchorLoss {

    @net.neoforged.bus.api.SubscribeEvent
    public void onItemExpire(net.neoforged.neoforge.event.entity.item.ItemExpireEvent event) {
        release(event.getEntity());
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onPickup(net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre event) {
        ItemStack stack = event.getItemEntity().getItem();
        SpiritAnchorData data = SpiritAnchor.read(stack);
        if (data == null || data.spiritId() == null) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (data.owner() != null && !data.owner().equals(player.getUUID())) return;

        SpiritRecord record = SpiritRoster.find(SpiritData.roster(player), data.spiritId());
        if (record == null || !record.anchored()) {
            SpiritAnchor.clear(stack);
            return;
        }
        SpiritAnchor.collapseDuplicates(player);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onItemLeaveLevel(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof ItemEntity item)) return;
        if (item.getRemovalReason() != net.minecraft.world.entity.Entity.RemovalReason.KILLED) return;
        release(item);
    }

    public static void release(ItemEntity item) {
        if (item == null) return;
        SpiritAnchorData data = SpiritAnchor.read(item.getItem());
        if (data == null || data.spiritId() == null || data.owner() == null) return;
        net.minecraft.server.MinecraftServer server = item.level().getServer();
        if (server == null) return;
        ServerPlayer owner = server.getPlayerList().getPlayer(data.owner());
        if (owner == null) return;
        SpiritRecord record = SpiritRoster.find(SpiritData.roster(owner), data.spiritId());
        if (record != null && record.anchored()) {
            SpiritData.update(owner, record.withAnchored(false));
        }
    }
}
