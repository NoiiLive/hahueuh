package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class EntityMagic {

    private EntityMagic() {}

    public static int gateOutput(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            GateStrain.ensureRolled(player);
            return net.noiilive.hahueuh.capability.PlayerData.get(player).getGateOutput();
        }
        return entity instanceof Mob mob ? MobMagic.output(mob) : 0;
    }

    public static int setGateOutput(LivingEntity entity, int amount) {
        int clamped = Math.max(0, Math.min(amount, ConfigMagic.GATE_OUTPUT_MAX.get()));
        if (entity instanceof ServerPlayer player) {
            net.noiilive.hahueuh.capability.PlayerData.get(player).setGateOutput(clamped);
        } else if (entity instanceof Mob mob) {
            net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).setGateOutput(clamped);
        }
        return clamped;
    }

    public static int gateEfficiency(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            GateStrain.ensureRolled(player);
            return net.noiilive.hahueuh.capability.PlayerData.get(player).getGateEfficiency();
        }
        return entity instanceof Mob mob ? MobMagic.efficiency(mob) : 0;
    }

    public static int setGateEfficiency(LivingEntity entity, int amount) {
        int clamped = Math.max(0, Math.min(amount, ConfigMagic.GATE_EFFICIENCY_MAX.get()));
        if (entity instanceof ServerPlayer player) {
            net.noiilive.hahueuh.capability.PlayerData.get(player).setGateEfficiency(clamped);
        } else if (entity instanceof Mob mob) {
            net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).setGateEfficiency(clamped);
        }
        return clamped;
    }

    public static int mana(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            return net.noiilive.hahueuh.capability.PlayerData.get(player).getManaCurrent();
        }
        return entity instanceof Mob mob ? MobMagic.mana(mob) : 0;
    }

    public static int maxMana(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) return BookOfLifeStats.maxMana(player);
        return entity instanceof Mob mob ? MobMagic.capacity(mob) : 0;
    }

    public static int setMana(LivingEntity entity, int amount) {
        if (entity instanceof ServerPlayer player) {
            net.noiilive.hahueuh.capability.PlayerData.get(player).setManaCurrent(amount);
            BookOfLifeStats.clampToMax(player);
            return net.noiilive.hahueuh.capability.PlayerData.get(player).getManaCurrent();
        }
        if (!(entity instanceof Mob mob)) return 0;
        int clamped = Math.max(0, Math.min(amount, MobMagic.chargeCeiling(mob)));
        MobMagic.setMana(mob, clamped);
        return clamped;
    }

    public static void grantSchool(LivingEntity entity, MagicSchool school, boolean value) {
        if (entity instanceof ServerPlayer player) {
            school.grant(player, value);
            return;
        }
        if (!(entity instanceof Mob mob)) return;
        int mask = net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).getMagicSchools();
        int bit = 1 << school.ordinal();
        net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).setMagicSchools(value ? mask | bit : mask & ~bit);
        MobMagic.forceMagicUser(mob, value);
    }
}
