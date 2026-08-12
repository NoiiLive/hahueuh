package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class Judgement {

    public static final ResourceLocation PROTECTION_ID = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "judgement");

    private Judgement() {}

    public static void handleJudge(ServerPlayer player) {
        if (!DivineProtections.owns(player, PROTECTION_ID)) return;
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.JUDGE_ABILITY)) return;

        LivingEntity target = DeathGod.lookingAt(player, ConfigDivineProtection.JUDGE_RANGE.get());
        if (target == null) {
            player.displayClientMessage(Component.translatable("hahueuh.message.judge_no_target")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        ProtectionCooldowns.start(player, HahUeuhAbilities.JUDGE_ABILITY, ConfigDivineProtection.JUDGE_COOLDOWN_SECONDS.getAsInt());
        player.level().playSound(null, player, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.0f);

        List<ResourceLocation> held = DivineProtections.heldBy(target);
        if (held.isEmpty()) {
            player.displayClientMessage(Component.translatable("hahueuh.message.judge_none",
                    target.getName()).withStyle(ChatFormatting.GRAY), false);
            return;
        }

        player.displayClientMessage(Component.translatable("hahueuh.message.judge_header",
                target.getName(), held.size()).withStyle(ChatFormatting.AQUA), false);
        for (ResourceLocation id : held) {
            DivineProtections.DivineProtection protection = DivineProtections.get(id);
            DivineProtectionRarity rarity = DivineProtections.rarityOf(id);
            Component name = target instanceof ServerPlayer judgedPlayer
                    ? DivineProtections.displayNameFor(judgedPlayer, id)
                    : (protection == null ? Component.literal(id.toString()) : protection.displayName());
            player.displayClientMessage(Component.translatable("hahueuh.message.judge_entry", name,
                            rarity == null ? Component.literal("-") : Component.translatable(rarity.translationKey))
                    .withStyle(rarity == null ? ChatFormatting.GRAY : rarity.colour), false);
        }
    }
}
