package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

public final class Usurpation {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "usurpation");

    private Usurpation() {}

    public static void handleUsurp(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || !DivineProtections.owns(player, PROTECTION_ID)) return;
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.USURP_ABILITY)) return;

        LivingEntity target = DeathGod.lookingAt(player, ConfigDivineProtection.USURP_RANGE.get());
        if (target == null || target == player) {
            player.displayClientMessage(Component.translatable("hahueuh.message.usurp_no_target")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        boolean uniques = ConfigDivineProtection.USURP_TAKES_UNIQUES.get();
        List<ResourceLocation> stealable = new ArrayList<>();
        for (ResourceLocation id : DivineProtections.heldBy(target)) {
            if (id.equals(PROTECTION_ID) || DivineProtections.owns(player, id)) continue;
            if (SwordSaint.PROTECTION_ID.equals(id) || OdLagna.PROTECTION_ID.equals(id)) continue;
            DivineProtections.DivineProtection candidate = DivineProtections.get(id);
            if (candidate == null || (!uniques && candidate.unique())) continue;
            stealable.add(id);
        }
        if (stealable.isEmpty()) {
            player.displayClientMessage(Component.translatable("hahueuh.message.usurp_nothing_to_take",
                    target.getName()).withStyle(ChatFormatting.RED), true);
            return;
        }

        ResourceLocation taken = stealable.get(player.getRandom().nextInt(stealable.size()));
        DivineProtections.DivineProtection protection = DivineProtections.get(taken);
        if (!DivineProtections.revokeFrom(target, taken)) {
            player.displayClientMessage(Component.translatable("hahueuh.message.usurp_nothing_to_take",
                    target.getName()).withStyle(ChatFormatting.RED), true);
            return;
        }
        DivineProtections.grant(player, taken);

        ProtectionCooldowns.start(player, HahUeuhAbilities.USURP_ABILITY,
                ConfigDivineProtection.USURP_COOLDOWN_SECONDS.getAsInt());
        player.level().playSound(null, player, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.7f, 1.4f);

        player.displayClientMessage(Component.translatable("hahueuh.message.usurp_taken",
                protection.displayName(), target.getName()).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        if (target instanceof ServerPlayer victim) {
            victim.displayClientMessage(Component.translatable("hahueuh.message.usurp_stolen_from",
                    protection.displayName(), player.getName()).withStyle(ChatFormatting.RED), false);
        }
    }
}
