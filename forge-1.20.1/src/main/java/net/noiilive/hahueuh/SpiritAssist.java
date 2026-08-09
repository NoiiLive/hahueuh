package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.UUID;

/**
 * A contracted spirit lends its mana pool to its contractor. The two pools are spent in sequence
 * rather than merged into one number: the caster burns their own mana at their own gate values,
 * and when it runs dry the spirit finishes the spell at its output and efficiency instead. Od is
 * never part of the shared pool -- the spirit steps in precisely so the caster does not have to
 * reach for it.
 */
public final class SpiritAssist {

    private SpiritAssist() {
    }

    private static double radius() {
        return ConfigMagic.SPIRIT_SHARED_POOL_RADIUS.get();
    }

    /**
     * The contracted spirit currently able to assist, or null. A spirit must be within
     * {@code spiritSharedPoolRadius} to lend its pool -- and one in an unloaded chunk can never
     * assist, since its mana could not be written back safely.
     */
    public static Mob findSpirit(ServerPlayer player) {
        // Any SUMMONED bodied spirit qualifies. Puck only counts while he is out of his anchor, which
        // is exactly what having an entity to find means -- inside the crystal there is nothing here.
        for (net.minecraft.world.entity.TamableAnimal spirit : player.level().getEntitiesOfClass(
                net.minecraft.world.entity.TamableAnimal.class,
                player.getBoundingBox().inflate(radius()),
                s -> s.isAlive() && s.isOwnedBy(player)
                        && (s instanceof BeatriceEntity || s instanceof PuckEntity))) {
            return spirit;
        }
        return null;
    }

    /**
     * Re-resolves a spirit mid-cast, so one that dies, unloads, or simply wanders out of range stops
     * contributing partway through -- the range gate has to be re-checked, not just resolved once.
     */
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
        // Puck keeps his pool on the anchor even while summoned, so spending must write back there --
        // setMana on the entity would vanish the moment he is recalled.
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
