package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RidingAnimals {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "riding_animals");

    private static final Set<UUID> awaitingShiftRelease = ConcurrentHashMap.newKeySet();

    private RidingAnimals() {}

    public static boolean suppressDismount(Player player) {
        if (player.level().isClientSide) return false;
        UUID uuid = player.getUUID();
        if (!awaitingShiftRelease.contains(uuid)) return false;
        if (!player.isPassenger() || !player.isShiftKeyDown()) {
            awaitingShiftRelease.remove(uuid);
            return false;
        }
        return true;
    }

    public static void forgetAll() {
        awaitingShiftRelease.clear();
    }

    public static boolean blacklisted(Entity entity) {
        ResourceLocation id = EntityType.getKey(entity.getType());
        for (String listed : ConfigDivineProtection.RIDING_ANIMALS_BLACKLIST.get()) {
            if (id.toString().equals(listed)) return true;
        }
        return false;
    }

    public static boolean tryRide(ServerPlayer player, Entity target) {
        if (!DivineProtections.has(player, PROTECTION_ID)) return false;
        if (target == player || player.isPassenger() || !target.getPassengers().isEmpty()) return false;
        if (blacklisted(target)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.riding_animals_refused",
                    target.getName()).withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!player.startRiding(target, true)) return false;
        awaitingShiftRelease.add(player.getUUID());
        player.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.HORSE_SADDLE, SoundSource.PLAYERS, 0.6f, 1.3f);
        return true;
    }
}
