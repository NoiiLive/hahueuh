package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

public final class SpiritChatter {

    private static final int LOW = 0;
    private static final int MID = 1;
    private static final int HIGH = 2;

    private static final double MID_THRESHOLD = 0.5;
    private static final double HIGH_THRESHOLD = 1.0;

    private static final int INTERVAL_TICKS = 40;

    private SpiritChatter() {}

    private static int bandOf(Mob mob) {
        int capacity = Math.max(1, MobMagic.capacity(mob));
        double ratio = MobMagic.mana(mob) / (double) capacity;
        if (ratio >= HIGH_THRESHOLD) return HIGH;
        if (ratio >= MID_THRESHOLD) return MID;
        return LOW;
    }

    private static String keyFor(NamedSpirit spirit, int band) {
        String suffix = switch (band) {
            case HIGH -> "high";
            case MID -> "mid";
            default -> "low";
        };
        return "hahueuh.message." + spirit.id + "_mana_" + suffix;
    }

    public static int tick(Mob mob, NamedSpirit spirit, int lastBand) {
        if (mob.level().isClientSide || mob.tickCount % INTERVAL_TICKS != 0) return lastBand;
        if (!(mob instanceof net.minecraft.world.entity.TamableAnimal tamed)) return lastBand;
        if (!(tamed.getOwner() instanceof ServerPlayer owner)) return lastBand;

        int band = bandOf(mob);
        if (band == lastBand) return lastBand;
        if (lastBand < 0) return band;

        owner.displayClientMessage(Component.translatable(keyFor(spirit, band))
                .withStyle(band == LOW ? ChatFormatting.GRAY
                        : band == MID ? ChatFormatting.AQUA : ChatFormatting.LIGHT_PURPLE), false);
        return band;
    }
}
