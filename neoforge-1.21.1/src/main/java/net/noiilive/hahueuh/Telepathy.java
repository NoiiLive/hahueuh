package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class Telepathy {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "telepathy");

    private static final int MAX_LENGTH = 256;

    private Telepathy() {}

    public static void send(ServerPlayer sender, String targetName, String message) {
        MinecraftServer server = sender.getServer();
        if (server == null) return;
        if (!DivineProtections.owns(sender, PROTECTION_ID)) {
            sender.displayClientMessage(Component.translatable("hahueuh.message.telepathy_missing")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        String trimmed = message == null ? "" : message.trim();
        if (trimmed.isEmpty()) return;
        if (trimmed.length() > MAX_LENGTH) trimmed = trimmed.substring(0, MAX_LENGTH);

        ServerPlayer target = server.getPlayerList().getPlayerByName(targetName);
        if (target == null) {
            sender.displayClientMessage(Component.translatable("hahueuh.message.telepathy_no_target")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        if (target == sender) {
            sender.displayClientMessage(Component.translatable("hahueuh.message.telepathy_self")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        if (!ProtectionCooldowns.ready(sender, HahUeuhAbilities.TELEPATHY_ABILITY)) return;
        ProtectionCooldowns.start(sender, HahUeuhAbilities.TELEPATHY_ABILITY,
                ConfigDivineProtection.TELEPATHY_COOLDOWN_SECONDS.getAsInt());

        Component body = Component.literal(trimmed);
        target.sendSystemMessage(Component.translatable("hahueuh.message.telepathy_incoming",
                sender.getName(), body).withStyle(ChatFormatting.LIGHT_PURPLE));
        sender.sendSystemMessage(Component.translatable("hahueuh.message.telepathy_outgoing",
                target.getName(), body).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
