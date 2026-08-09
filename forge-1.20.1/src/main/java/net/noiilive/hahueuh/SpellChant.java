package net.noiilive.hahueuh;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class SpellChant {

    private SpellChant() {
    }

    private static final double LOCAL_RADIUS = 64.0;

    /**
     * Announces a cast as chat, from a player or a spirit alike. With chantLocalOnly the message
     * reaches only players within {@value #LOCAL_RADIUS} blocks in the caster's own dimension, which
     * keeps a busy server's chat readable; switching it off restores a server-wide announcement.
     */
    public static void broadcast(Entity caster, ResourceLocation spellId) {
        MinecraftServer server = caster.getServer();
        if (server == null) return;

        Component message = Component.literal("<").append(caster.getDisplayName()).append("> ")
                .append(Component.translatable("hahueuh.ability." + spellId.getPath())).append("!");

        if (!ConfigMagic.CHANT_LOCAL_ONLY.get()) {
            server.getPlayerList().broadcastSystemMessage(message, false);
            return;
        }

        double radiusSqr = LOCAL_RADIUS * LOCAL_RADIUS;
        for (ServerPlayer listener : server.getPlayerList().getPlayers()) {
            if (listener.level() != caster.level()) continue;
            if (listener.distanceToSqr(caster) > radiusSqr) continue;
            listener.sendSystemMessage(message);
        }
    }
}
