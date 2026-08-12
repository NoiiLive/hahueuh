package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class BlessedFood {

    public static final ResourceLocation ROASTED_FOOD_ID = new ResourceLocation(HahUeuh.MODID, "roasted_food");
    public static final ResourceLocation FLAVOR_KING_ID = new ResourceLocation(HahUeuh.MODID, "flavor_king");

    private static final String BLESSED_TAG = "HahUeuhBlessedFood";

    public enum Blessing { ROASTED, FLAVOR_KING }

    private BlessedFood() {}

    private static boolean isFood(ItemStack stack) {
        return !stack.isEmpty() && stack.isEdible();
    }

    private static void mark(ItemStack stack, Blessing blessing) {
        stack.getOrCreateTag().putString(BLESSED_TAG, blessing.name());
    }

    public static Blessing blessingOf(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(BLESSED_TAG)) return null;
        String stored = stack.getTag().getString(BLESSED_TAG);
        for (Blessing blessing : Blessing.values()) {
            if (blessing.name().equals(stored)) return blessing;
        }
        return null;
    }

    public static void onSmelted(Player cook, ItemStack result) {
        if (!isFood(result)) return;
        if (DivineProtections.has(cook, FLAVOR_KING_ID)) mark(result, Blessing.FLAVOR_KING);
        else if (DivineProtections.has(cook, ROASTED_FOOD_ID)) mark(result, Blessing.ROASTED);
    }

    public static void onCrafted(Player cook, ItemStack result) {
        if (!isFood(result)) return;
        if (DivineProtections.has(cook, FLAVOR_KING_ID)) mark(result, Blessing.FLAVOR_KING);
    }

    public static void onFinishEating(LivingEntity eater, ItemStack stack) {
        Blessing blessing = blessingOf(stack);
        if (blessing == null) return;
        if (blessing == Blessing.FLAVOR_KING) {
            int ticks = ConfigDivineProtection.FLAVOR_KING_SECONDS.get() * 20;
            eater.addEffect(new MobEffectInstance(MobEffects.SATURATION, ticks, 0, false, true, true));
            eater.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ticks, 0, false, true, true));
            return;
        }
        int ticks = ConfigDivineProtection.ROASTED_FOOD_SECONDS.get() * 20;
        eater.addEffect(new MobEffectInstance(MobEffects.SATURATION, ticks, 0, false, true, true));
    }
}
