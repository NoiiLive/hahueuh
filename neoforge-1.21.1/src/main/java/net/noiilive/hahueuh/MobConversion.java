package net.noiilive.hahueuh;

import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.noiilive.hahueuh.network.WitchFactorAuthority;

public final class MobConversion {

    @SubscribeEvent
    public void onConverted(LivingConversionEvent.Post event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getEntity() instanceof Mob from)) return;
        if (!(event.getOutcome() instanceof Mob to)) return;
        transfer(from, to);
    }

    public static void transfer(Mob from, Mob to) {
        MobProtections.transferTo(from, to);

        to.setData(ModAttachments.MOB_STATS.get(), from.getData(ModAttachments.MOB_STATS.get()));
        to.setData(ModAttachments.MOB_MAGIC_ROLLED.get(), from.getData(ModAttachments.MOB_MAGIC_ROLLED.get()));
        to.setData(ModAttachments.MOB_MAGIC_SCHOOLS.get(), from.getData(ModAttachments.MOB_MAGIC_SCHOOLS.get()));
        to.setData(ModAttachments.MOB_GATE_OUTPUT.get(), from.getData(ModAttachments.MOB_GATE_OUTPUT.get()));
        to.setData(ModAttachments.MOB_GATE_EFFICIENCY.get(), from.getData(ModAttachments.MOB_GATE_EFFICIENCY.get()));
        to.setData(ModAttachments.MOB_MANA_CURRENT.get(), from.getData(ModAttachments.MOB_MANA_CURRENT.get()));
        to.setData(ModAttachments.MOB_FINGER_HANDS.get(), from.getData(ModAttachments.MOB_FINGER_HANDS.get()));

        transferWitchFactor(from, to);
    }

    private static void transferWitchFactor(Mob from, Mob to) {
        WitchFactorAuthority sin = from.getData(ModAttachments.MOB_WITCH_FACTOR.get());
        if (sin == WitchFactorAuthority.NONE) return;

        to.setData(ModAttachments.MOB_WITCH_FACTOR.get(), sin);
        to.setData(ModAttachments.MOB_WITCH_FACTOR_VARIANT.get(),
                from.getData(ModAttachments.MOB_WITCH_FACTOR_VARIANT.get()));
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
