package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Keeps a spirit's {@code anchored} flag honest when its crystal leaves the world.
 *
 * <p>The flag lives on the spirit so that dropping a stone cannot free it -- but that means a stone
 * lost to lava, the void, a cactus or a despawn would otherwise strand the spirit as permanently
 * anchored to nothing. Both halves are needed: the flag survives carelessness, this survives loss.
 */
public final class SpiritAnchorLoss {

    @net.neoforged.bus.api.SubscribeEvent
    public void onItemExpire(net.neoforged.neoforge.event.entity.item.ItemExpireEvent event) {
        release(event.getEntity());
    }

    /**
     * Reconciles on pickup: if the stone claims a spirit that its owner no longer has marked as
     * anchored, the data is stale (an unanchor happened while it lay on the ground) and is stripped
     * so it cannot be used to smuggle a second copy back in.
     */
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

    /**
     * Lava, cactus, the void and /kill all end an item entity with reason KILLED. Chunk unload and
     * ordinary pickup use different reasons, so this cannot mistake a stone being put away for a
     * stone being destroyed.
     */
    @net.neoforged.bus.api.SubscribeEvent
    public void onItemLeaveLevel(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof ItemEntity item)) return;
        if (item.getRemovalReason() != net.minecraft.world.entity.Entity.RemovalReason.KILLED) return;
        release(item);
    }

    /** Frees the spirit an item entity was carrying, if any. */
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
