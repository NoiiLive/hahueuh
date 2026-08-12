package net.noiilive.hahueuh;

import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.noiilive.hahueuh.capability.MobWitchFactorData;
import net.noiilive.hahueuh.network.WitchFactorAuthority;

public final class MobConversion {

    @SubscribeEvent
    public void onConverted(LivingConversionEvent.Post event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getEntity() instanceof Mob from)) return;
        if (!(event.getOutcome() instanceof Mob to)) return;
        from.reviveCaps();
        try {
            transfer(from, to);
        } finally {
            from.invalidateCaps();
        }
    }

    public static void transfer(Mob from, Mob to) {
        MobProtections.transferTo(from, to);

        MobWitchFactorData source = MobWitchFactorData.get(from);
        MobWitchFactorData target = MobWitchFactorData.get(to);
        target.setStats(source.getStats());
        target.setMagicRolled(source.getMagicRolled());
        target.setMagicSchools(source.getMagicSchools());
        target.setGateOutput(source.getGateOutput());
        target.setGateEfficiency(source.getGateEfficiency());
        target.setManaCurrent(source.getManaCurrent());
        target.setFingerHands(source.getFingerHands());

        transferWitchFactor(from, to, source, target);
    }

    private static void transferWitchFactor(Mob from, Mob to,
                                            MobWitchFactorData source, MobWitchFactorData target) {
        WitchFactorAuthority sin = source.getAuthority();
        if (sin == WitchFactorAuthority.NONE) return;

        target.setAuthority(sin);
        target.setVariant(source.getVariant());
        to.setPersistenceRequired();

        HahUeuh.MOB_WITCH_FACTOR.clearMobHolder(from.getUUID());
        HahUeuh.MOB_WITCH_FACTOR.registerMobHolder(to.getUUID(), sin);
        switch (sin) {
            case SLOTH -> HahUeuh.SLOTH_COMPAT.setScore(to.getUUID(),
                    HahUeuh.SLOTH_COMPAT.getScore(from.getUUID()));
            case GREED -> HahUeuh.GREED_COMPAT.setScore(to.getUUID(),
                    HahUeuh.GREED_COMPAT.getScore(from.getUUID()));
            case NONE -> {}
        }
    }
}
