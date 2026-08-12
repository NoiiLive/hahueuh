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

    public static boolean ensureRolled(Mob mob) {
        int state = mob.getData(ModAttachments.MOB_MAGIC_ROLLED.get());
        if (state != NOT_ROLLED) return state == ROLLED_USER;
        if (!ConfigMagic.MOB_MAGIC_ENABLED.get() || !isEligibleType(mob)) {
            mob.setData(ModAttachments.MOB_MAGIC_ROLLED.get(), ROLLED_NON_USER);
            return false;
        }

        if (mob.getRandom().nextDouble() * 100.0 >= ConfigMagic.MOB_MAGIC_USER_CHANCE.get()) {
            mob.setData(ModAttachments.MOB_MAGIC_ROLLED.get(), ROLLED_NON_USER);
            return false;
        }

        mob.setData(ModAttachments.MOB_GATE_OUTPUT.get(),
                1 + mob.getRandom().nextInt(ConfigMagic.GATE_OUTPUT_MAX.getAsInt()));
        mob.setData(ModAttachments.MOB_GATE_EFFICIENCY.get(),
                1 + mob.getRandom().nextInt(ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt()));
        mob.setData(ModAttachments.MOB_MAGIC_SCHOOLS.get(), rollSchools(mob));
        mob.setData(ModAttachments.MOB_MANA_CURRENT.get(), 0);
        mob.setData(ModAttachments.MOB_MAGIC_ROLLED.get(), ROLLED_USER);
        return true;
    }

    private static int rollSchools(Mob mob) {
        List<MagicSchool> pool = new ArrayList<>(List.of(MagicSchool.ELEMENTS));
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
        if (entity instanceof PuckEntity) return true;
        if (!(entity instanceof Mob mob)) return false;
        if (MobProtections.hasAny(mob)) {
            java.util.List<net.minecraft.resources.ResourceLocation> held = MobProtections.held(mob);
            if (held.contains(Sorcery.PROTECTION_ID)) return true;
            for (MagicSchool school : MagicSchool.ELEMENTS) {
                if (held.contains(school.affinityProtectionId())) return true;
            }
        }
        return mob.getData(ModAttachments.MOB_MAGIC_ROLLED.get()) == ROLLED_USER;
    }

    public static boolean hasSchool(Mob mob, MagicSchool school) {
        if (mob instanceof PuckEntity) return NamedSpirit.PUCK.commands(school);
        if (Sorcery.heldBy(mob)) return true;
        if (DivineProtections.has(mob, school.affinityProtectionId())) return true;
        return (mob.getData(ModAttachments.MOB_MAGIC_SCHOOLS.get()) & (1 << school.ordinal())) != 0;
    }

    public static void forceMagicUser(Mob mob, boolean value) {
        mob.setData(ModAttachments.MOB_MAGIC_ROLLED.get(), value ? ROLLED_USER : ROLLED_NON_USER);
    }

    public static int output(Mob mob) {
        return Math.max(1, mob.getData(ModAttachments.MOB_GATE_OUTPUT.get()));
    }

    public static int efficiency(Mob mob) {
        return Math.max(1, mob.getData(ModAttachments.MOB_GATE_EFFICIENCY.get()));
    }

    public static int mana(Mob mob) {
        SpiritAnchorData anchor = anchorOf(mob);
        if (anchor != null) return Math.min(anchor.mana(), anchor.overchargeCeiling());
        return mob.getData(ModAttachments.MOB_MANA_CURRENT.get());
    }

    private static net.minecraft.world.item.ItemStack anchorStackOf(Mob mob) {
        if (!(mob instanceof PuckEntity puck)) return null;
        if (!(puck.getOwner() instanceof net.minecraft.world.entity.player.Player owner)) return null;
        return PuckAnchor.findAnchor(owner);
    }

    private static SpiritAnchorData anchorOf(Mob mob) {
        if (!(mob instanceof PuckEntity puck)) return null;
        if (!(puck.getOwner() instanceof net.minecraft.world.entity.player.Player owner)) return null;
        net.minecraft.world.item.ItemStack stack = PuckAnchor.findAnchor(owner);
        return stack == null ? null : SpiritAnchor.read(stack);
    }

    public static void setMana(Mob mob, int value) {
        net.minecraft.world.item.ItemStack stack = anchorStackOf(mob);
        if (stack != null) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null) {
                SpiritAnchor.write(stack, data.withMana(Math.max(0, value)));
                return;
            }
        }
        mob.setData(ModAttachments.MOB_MANA_CURRENT.get(), Math.max(0, value));
    }

    public static int capacity(Mob mob) {
        SpiritAnchorData anchor = anchorOf(mob);
        if (anchor != null) return anchor.capacity();
        return Math.max(1, (int) Math.round(mob.getMaxHealth() * manaPerHealth(mob)));
    }

    private static double manaPerHealth(Mob mob) {
        if (!(mob instanceof ContractedSpirit spirit)) return ConfigMagic.MOB_MANA_PER_HEALTH.get();
        SpiritRank grade = spirit.spiritGrade();
        if (grade == null) return ConfigSpirit.SPIRIT_MANA_PER_HEALTH_NAMED.get();
        return switch (grade) {
            case LESSER -> ConfigSpirit.SPIRIT_MANA_PER_HEALTH_LESSER.get();
            case QUASI -> ConfigSpirit.SPIRIT_MANA_PER_HEALTH_QUASI.get();
            case NORMAL -> ConfigSpirit.SPIRIT_MANA_PER_HEALTH_NORMAL.get();
            case GREAT -> ConfigSpirit.SPIRIT_MANA_PER_HEALTH_GREAT.get();
        };
    }

    public static int chargeCeiling(Mob mob) {
        int capacity = capacity(mob);
        return capacity
                + (int) Math.round(capacity * ConfigMagic.OVERCHARGE_FREE_HEADROOM_PERCENT.get() / 100.0);
    }

    public static void chargeTick(Mob mob) {
        int ceiling = chargeCeiling(mob);
        int current = mana(mob);
        if (current >= ceiling) return;
        double perSecond = capacity(mob) * ConfigMagic.MANA_CHARGE_PERCENT_PER_SECOND.get() / 100.0;

        if (mob instanceof PuckEntity) return;
        if (mob instanceof BeatriceEntity spirit) {
            if (!spirit.isSiphonAllowed()) return;
            if (!(spirit.getOwner() instanceof net.minecraft.server.level.ServerPlayer owner)) return;
            perSecond *= ConfigSpirit.SPIRIT_SIPHON_PERCENT.get() / 100.0;
            int gain = (int) Math.max(1, Math.round(perSecond));
            int available = owner.getData(ModAttachments.PLAYER_MANA_CURRENT.get());
            gain = Math.min(gain, available);
            if (gain <= 0) return;
            owner.setData(ModAttachments.PLAYER_MANA_CURRENT.get(), available - gain);
            setMana(mob, Math.min(ceiling, current + gain));
            return;
        }

        int gain = (int) Math.max(1, Math.round(perSecond));
        setMana(mob, Math.min(ceiling, current + gain));
    }

    public static boolean isProtectedTarget(Mob mob, LivingEntity target) {
        if (target == mob) return true;
        if (!target.isAlive()) return true;
        if (target instanceof Player player && player.isCreative()) return true;
        return isContractorOrAlly(mob, target);
    }

    public static boolean isContractorOrAlly(net.minecraft.world.entity.Entity mob, LivingEntity target) {
        if (!(mob instanceof net.minecraft.world.entity.TamableAnimal tamed)) return false;
        java.util.UUID owner = tamed.getOwnerUUID();
        if (owner == null) return false;
        if (owner.equals(target.getUUID())) return true;
        return target instanceof Player other && HahUeuh.PLAYER_ALLIES.areAllies(owner, other.getUUID());
    }

    public static boolean isFriendlyTo(net.minecraft.world.entity.Entity caster, net.minecraft.world.entity.Entity target) {
        if (caster == null || target == null) return false;
        if (caster == target) return true;
        if (target instanceof LivingEntity living && isContractorOrAlly(caster, living)) return true;

        java.util.UUID casterSide = ownerSideOf(caster);
        java.util.UUID targetSide = ownerSideOf(target);
        if (casterSide == null || targetSide == null) return false;
        if (casterSide.equals(targetSide)) return true;
        return HahUeuh.PLAYER_ALLIES.allyAttacksBlocked(casterSide, targetSide);
    }

    private static java.util.UUID ownerSideOf(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof net.minecraft.world.entity.TamableAnimal tamed && tamed.getOwnerUUID() != null) {
            return tamed.getOwnerUUID();
        }
        return entity.getUUID();
    }
}
