package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.noiilive.hahueuh.capability.PlayerData;

public final class WoundStore {

    private WoundStore() {}

    public static CompoundTag read(LivingEntity entity) {
        if (entity instanceof Player player) {
            PlayerData data = PlayerData.get(player);
            return data == null ? new CompoundTag() : data.getWounds();
        }
        return entity.getPersistentData().getCompound("HahUeuhWounds");
    }

    public static void write(LivingEntity entity, CompoundTag tag) {
        if (entity instanceof Player player) {
            PlayerData data = PlayerData.get(player);
            if (data == null) return;
            data.setWounds(tag);
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                net.noiilive.hahueuh.capability.PlayerDataEvents.sync(serverPlayer);
            }
            return;
        }
        entity.getPersistentData().put("HahUeuhWounds", tag);
    }
}
