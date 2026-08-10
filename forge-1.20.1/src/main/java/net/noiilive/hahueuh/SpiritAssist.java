package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.UUID;

public final class SpiritAssist {

    private SpiritAssist() {
    }

    private static double radius() {
        return ConfigMagic.SPIRIT_SHARED_POOL_RADIUS.get();
    }

    public static Mob findSpirit(ServerPlayer player) {
        for (net.minecraft.world.entity.TamableAnimal spirit : player.level().getEntitiesOfClass(
                net.minecraft.world.entity.TamableAnimal.class,
                player.getBoundingBox().inflate(radius()),
                s -> s.isAlive() && s.isOwnedBy(player)
                        && (s instanceof BeatriceEntity || s instanceof PuckEntity))) {
            return spirit;
        }
        return null;
    }

    public static Mob resolve(ServerPlayer player, UUID spiritId) {
        if (spiritId == null || !(player.level() instanceof ServerLevel level)) return null;
        if (!(level.getEntity(spiritId) instanceof Mob spirit) || !spirit.isAlive()) return null;
        double r = radius();
        return spirit.distanceToSqr(player) <= r * r ? spirit : null;
    }

    public static int availableMana(Mob spirit) {
        return spirit == null ? 0 : Math.max(0, MobMagic.mana(spirit));
    }

    public static int drain(Mob spirit, int amount) {
        if (spirit == null || amount <= 0) return 0;
        int have = availableMana(spirit);
        int taken = Math.min(have, amount);
        if (taken <= 0) return 0;
        if (spirit instanceof PuckEntity puck
                && puck.getOwner() instanceof net.minecraft.world.entity.player.Player owner) {
            net.minecraft.world.item.ItemStack stack = PuckAnchor.findAnchor(owner);
            SpiritAnchorData data = stack == null ? null : SpiritAnchor.read(stack);
            if (data == null) return 0;
            SpiritAnchor.write(stack, data.withMana(Math.max(0, data.mana() - taken)));
            return taken;
        }
        MobMagic.setMana(spirit, have - taken);
        return taken;
    }
}
