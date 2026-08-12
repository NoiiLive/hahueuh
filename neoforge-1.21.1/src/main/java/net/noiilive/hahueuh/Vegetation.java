package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Collections;

public final class Vegetation {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "vegetation");

    private Vegetation() {}

    public static void onGrown(ServerLevel level, BlockPos pos) {
        double multiplier = ConfigDivineProtection.VEGETATION_GROWTH_MULTIPLIER.get();
        if (multiplier <= 1.0) return;
        if (!holderNear(level, pos)) return;

        double extra = multiplier - 1.0;
        int steps = (int) extra;
        if (level.random.nextDouble() < extra - steps) steps++;

        for (int i = 0; i < steps; i++) {
            if (!advanceOneStage(level, pos)) return;
        }
    }

    private static boolean advanceOneStage(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        IntegerProperty age = ageOf(state);
        if (age == null) return false;
        int value = state.getValue(age);
        int max = Collections.max(age.getPossibleValues());
        if (value >= max) return false;
        level.setBlock(pos, state.setValue(age, value + 1), 2);
        return true;
    }

    private static IntegerProperty ageOf(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty integer && "age".equals(property.getName())) return integer;
        }
        return null;
    }

    private static boolean holderNear(ServerLevel level, BlockPos pos) {
        double radius = ConfigDivineProtection.VEGETATION_RADIUS.get();
        double radiusSqr = radius * radius;
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;
        for (ServerPlayer player : level.players()) {
            if (!DivineProtections.has(player, PROTECTION_ID)) continue;
            if (player.distanceToSqr(cx, cy, cz) <= radiusSqr) return true;
        }
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(cx, cy, cz, cx, cy, cz).inflate(radius);
        for (net.minecraft.world.entity.Mob mob : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box,
                m -> DivineProtections.has(m, PROTECTION_ID))) {
            if (mob.distanceToSqr(cx, cy, cz) <= radiusSqr) return true;
        }
        return false;
    }

    public static void handleRevitalize(ServerPlayer player) {
        if (!DivineProtections.owns(player, PROTECTION_ID)) return;
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.REVITALIZE_ABILITY)) return;

        HitResult hit = player.pick(ConfigDivineProtection.REVITALIZE_RANGE.get(), 1.0f, false);
        if (!(hit instanceof BlockHitResult block)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.revitalize_no_target")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        ServerLevel level = player.serverLevel();
        BlockPos pos = block.getBlockPos();
        BlockPos facing = pos.relative(block.getDirection());
        ItemStack dust = new ItemStack(Items.BONE_MEAL);

        BlockPos grown = null;
        if (BoneMealItem.applyBonemeal(dust, level, pos, player)) grown = pos;
        else if (BoneMealItem.growWaterPlant(dust, level, facing, block.getDirection())) grown = facing;

        if (grown == null) {
            player.displayClientMessage(Component.translatable("hahueuh.message.revitalize_barren")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        level.levelEvent(1505, grown, 15);
        level.playSound(null, grown, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 0.8f, 1.0f);
        ProtectionCooldowns.start(player, HahUeuhAbilities.REVITALIZE_ABILITY,
                ConfigDivineProtection.REVITALIZE_COOLDOWN_SECONDS.getAsInt());
    }
}
