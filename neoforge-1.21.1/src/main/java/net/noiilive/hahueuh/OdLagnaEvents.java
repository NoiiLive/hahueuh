package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class OdLagnaEvents {

    private static final int SCAN_INTERVAL_TICKS = 20;

    private static final java.util.Map<java.util.UUID, Integer> consecutiveHits =
            new java.util.concurrent.ConcurrentHashMap<>();

    public static void forgetAll() {
        consecutiveHits.clear();
    }

    @SubscribeEvent
    public void onBonemeal(net.neoforged.neoforge.event.entity.player.BonemealEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            OdLagna.award(player, Vegetation.PROTECTION_ID);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (event.getEntity() instanceof ServerPlayer victim && OdLagna.heldBy(victim)) {
            OdLagna.award(victim, SheddingBlood.PROTECTION_ID);
            if (source.getEntity() != null) {
                OdLagna.award(victim, Initiative.PROTECTION_ID);
                if (consecutiveHits.merge(victim.getUUID(), 1, Integer::sum) >= 2) {
                    OdLagna.award(victim, SecondComing.PROTECTION_ID);
                }
            }
            if (source.is(DamageTypeTags.IS_PROJECTILE)) OdLagna.award(victim, ArrowEvasion.PROTECTION_ID);
            if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION)) {
                OdLagna.award(victim, Fireplay.PROTECTION_ID);
            }
            if (source.is(DamageTypeTags.IS_FALL)) OdLagna.award(victim, AirDashing.PROTECTION_ID);
            if (source.is(DamageTypes.LIGHTNING_BOLT)) OdLagna.award(victim, LightningCloud.PROTECTION_ID);
        }
        if (source.getEntity() instanceof ServerPlayer striker && OdLagna.heldBy(striker)) {
            consecutiveHits.remove(striker.getUUID());
            ItemStack held = striker.getMainHandItem();
            if (held.isEmpty()) {
                OdLagna.award(striker, StatMastery.UNARMED_COMBAT_ID);
            } else if (StatEffects.isWeapon(held)) {
                OdLagna.award(striker, StatMastery.WEAPON_GOD_ID);
                if (held.getItem() instanceof net.minecraft.world.item.SwordItem
                        || SwordSaint.isDragonSword(held)) {
                    OdLagna.award(striker, SwordSaint.PROTECTION_ID);
                }
            }
            if (source.is(DamageTypeTags.IS_PROJECTILE)) {
                OdLagna.award(striker, ArrowStriking.PROTECTION_ID);
            }
        }
    }

    @SubscribeEvent
    public void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !OdLagna.heldBy(player)) return;
        MobEffectInstance instance = event.getEffectInstance();
        if (instance == null) return;
        if (Detoxification.listed(instance.getEffect().value())) {
            OdLagna.award(player, Detoxification.PROTECTION_ID);
        }
        if (AntiMalignance.listed(instance.getEffect().value())) {
            OdLagna.award(player, AntiMalignance.PROTECTION_ID);
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            OdLagna.award(player, Phoenix.PROTECTION_ID);
        }
    }

    @SubscribeEvent
    public void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getPlacedBlock().getBlock() instanceof net.minecraft.world.level.block.CropBlock
                || event.getPlacedBlock().getBlock() instanceof net.minecraft.world.level.block.StemBlock
                || event.getPlacedBlock().getBlock() instanceof net.minecraft.world.level.block.SaplingBlock) {
            OdLagna.award(player, Vegetation.PROTECTION_ID);
        }
    }

    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getCrafting().has(net.minecraft.core.component.DataComponents.FOOD)) {
            OdLagna.award(player, BlessedFood.FLAVOR_KING_ID);
        }
    }

    @SubscribeEvent
    public void onItemSmelted(PlayerEvent.ItemSmeltedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getSmelting().has(net.minecraft.core.component.DataComponents.FOOD)) {
            OdLagna.award(player, BlessedFood.ROASTED_FOOD_ID);
        }
    }

    @SubscribeEvent
    public void onChat(ServerChatEvent event) {
        OdLagna.award(event.getPlayer(), Telepathy.PROTECTION_ID);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % SCAN_INTERVAL_TICKS != 0) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (OdLagna.heldBy(player)) tickAmbient(player);
        }
    }

    private static void tickAmbient(ServerPlayer player) {
        if (player.isSprinting()) OdLagna.award(player, SwiftRunning.PROTECTION_ID);
        if (player.isInWater()) OdLagna.award(player, Lakes.PROTECTION_ID);
        if (player.getY() >= Clouds.cloudLevel()) OdLagna.award(player, Clouds.PROTECTION_ID);
        if (player.getVehicle() instanceof net.minecraft.world.entity.animal.Animal) {
            OdLagna.award(player, RidingAnimals.PROTECTION_ID);
        }
        if (nearProtectionHolder(player)) OdLagna.award(player, Judgement.PROTECTION_ID);
    }

    private static boolean nearProtectionHolder(ServerPlayer player) {
        double range = ConfigDivineProtection.OD_LAGNA_JUDGEMENT_RANGE.get();
        if (range <= 0.0) return false;
        for (LivingEntity other : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range), e -> e != player && e.isAlive())) {
            if (!DivineProtections.heldBy(other).isEmpty()) return true;
        }
        return false;
    }

    public static void onStatExperience(ServerPlayer player) {
        OdLagna.award(player, Training.PROTECTION_ID);
    }
}
