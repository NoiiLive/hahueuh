package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.StatEntry;
import net.noiilive.hahueuh.network.SwordSaintGlowPayload;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class SwordSaint {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "sword_saint");

    private static final int SCAN_INTERVAL_TICKS = 20;
    private static final int VOID_RESCUE_MARGIN = 16;

    private static final List<ItemEntity> loose = new ArrayList<>();

    private SwordSaint() {}

    public static void track(ItemEntity item) {
        item.setUnlimitedLifetime();
        item.setInvulnerable(true);
        if (!loose.contains(item)) loose.add(item);
    }

    public static void forgetAll() {
        loose.clear();
    }

    public static void tickLooseSwords() {
        if (loose.isEmpty()) return;
        java.util.Iterator<ItemEntity> iterator = loose.iterator();
        while (iterator.hasNext()) {
            ItemEntity item = iterator.next();
            if (item.isRemoved() || !isDragonSword(item.getItem())) {
                iterator.remove();
                continue;
            }
            if (item.getY() >= item.level().getMinBuildHeight() - VOID_RESCUE_MARGIN) continue;
            item.setDeltaMovement(0.0, 0.0, 0.0);
            item.teleportTo(item.getX(), item.level().getMaxBuildHeight() - 1, item.getZ());
        }
    }

    public static boolean isSwordSaint(Player player) {
        return DivineProtections.has(player, PROTECTION_ID);
    }

    public static boolean isDragonSword(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof DragonSwordReidItem;
    }

    public static void onGranted(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        maxPhysicalStats(player);

        SwordSaintState state = SwordSaintState.get(server);
        if (state.swordIssued()) return;
        state.markSwordIssued();

        ItemStack sword = new ItemStack(ModItems.DRAGON_SWORD_REID.get());
        DragonSwordReidItem.setSheathed(sword, true);
        if (!player.getInventory().add(sword)) player.drop(sword, false);
        player.level().playSound(null, player, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.PLAYERS, 1.0f, 1.2f);
        player.displayClientMessage(Component.translatable("hahueuh.message.sword_saint_sword_given")
                .withStyle(ChatFormatting.GOLD), false);
    }

    public static void onLost(ServerPlayer player) {
        revertPhysicalStats(player);
        player.displayClientMessage(Component.translatable("hahueuh.message.sword_saint_stats_faded")
                .withStyle(ChatFormatting.RED), false);
    }

    private static void loseFor(MinecraftServer server, UUID holder) {
        if (holder == null) return;
        ServerPlayer online = server.getPlayerList().getPlayer(holder);
        if (online != null) DivineProtections.revoke(online, PROTECTION_ID);
    }

    public static void maxPhysicalStats(ServerPlayer player) {
        if (!ConfigPlayer.STATS_ENABLED.get()) return;
        PlayerStats.ensureRolled(player);
        for (PlayerStat stat : PlayerStat.ORDERED) {
            if (stat == PlayerStat.MAGIC) continue;
            int capacity = PlayerStats.setCapacity(player, stat, ConfigPlayer.STAT_CAPACITY_MAX.getAsInt());
            PlayerStats.setLevel(player, stat, capacity * ConfigPlayer.STAT_CAP_PER_CAPACITY.getAsInt());
        }
    }

    public static void revertPhysicalStats(ServerPlayer player) {
        if (!ConfigPlayer.STATS_ENABLED.get()) return;
        PlayerStats.ensureRolled(player);
        for (PlayerStat stat : PlayerStat.ORDERED) {
            if (stat == PlayerStat.MAGIC) continue;
            StatEntry entry = PlayerStats.get(player, stat);
            PlayerStats.setLevel(player, stat,
                    PlayerStats.rollBaseLevel(player.getRandom(), entry.proficiency(), entry.capacity()));
        }
    }

    private static ServerPlayer pickSuccessor(MinecraftServer server, UUID exclude) {
        List<ServerPlayer> candidates = new ArrayList<>();
        for (ServerPlayer candidate : server.getPlayerList().getPlayers()) {
            if (candidate.getUUID().equals(exclude)) continue;
            if (DivineProtections.barredByWitchFactor(candidate)) continue;
            candidates.add(candidate);
        }
        if (candidates.isEmpty()) return null;
        return candidates.get(server.overworld().getRandom().nextInt(candidates.size()));
    }

    public static void onHolderDeath(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || !player.level().getLevelData().isHardcore()) return;
        if (!isSwordSaint(player)) return;

        ServerPlayer successor = pickSuccessor(server, player.getUUID());
        if (successor == null) {
            DivineProtectionOwners.get(server).clearOwner(PROTECTION_ID, player.getUUID());
            DivineProtections.revoke(player, PROTECTION_ID);
            return;
        }
        BlockPos where = player.blockPosition();
        transfer(server, successor, player.getUUID());
        reportSwordLocation(successor, player.level().dimension().location(), where);
    }

    public static void tickTransfer(MinecraftServer server) {
        if (server.getTickCount() % SCAN_INTERVAL_TICKS != 0) return;
        if (!ConfigDivineProtection.ENABLED.get()) return;
        double chance = ConfigDivineProtection.SWORD_SAINT_TRANSFER_CHANCE.get();
        if (chance <= 0.0) return;
        UUID holder = DivineProtectionOwners.get(server).ownerOf(PROTECTION_ID);

        double perScan = 1.0 - Math.pow(1.0 - chance / 100.0, SCAN_INTERVAL_TICKS);
        if (server.overworld().getRandom().nextDouble() >= perScan) return;

        ServerPlayer successor = pickSuccessor(server, holder);
        if (successor == null) return;
        transfer(server, successor, holder);
    }

    private static void transfer(MinecraftServer server, ServerPlayer successor, UUID previous) {
        loseFor(server, previous);
        DivineProtectionOwners.get(server).setOwner(PROTECTION_ID, successor.getUUID());
        List<ResourceLocation> held = DivineProtections.held(successor);
        if (!held.contains(PROTECTION_ID)) {
            held.add(PROTECTION_ID);
            DivineProtections.set(successor, held);
        }
        successor.displayClientMessage(Component.translatable("hahueuh.message.sword_saint_inherited")
                .withStyle(ChatFormatting.GOLD), false);
    }

    private static void reportSwordLocation(ServerPlayer successor, ResourceLocation dimension, BlockPos pos) {
        successor.displayClientMessage(Component.translatable("hahueuh.message.sword_saint_sword_at",
                        pos.getX(), pos.getY(), pos.getZ(), dimension.toString())
                .withStyle(ChatFormatting.YELLOW), false);
    }

    public static boolean isPhysicalAttack(DamageSource source) {
        Entity causer = source.getEntity();
        Entity direct = source.getDirectEntity();
        if (causer == null || direct == null || direct != causer) return false;
        if (!(causer instanceof LivingEntity)) return false;
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return false;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return false;
        if (source.is(DamageTypeTags.IS_FIRE)) return false;
        if (source.is(DamageTypeTags.BYPASSES_ARMOR)) return false;
        return !source.is(DamageTypes.MAGIC) && !source.is(DamageTypes.INDIRECT_MAGIC)
                && !source.is(DamageTypes.SONIC_BOOM) && !source.is(DamageTypes.THORNS);
    }

    public static boolean takeBackFrom(ServerPlayer saint, LivingEntity carrier) {
        ItemStack taken = ItemStack.EMPTY;
        if (carrier instanceof Player carrierPlayer) {
            for (int slot = 0; slot < carrierPlayer.getInventory().getContainerSize(); slot++) {
                ItemStack stack = carrierPlayer.getInventory().getItem(slot);
                if (!isDragonSword(stack)) continue;
                taken = stack;
                carrierPlayer.getInventory().setItem(slot, ItemStack.EMPTY);
                break;
            }
        } else {
            for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                ItemStack stack = carrier.getItemBySlot(slot);
                if (!isDragonSword(stack)) continue;
                taken = stack.copy();
                carrier.setItemSlot(slot, ItemStack.EMPTY);
                break;
            }
        }
        if (taken.isEmpty()) return false;

        if (!saint.getInventory().add(taken)) saint.drop(taken, false);
        saint.level().playSound(null, saint, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0f, 0.8f);
        saint.displayClientMessage(Component.translatable("hahueuh.message.sword_saint_reclaimed",
                carrier.getName()).withStyle(ChatFormatting.GOLD), true);
        return true;
    }

    public static void tickGlow(MinecraftServer server) {
        if (server.getTickCount() % SCAN_INTERVAL_TICKS != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!isSwordSaint(player)) continue;
            PacketDistributor.sendToPlayer(player, new SwordSaintGlowPayload(scanForSword(player)));
        }
    }

    private static List<Integer> scanForSword(ServerPlayer saint) {
        List<Integer> ids = new ArrayList<>();
        ServerLevel level = saint.serverLevel();
        double radius = ConfigDivineProtection.SWORD_SAINT_GLOW_RADIUS.get();
        AABB box = saint.getBoundingBox().inflate(radius);

        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box, e -> isDragonSword(e.getItem()))) {
            ids.add(item.getId());
        }
        for (LivingEntity carrier : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != saint && carries(e))) {
            ids.add(carrier.getId());
        }
        return ids;
    }

    public static boolean carries(LivingEntity entity) {
        if (entity instanceof Player player) {
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                if (isDragonSword(player.getInventory().getItem(slot))) return true;
            }
            return false;
        }
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (isDragonSword(entity.getItemBySlot(slot))) return true;
        }
        return false;
    }
}
