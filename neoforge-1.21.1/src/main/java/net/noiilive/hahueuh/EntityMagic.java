package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class EntityMagic {

    private EntityMagic() {}

    public static int gateOutput(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            GateStrain.ensureRolled(player);
            return player.getData(ModAttachments.PLAYER_GATE_OUTPUT.get());
        }
        return entity instanceof Mob mob ? MobMagic.output(mob) : 0;
    }

    public static int setGateOutput(LivingEntity entity, int amount) {
        int clamped = Math.max(0, Math.min(amount, ConfigMagic.GATE_OUTPUT_MAX.getAsInt()));
        if (entity instanceof ServerPlayer player) {
            player.setData(ModAttachments.PLAYER_GATE_OUTPUT.get(), clamped);
        } else if (entity instanceof Mob mob) {
            mob.setData(ModAttachments.MOB_GATE_OUTPUT.get(), clamped);
        }
        return clamped;
    }

    public static int gateEfficiency(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            GateStrain.ensureRolled(player);
            return player.getData(ModAttachments.PLAYER_GATE_EFFICIENCY.get());
        }
        return entity instanceof Mob mob ? MobMagic.efficiency(mob) : 0;
    }

    public static int setGateEfficiency(LivingEntity entity, int amount) {
        int clamped = Math.max(0, Math.min(amount, ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt()));
        if (entity instanceof ServerPlayer player) {
            player.setData(ModAttachments.PLAYER_GATE_EFFICIENCY.get(), clamped);
        } else if (entity instanceof Mob mob) {
            mob.setData(ModAttachments.MOB_GATE_EFFICIENCY.get(), clamped);
        }
        return clamped;
    }

    public static int mana(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            return player.getData(ModAttachments.PLAYER_MANA_CURRENT.get());
        }
        return entity instanceof Mob mob ? MobMagic.mana(mob) : 0;
    }

    public static int maxMana(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) return BookOfLifeStats.maxMana(player);
        return entity instanceof Mob mob ? MobMagic.capacity(mob) : 0;
    }

    public static int setMana(LivingEntity entity, int amount) {
        if (entity instanceof ServerPlayer player) {
            player.setData(ModAttachments.PLAYER_MANA_CURRENT.get(), amount);
            BookOfLifeStats.clampToMax(player);
            return player.getData(ModAttachments.PLAYER_MANA_CURRENT.get());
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
        int mask = mob.getData(ModAttachments.MOB_MAGIC_SCHOOLS.get());
        int bit = 1 << school.ordinal();
        mob.setData(ModAttachments.MOB_MAGIC_SCHOOLS.get(), value ? mask | bit : mask & ~bit);
        MobMagic.forceMagicUser(mob, value);
    }
}
