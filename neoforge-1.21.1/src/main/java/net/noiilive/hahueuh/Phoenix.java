package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.noiilive.hahueuh.network.PhoenixReviveOpenPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Phoenix {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "phoenix");

    private static final Set<UUID> reviving = ConcurrentHashMap.newKeySet();

    private Phoenix() {}

    public static boolean heldBy(net.minecraft.world.entity.LivingEntity entity) {
        return DivineProtections.has(entity, PROTECTION_ID);
    }

    public static boolean tryReviveMob(net.minecraft.world.entity.Mob mob) {
        if (!heldBy(mob) || !(mob.level() instanceof ServerLevel level)) return false;
        if (!OdLagna.heldBy(mob) && !MobProtections.consume(mob, PROTECTION_ID)) return false;

        mob.setHealth(mob.getMaxHealth());
        mob.clearFire();
        mob.setTicksFrozen(0);
        mob.resetFallDistance();
        level.sendParticles(ParticleTypes.FLAME,
                mob.getX(), mob.getY() + mob.getBbHeight() * 0.5, mob.getZ(),
                60, 0.5, 0.8, 0.5, 0.08);
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 0.8f);
        return true;
    }

    public static boolean isReviving(UUID uuid) {
        return reviving.contains(uuid);
    }

    public static void forgetAll() {
        reviving.clear();
    }

    public static void ensureNext(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        PhoenixState state = PhoenixState.get(server);
        if (state.countFor(player.getUUID()) < 1) state.setCount(player.getUUID(), 1);
    }

    public static int nextCount(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        return server == null ? 0 : PhoenixState.get(server).countFor(player.getUUID());
    }

    public static Component displayName(ServerPlayer player) {
        MutableComponent name = Component.translatable("hahueuh.divine_protection.phoenix");
        int count = nextCount(player);
        for (int i = 0; i < count; i++) {
            name = name.append(Component.translatable(i == 0
                    ? "hahueuh.divine_protection.phoenix.next"
                    : "hahueuh.divine_protection.phoenix.next_more"));
        }
        return name;
    }

    public static boolean tryRevive(ServerPlayer player) {
        OdLagna.award(player, PROTECTION_ID);
        if (!heldBy(player) || !reviving.add(player.getUUID())) return false;

        player.setHealth(player.getMaxHealth());
        clearHarmfulEffects(player);
        player.clearFire();
        player.setAirSupply(player.getMaxAirSupply());
        player.setTicksFrozen(0);
        player.resetFallDistance();
        player.setInvulnerable(true);

        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.FLAME,
                player.getX(), player.getY() + player.getBbHeight() * 0.5, player.getZ(),
                60, 0.5, 0.8, 0.5, 0.08);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 0.8f);

        BlockPos spawn = spawnFor(player);
        PacketDistributor.sendToPlayer(player,
                new PhoenixReviveOpenPayload(spawn.getX(), spawn.getY(), spawn.getZ()));
        return true;
    }

    private static void clearHarmfulEffects(ServerPlayer player) {
        List<MobEffectInstance> harmful = new ArrayList<>();
        for (MobEffectInstance instance : player.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) harmful.add(instance);
        }
        for (MobEffectInstance instance : harmful) player.removeEffect(instance.getEffect());
    }

    private static BlockPos spawnFor(ServerPlayer player) {
        BlockPos respawn = player.getRespawnPosition();
        if (respawn != null) return respawn;
        return player.serverLevel().getSharedSpawnPos();
    }

    public static void resolveRevive(ServerPlayer player, int x, int y, int z) {
        if (!reviving.remove(player.getUUID())) return;
        player.setInvulnerable(false);

        ServerLevel level = player.serverLevel();
        int clampedY = Math.clamp(y, level.getMinBuildHeight(), level.getMaxBuildHeight() - 1);
        player.teleportTo(level, x + 0.5, clampedY, z + 0.5, player.getYRot(), player.getXRot());
        player.resetFallDistance();
        consume(player);
    }

    public static void resolveWhereTheyStand(ServerPlayer player) {
        if (!reviving.contains(player.getUUID())) return;
        BlockPos here = player.blockPosition();
        resolveRevive(player, here.getX(), here.getY(), here.getZ());
    }

    private static void consume(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        PhoenixState state = PhoenixState.get(server);

        if (OdLagna.heldBy(player)
                || player.getRandom().nextDouble() * 100.0 < ConfigDivineProtection.PHOENIX_NEXT_CHANCE.get()) {
            state.setCount(player.getUUID(), state.countFor(player.getUUID()) + 1);
            player.displayClientMessage(Component.translatable("hahueuh.message.phoenix_rekindled",
                    displayName(player)).withStyle(ChatFormatting.GOLD), false);
            return;
        }

        state.setCount(player.getUUID(), 0);
        DivineProtections.revoke(player, PROTECTION_ID);
        player.displayClientMessage(Component.translatable("hahueuh.message.phoenix_spent")
                .withStyle(ChatFormatting.RED), false);
    }
}
