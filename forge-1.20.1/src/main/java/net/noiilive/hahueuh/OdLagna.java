package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.noiilive.hahueuh.capability.PlayerData;

public final class OdLagna {

    public static final ResourceLocation PROTECTION_ID =
            new ResourceLocation(HahUeuh.MODID, "od_lagna");

    private OdLagna() {}

    public static boolean heldBy(PlayerData data) {
        return data != null && DivineProtections.hasIn(data.getDivineProtections(), PROTECTION_ID);
    }

    public static boolean heldBy(net.minecraft.world.entity.LivingEntity entity) {
        return entity != null && DivineProtections.has(entity, PROTECTION_ID);
    }

    public static boolean blocked(ResourceLocation id) {
        if (PROTECTION_ID.equals(id)) return true;
        String key = id.toString();
        for (String listed : ConfigDivineProtection.OD_LAGNA_BLOCKED.get()) {
            if (key.equals(listed)) return true;
        }
        return false;
    }

    private static boolean wouldStealSwordSaint(ServerPlayer player, ResourceLocation id) {
        if (!SwordSaint.PROTECTION_ID.equals(id)) return false;
        if (ConfigDivineProtection.OD_LAGNA_TAKES_SWORD_SAINT.get()) return false;
        net.minecraft.server.MinecraftServer server = player.getServer();
        if (server == null) return false;
        java.util.UUID owner = DivineProtectionOwners.get(server).ownerOf(id);
        return owner != null && !owner.equals(player.getUUID());
    }

    public static boolean award(ServerPlayer player, ResourceLocation id) {
        if (id == null || !heldBy(player)) return false;
        if (blocked(id) || DivineProtections.owns(player, id)) return false;
        if (wouldStealSwordSaint(player, id)) return false;
        DivineProtections.DivineProtection protection = DivineProtections.get(id);
        if (protection == null) return false;
        if (!deedThresholdMet(player, id)) return false;
        if (!DivineProtections.grant(player, id)) return false;

        player.level().playSound(null, player.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.8f, 1.4f);
        player.displayClientMessage(Component.translatable("hahueuh.message.od_lagna_earned",
                protection.displayName()).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        onAwarded(player, id);
        return true;
    }

    private static boolean deedThresholdMet(ServerPlayer player, ResourceLocation id) {
        if (Phoenix.PROTECTION_ID.equals(id)) return true;
        int needed = ConfigDivineProtection.OD_LAGNA_ACTIONS_TO_LEARN.get();
        if (needed <= 1) return true;
        return DivineProtections.bumpDeed(player, id) >= needed;
    }

    private static void onAwarded(ServerPlayer player, ResourceLocation id) {
        if (Phoenix.PROTECTION_ID.equals(id)) Phoenix.ensureNext(player);
        if (Training.PROTECTION_ID.equals(id)) award(player, Instruction.PROTECTION_ID);
        if (Initiative.PROTECTION_ID.equals(id) || SecondComing.PROTECTION_ID.equals(id)) {
            if (DivineProtections.has(player, Initiative.PROTECTION_ID)
                    && DivineProtections.has(player, SecondComing.PROTECTION_ID)) {
                award(player, FirstSight.PROTECTION_ID);
            }
        }
    }

    public static void tickMending(ServerPlayer player) {
        if (player.getHealth() >= player.getMaxHealth()) return;
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level)) return;

        int regenLevel = ConfigDivineProtection.OD_LAGNA_MENDING_LEVEL.get();
        if (regenLevel > 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.REGENERATION, 40, regenLevel - 1, true, true, true));
        }

        int count = ConfigDivineProtection.OD_LAGNA_MENDING_PARTICLES.get();
        net.minecraft.util.RandomSource random = player.getRandom();
        for (int i = 0; i < count; i++) {
            SpiritRank rank = SPIRIT_TIERS[random.nextInt(SPIRIT_TIERS.length)];
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = 0.5 + random.nextDouble() * 0.7;
            level.sendParticles(ModParticles.get(rank, MagicSchool.WATER),
                    player.getX() + Math.cos(angle) * radius,
                    player.getY() + 0.2 + random.nextDouble() * player.getBbHeight(),
                    player.getZ() + Math.sin(angle) * radius,
                    1, 0.0, 0.02, 0.0, 0.01);
        }
    }

    private static final SpiritRank[] SPIRIT_TIERS = SpiritRank.values();

    public static boolean refusesWitchFactor(ServerPlayer player) {
        if (!heldBy(player)) return false;
        player.displayClientMessage(Component.translatable("hahueuh.message.od_lagna_no_witch_factor")
                .withStyle(ChatFormatting.DARK_PURPLE), false);
        return true;
    }

    public static boolean refusesSpirits(ServerPlayer player) {
        if (!heldBy(player)) return false;
        player.displayClientMessage(Component.translatable("hahueuh.message.od_lagna_no_spirits")
                .withStyle(ChatFormatting.DARK_GRAY), true);
        return true;
    }
}
