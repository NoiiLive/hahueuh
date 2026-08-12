package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.UUID;

public final class SpiritAssist {

    private SpiritAssist() {
    }

    private static double radius() {
        return ConfigSpirit.SPIRIT_SHARED_POOL_RADIUS.get();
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

    public static boolean payUpkeep(ServerPlayer player, MagicSchool school, int amount) {
        if (amount <= 0 || PlayerExemptions.skipsCosts(player)) return true;

        int remaining = amount - SpiritMana.drain(player, school, amount);
        if (remaining > 0) {
            Mob spirit = findSpirit(player);
            if (spirit != null && MobMagic.hasSchool(spirit, school)) {
                remaining -= drain(spirit, remaining);
            }
        }
        if (remaining <= 0) return true;

        net.noiilive.hahueuh.capability.PlayerData data =
                net.noiilive.hahueuh.capability.PlayerData.get(player);
        int mana = data.getManaCurrent();
        if (mana < remaining) return false;
        data.setManaCurrent(mana - remaining);
        net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
        return true;
    }

    public static int availableMana(Mob spirit) {
        return spirit == null ? 0 : Math.max(0, MobMagic.mana(spirit));
    }

    public static int availableMana(Mob spirit, MagicSchool school) {
        int have = availableMana(spirit);
        SpiritRank capped = cappedRank(spirit, school);
        return capped == null ? have : Math.min(have, SpiritMana.poolFor(capped));
    }

    public static int outputFor(Mob spirit, MagicSchool school) {
        SpiritRank capped = cappedRank(spirit, school);
        int full = MobMagic.output(spirit);
        return capped == null ? full
                : Math.min(full, SpiritMana.gateShare(capped, ConfigMagic.GATE_OUTPUT_MAX.get()));
    }

    public static int efficiencyFor(Mob spirit, MagicSchool school) {
        SpiritRank capped = cappedRank(spirit, school);
        int full = MobMagic.efficiency(spirit);
        return capped == null ? full
                : Math.min(full, SpiritMana.gateShare(capped, ConfigMagic.GATE_EFFICIENCY_MAX.get()));
    }

    private static SpiritRank cappedRank(Mob spirit, MagicSchool school) {
        NamedSpirit named = namedOf(spirit);
        if (named == null || school == null) return null;
        SpiritRank rank = named.rankFor(school);
        return rank == SpiritRank.GREAT ? null : rank;
    }

    public static int drain(Mob spirit, int amount) {
        if (spirit == null || amount <= 0) return 0;
        int have = availableMana(spirit);
        int taken = Math.min(have, amount);
        if (taken <= 0) return 0;
        if (spirit instanceof PuckEntity puck
                && puck.getOwner() instanceof net.minecraft.world.entity.player.Player owner) {
            return drainAnchor(owner, taken);
        }
        MobMagic.setMana(spirit, have - taken);
        return taken;
    }

    public static int drainFor(ServerPlayer player, UUID spiritId, NamedSpirit named, int amount) {
        if (amount <= 0) return 0;
        Mob spirit = resolve(player, spiritId);
        if (spirit != null) return drain(spirit, amount);
        return named == NamedSpirit.PUCK ? drainAnchor(player, amount) : 0;
    }

    private static int drainAnchor(net.minecraft.world.entity.player.Player owner, int amount) {
        net.minecraft.world.item.ItemStack stack = PuckAnchor.findAnchor(owner);
        SpiritAnchorData data = stack == null ? null : SpiritAnchor.read(stack);
        if (data == null) return 0;
        int taken = Math.min(Math.max(0, data.mana()), amount);
        if (taken <= 0) return 0;
        SpiritAnchor.write(stack, data.withMana(data.mana() - taken));
        return taken;
    }

    public static NamedSpirit namedOf(Mob spirit) {
        if (spirit instanceof PuckEntity) return NamedSpirit.PUCK;
        if (spirit instanceof BeatriceEntity) return NamedSpirit.BEATRICE;
        return null;
    }
}
