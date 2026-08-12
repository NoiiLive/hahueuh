package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.noiilive.hahueuh.magic.Spell;
import net.noiilive.hahueuh.magic.SpellRegistry;
import net.noiilive.hahueuh.network.AbilityCooldownPayload;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class AbilityCooldownResync {

    private record Source(ResourceLocation ability, Supplier<Map<UUID, Integer>> capture,
                          Consumer<Map<UUID, Integer>> restore) {}

    private static final Source[] SOURCES = {
            new Source(HahUeuhAbilities.LIONS_HEART_ABILITY, () -> HahUeuh.LIONS_HEART.captureCooldownRemaining(),
                    map -> HahUeuh.LIONS_HEART.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.LITTLE_KING_ABILITY, () -> HahUeuh.LITTLE_KING.captureCooldownRemaining(),
                    map -> HahUeuh.LITTLE_KING.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.MATERIAL_PHASE_ABILITY, () -> HahUeuh.MATERIAL_PHASE.captureCooldownRemaining(),
                    map -> HahUeuh.MATERIAL_PHASE.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.OBJECT_FREEZE_ABILITY, () -> HahUeuh.OBJECT_FREEZE.captureCooldownRemaining(),
                    map -> HahUeuh.OBJECT_FREEZE.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.ALLY_TRACKER_ABILITY, () -> HahUeuh.ALLY_TRACKER.captureCooldownRemaining(),
                    map -> HahUeuh.ALLY_TRACKER.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.BASE_SHIFT_ABILITY, () -> HahUeuh.BASE_SHIFT.captureCooldownRemaining(),
                    map -> HahUeuh.BASE_SHIFT.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.SECOND_SHIFT_ABILITY, () -> HahUeuh.SECOND_SHIFT.captureCooldownRemaining(),
                    map -> HahUeuh.SECOND_SHIFT.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.BOOK_OF_WISDOM_ABILITY, () -> HahUeuh.BOOK_OF_WISDOM.captureCooldownRemaining(),
                    map -> HahUeuh.BOOK_OF_WISDOM.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.MENTAL_OVERLOAD_ABILITY, () -> HahUeuh.MENTAL_OVERLOAD.captureCooldownRemaining(),
                    map -> HahUeuh.MENTAL_OVERLOAD.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.VISION_OF_DANGER_ABILITY, () -> HahUeuh.VISION_OF_DANGER.captureCooldownRemaining(),
                    map -> HahUeuh.VISION_OF_DANGER.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.VISION_OF_LIFE_ABILITY, () -> HahUeuh.VISION_OF_LIFE.captureCooldownRemaining(),
                    map -> HahUeuh.VISION_OF_LIFE.restoreCooldownRemaining(map)),
            new Source(HahUeuhAbilities.FINGER_GRANT_ABILITY, () -> HahUeuh.FINGER_GRANT.captureCooldownRemaining(),
                    map -> HahUeuh.FINGER_GRANT.restoreCooldownRemaining(map)),
    };

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) resend(player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) resend(player);
    }

    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) resend(player);
    }

    public static void clearAllFor(ServerPlayer player) {
        UUID uuid = player.getUUID();
        for (Source source : SOURCES) {
            Map<UUID, Integer> remaining;
            try {
                remaining = source.capture().get();
            } catch (Exception e) {
                continue;
            }
            if (remaining.remove(uuid) == null) continue;
            source.restore().accept(remaining);
        }

        Map<UUID, Map<ResourceLocation, Integer>> spells = HahUeuh.SPELL_CASTING.captureCooldownRemaining();
        if (spells.remove(uuid) != null) HahUeuh.SPELL_CASTING.restoreCooldownRemaining(spells);

        ProtectionCooldowns.clearFor(player);
    }

    public static void resend(ServerPlayer player) {
        ProtectionCooldowns.resend(player);
        TemporaryStats.sync(player);
        SwiftRunning.syncTo(player);
        UUID uuid = player.getUUID();
        for (Source source : SOURCES) {
            int remaining;
            try {
                remaining = source.capture().get().getOrDefault(uuid, 0);
            } catch (Exception e) {
                continue;
            }
            if (remaining > 0) {
                PacketDistributor.sendToPlayer(player, new AbilityCooldownPayload(source.ability(), remaining));
            }
        }

        Map<UUID, Map<ResourceLocation, Integer>> spells = HahUeuh.SPELL_CASTING.captureCooldownRemaining();
        Map<ResourceLocation, Integer> mine = spells.get(uuid);
        if (mine == null) return;
        for (Spell spell : SpellRegistry.all()) {
            int remaining = mine.getOrDefault(spell.cooldownId(), 0);
            if (remaining > 0) {
                PacketDistributor.sendToPlayer(player, new AbilityCooldownPayload(spell.cooldownId(), remaining));
            }
        }
    }
}
