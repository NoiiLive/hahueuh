package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Moves Puck between his anchor and the world.
 *
 * <p>He is never two things at once: summoning removes nothing from the crystal but marks it, and
 * recalling discards the entity. His mana always lives on the anchor, so dismissing him can never
 * lose it -- and because he only regenerates inside, being out costs him.
 */
public final class PuckAnchor {

    private PuckAnchor() {
    }

    /** The carried anchor holding Puck, or null. */
    public static ItemStack findAnchor(Player player) {
        for (ItemStack stack : SpiritAnchor.carriedAnchors(player)) {
            SpiritAnchorData data = SpiritAnchor.read(stack);
            if (data != null && data.named() == NamedSpirit.PUCK) return stack;
        }
        return null;
    }

    public static PuckEntity findSummoned(Player player) {
        if (!(player.level() instanceof ServerLevel level)) return null;
        for (PuckEntity puck : level.getEntitiesOfClass(PuckEntity.class,
                player.getBoundingBox().inflate(128.0),
                p -> p.isAlive() && p.isOwnedBy(player))) {
            return puck;
        }
        return null;
    }

    /** Right-clicking a Puck anchor summons him, or sends him back if he is already out. */
    public static boolean toggle(ServerPlayer player, ItemStack anchor) {
        SpiritAnchorData data = SpiritAnchor.read(anchor);
        if (data == null || data.named() != NamedSpirit.PUCK) return false;

        PuckEntity existing = findSummoned(player);
        if (existing != null) {
            recall(existing, player);
            return true;
        }
        return summon(player);
    }

    public static boolean summon(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return false;
        PuckEntity puck = ModEntities.PUCK.get().create(level);
        if (puck == null) return false;
        puck.moveTo(player.getX(), player.getY() + 1.0, player.getZ(), player.getYRot(), 0.0f);
        puck.tame(player);
        puck.setFlyingPose(true);
        level.addFreshEntity(puck);
        spawnFormingParticles(level, puck.getX(), puck.getY() + 0.3, puck.getZ());
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "hahueuh.message.puck_summoned")
                .withStyle(net.minecraft.ChatFormatting.GOLD), true);
        return true;
    }

    public static void recall(PuckEntity puck, Player player) {
        if (puck.level() instanceof ServerLevel level) {
            spawnFormingParticles(level, puck.getX(), puck.getY() + 0.3, puck.getZ());
        }
        puck.beginDissolve();
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "hahueuh.message.puck_recalled")
                    .withStyle(net.minecraft.ChatFormatting.GRAY), true);
        }
    }

    /**
     * A puff of spirit motes across all three tiers, so a summon reads as a body condensing out of
     * mana and a recall as it dissolving back. Spawned at the entity, not the player, so a recall
     * marks where he actually was rather than where you are standing.
     */
    private static void spawnFormingParticles(ServerLevel level, double x, double y, double z) {
        for (SpiritRank rank : SpiritRank.values()) {
            level.sendParticles(ModParticles.get(rank, MagicSchool.WATER),
                    x, y, z, 5, 0.12, 0.18, 0.12, 0.01);
        }
    }

    /** Puck draws on the atmosphere only from inside his anchor, so being summoned stalls his refill. */
    public static boolean isHome(Player player) {
        return findSummoned(player) == null;
    }
}
