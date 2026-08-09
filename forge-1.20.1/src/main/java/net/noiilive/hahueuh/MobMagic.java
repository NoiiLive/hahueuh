package net.noiilive.hahueuh;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class MobMagic {

    private static final int NOT_ROLLED = 0;
    private static final int ROLLED_NON_USER = 1;
    private static final int ROLLED_USER = 2;

    private MobMagic() {}

    public static boolean isEligibleType(Entity entity) {
        if (!(entity instanceof Mob)) return false;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        for (String allowed : ConfigMagic.MOB_MAGIC_ELIGIBLE_ENTITIES.get()) {
            if (allowed.equals(id.toString())) return true;
        }
        return false;
    }

    /**
     * Rolls this mob's gate once and remembers the outcome. A failed roll is permanent and leaves the
     * mob equivalent to a partly open gate — no strain, no damage, and never able to cast.
     */
    public static boolean ensureRolled(Mob mob) {
        int state = net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).getMagicRolled();
        if (state != NOT_ROLLED) return state == ROLLED_USER;
        if (!ConfigMagic.MOB_MAGIC_ENABLED.get() || !isEligibleType(mob)) {
            net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).setMagicRolled(ROLLED_NON_USER);
            return false;
        }

        if (mob.getRandom().nextDouble() * 100.0 >= ConfigMagic.MOB_MAGIC_USER_CHANCE.get()) {
            net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).setMagicRolled(ROLLED_NON_USER);
            return false;
        }

        net.noiilive.hahueuh.capability.MobWitchFactorData data = net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob);
        data.setGateOutput(1 + mob.getRandom().nextInt(ConfigMagic.GATE_OUTPUT_MAX.get()));
        data.setGateEfficiency(1 + mob.getRandom().nextInt(ConfigMagic.GATE_EFFICIENCY_MAX.get()));
        data.setMagicSchools(rollSchools(mob));
        data.setManaCurrent(0);
        net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).setMagicRolled(ROLLED_USER);
        return true;
    }

    private static int rollSchools(Mob mob) {
        List<MagicSchool> pool = new ArrayList<>(List.of(MagicSchool.values()));
        int mask = 0;
        MagicSchool first = pool.remove(mob.getRandom().nextInt(pool.size()));
        mask |= 1 << first.ordinal();

        double chance = ConfigMagic.MOB_MAGIC_EXTRA_SCHOOL_CHANCE.get();
        double decay = ConfigMagic.MOB_MAGIC_EXTRA_SCHOOL_DECAY.get();
        while (!pool.isEmpty() && chance > 0.0) {
            if (mob.getRandom().nextDouble() * 100.0 >= chance) break;
            MagicSchool extra = pool.remove(mob.getRandom().nextInt(pool.size()));
            mask |= 1 << extra.ordinal();
            chance -= decay;
        }
        return mask;
    }

    public static boolean isMagicUser(Entity entity) {
        // Puck never rolls a gate -- he IS magic, and his pool lives on his anchor rather than on this
        // entity, so the rolled flag would read him as mundane and hide him from Vision of Life.
        if (entity instanceof PuckEntity) return true;
        return entity instanceof Mob mob
                && net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).getMagicRolled() == ROLLED_USER;
    }

    public static boolean hasSchool(Mob mob, MagicSchool school) {
        // Puck carries no rolled gate data, and a named spirit's repertoire is declared once on the
        // enum -- so ask that rather than a bitmask he never had written.
        if (mob instanceof PuckEntity) return NamedSpirit.PUCK.commands(school);
        return (net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).getMagicSchools() & (1 << school.ordinal())) != 0;
    }

    public static int output(Mob mob) {
        return Math.max(1, net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).getGateOutput());
    }

    public static int efficiency(Mob mob) {
        return Math.max(1, net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).getGateEfficiency());
    }

    public static int mana(Mob mob) {
        SpiritAnchorData anchor = anchorOf(mob);
        if (anchor != null) return Math.min(anchor.mana(), anchor.capacity());
        return net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).getManaCurrent();
    }

    /** A bodied spirit whose pool is held in a carried anchor rather than on itself. */
    private static SpiritAnchorData anchorOf(Mob mob) {
        if (!(mob instanceof PuckEntity puck)) return null;
        if (!(puck.getOwner() instanceof net.minecraft.world.entity.player.Player owner)) return null;
        net.minecraft.world.item.ItemStack stack = PuckAnchor.findAnchor(owner);
        return stack == null ? null : SpiritAnchor.read(stack);
    }

    public static void setMana(Mob mob, int value) {
        net.noiilive.hahueuh.capability.MobWitchFactorData.get(mob).setManaCurrent(Math.max(0, value));
    }

    public static int capacity(Mob mob) {
        SpiritAnchorData anchor = anchorOf(mob);
        if (anchor != null) return anchor.capacity();
        return Math.max(1, (int) Math.round(mob.getMaxHealth() * manaPerHealth(mob)));
    }

    /**
     * Spirits scale their pool by grade rather than by the flat mob figure, so a frail-looking named
     * spirit still carries enough mana to fund high-tier casting.
     */
    private static double manaPerHealth(Mob mob) {
        if (!(mob instanceof ContractedSpirit spirit)) return ConfigMagic.MOB_MANA_PER_HEALTH.get();
        SpiritRank grade = spirit.spiritGrade();
        if (grade == null) return ConfigMagic.SPIRIT_MANA_PER_HEALTH_NAMED.get();
        return switch (grade) {
            case LESSER -> ConfigMagic.SPIRIT_MANA_PER_HEALTH_LESSER.get();
            case QUASI -> ConfigMagic.SPIRIT_MANA_PER_HEALTH_QUASI.get();
            case NORMAL -> ConfigMagic.SPIRIT_MANA_PER_HEALTH_NORMAL.get();
            case GREAT -> ConfigMagic.SPIRIT_MANA_PER_HEALTH_GREAT.get();
        };
    }

    /** The pre-strain ceiling a player can hold: capacity plus the free overcharge headroom. */
    public static int chargeCeiling(Mob mob) {
        int capacity = capacity(mob);
        return capacity
                + (int) Math.round(capacity * ConfigMagic.OVERCHARGE_FREE_HEADROOM_PERCENT.get() / 100.0);
    }

    /**
     * Charges toward {@link #chargeCeiling()} at the same percent-per-second rate players use, then
     * stops. Mobs never overcharge past it, so they never accrue strain.
     */
    public static void chargeTick(Mob mob) {
        int ceiling = chargeCeiling(mob);
        int current = mana(mob);
        if (current >= ceiling) return;
        double perSecond = capacity(mob) * ConfigMagic.MANA_CHARGE_PERCENT_PER_SECOND.get() / 100.0;

        // Spirits have no gate of their own to draw on the atmosphere with; they feed off their
        // contractor, and only while that player permits it.
        if (mob instanceof BeatriceEntity spirit) {
            if (!spirit.isSiphonAllowed()) return;
            if (!(spirit.getOwner() instanceof net.minecraft.server.level.ServerPlayer owner)) return;
            perSecond *= ConfigMagic.SPIRIT_SIPHON_PERCENT.get() / 100.0;
            int want = (int) Math.max(1, Math.round(perSecond));
            net.noiilive.hahueuh.capability.PlayerData data =
                    net.noiilive.hahueuh.capability.PlayerData.get(owner);
            int available = data.getManaCurrent();
            int drawn = Math.min(want, available);
            if (drawn <= 0) return;
            data.setManaCurrent(available - drawn);
            net.noiilive.hahueuh.capability.PlayerDataEvents.sync(owner);
            setMana(mob, Math.min(ceiling, current + drawn));
            return;
        }

        int gain = (int) Math.max(1, Math.round(perSecond));
        setMana(mob, Math.min(ceiling, current + gain));
    }

    public static boolean isProtectedTarget(Mob mob, LivingEntity target) {
        if (target == mob) return true;
        if (!target.isAlive()) return true;
        if (target instanceof Player player && player.isCreative()) return true;
        // A caster never picks its own contractor as a target, but area effects (Shamak clouds, black
        // holes) are deliberately indiscriminate -- standing in one is the caster's problem to avoid.
        return isContractorOrAlly(mob, target);
    }

    /** True when {@code target} is the mob's contractor or one of their allies. */
    public static boolean isContractorOrAlly(net.minecraft.world.entity.Entity mob, LivingEntity target) {
        if (!(mob instanceof net.minecraft.world.entity.TamableAnimal tamed)) return false;
        java.util.UUID owner = tamed.getOwnerUUID();
        if (owner == null) return false;
        if (owner.equals(target.getUUID())) return true;
        return target instanceof Player other && HahUeuh.PLAYER_ALLIES.areAllies(owner, other.getUUID());
    }
}
