package net.noiilive.hahueuh;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;

public final class DivineProtections {

    private static final String HELD_KEY = "Held";
    private static final String ROLLED_KEY = "Rolled";
    private static final String DISABLED_KEY = "Disabled";
    private static final String DEEDS_KEY = "Deeds";

    private static final Map<ResourceLocation, DivineProtection> REGISTRY = new LinkedHashMap<>();

    private DivineProtections() {}

    public record DivineProtection(ResourceLocation id, String translationKey, boolean hasActiveSkills) {

        public boolean unique() {
            if (SwordSaint.PROTECTION_ID.equals(id)) return true;
            String key = id.toString();
            for (String listed : ConfigDivineProtection.UNIQUE_PROTECTIONS.get()) {
                if (key.equals(listed)) return true;
            }
            return false;
        }

        public Component displayName() {
            return Component.translatable(translationKey);
        }

        public String shortTranslationKey() {
            return translationKey + ".short";
        }

        public ResourceLocation authorityId() {
            return new ResourceLocation(HahUeuh.MODID, "protection_" + id.getPath());
        }
    }

    public static void register(ResourceLocation id, boolean hasActiveSkills) {
        REGISTRY.put(id, new DivineProtection(id, "hahueuh.divine_protection." + id.getPath(), hasActiveSkills));
    }

    public static DivineProtection get(ResourceLocation id) {
        return REGISTRY.get(id);
    }

    public static List<DivineProtection> all() {
        return List.copyOf(REGISTRY.values());
    }

    public static void registerAll() {
        REGISTRY.clear();
        register(Telepathy.PROTECTION_ID, true);
        register(DeathGod.PROTECTION_ID, true);
        register(SwordSaint.PROTECTION_ID, false);
        register(Sorcery.PROTECTION_ID, false);
        register(Usurpation.PROTECTION_ID, true);
        register(GatheringSpirits.PROTECTION_ID, false);
        register(Judgement.PROTECTION_ID, true);
        register(RidingAnimals.PROTECTION_ID, false);
        register(LightningCloud.PROTECTION_ID, false);
        register(BlessedFood.ROASTED_FOOD_ID, false);
        register(BlessedFood.FLAVOR_KING_ID, false);
        register(Lakes.PROTECTION_ID, false);
        register(Clouds.PROTECTION_ID, false);
        register(AirDashing.PROTECTION_ID, true);
        register(Phoenix.PROTECTION_ID, false);
        register(SwiftRunning.PROTECTION_ID, false);
        register(Training.PROTECTION_ID, true);
        register(Fireplay.PROTECTION_ID, false);
        register(ArrowStriking.PROTECTION_ID, false);
        register(ArrowEvasion.PROTECTION_ID, false);
        register(Vegetation.PROTECTION_ID, true);
        register(Detoxification.PROTECTION_ID, false);
        register(SheddingBlood.PROTECTION_ID, false);
        register(Instruction.PROTECTION_ID, true);
        register(StatMastery.UNARMED_COMBAT_ID, false);
        register(StatMastery.WEAPON_GOD_ID, false);
        register(Celestial.SUN_ID, false);
        register(Celestial.MOON_ID, false);
        register(Initiative.PROTECTION_ID, false);
        register(FirstSight.PROTECTION_ID, false);
        register(SecondComing.PROTECTION_ID, false);
        register(AntiMalignance.PROTECTION_ID, false);
        register(OdLagna.PROTECTION_ID, true);
        for (MagicSchool school : MagicSchool.ELEMENTS) register(school.affinityProtectionId(), false);
    }

    public static DivineProtectionRarity rarityOf(ResourceLocation id) {
        String key = id.toString();
        for (DivineProtectionRarity rarity : DivineProtectionRarity.values()) {
            for (String listed : rarity.configuredIds()) {
                if (key.equals(listed)) return rarity;
            }
        }
        return null;
    }

    private static List<ResourceLocation> poolFor(DivineProtectionRarity rarity, List<ResourceLocation> exclude,
                                                  MinecraftServer server, boolean forMob) {
        List<ResourceLocation> out = new ArrayList<>();
        for (String listed : rarity.configuredIds()) {
            ResourceLocation id = ResourceLocation.tryParse(listed);
            DivineProtection protection = id == null ? null : REGISTRY.get(id);
            if (protection == null || exclude.contains(id)) continue;
            if (forMob && SwordSaint.PROTECTION_ID.equals(id)) continue;
            if (protection.unique() && server != null
                    && DivineProtectionOwners.get(server).ownerOf(id) != null) continue;
            if (!out.contains(id)) out.add(id);
        }
        return out;
    }

    private static ResourceLocation pick(RandomSource random, List<ResourceLocation> exclude, MinecraftServer server,
                                         boolean forMob) {
        List<DivineProtectionRarity> tiers = new ArrayList<>();
        List<List<ResourceLocation>> pools = new ArrayList<>();
        double total = 0.0;
        for (DivineProtectionRarity rarity : DivineProtectionRarity.values()) {
            double weight = rarity.weight();
            if (weight <= 0.0) continue;
            List<ResourceLocation> pool = poolFor(rarity, exclude, server, forMob);
            if (pool.isEmpty()) continue;
            tiers.add(rarity);
            pools.add(pool);
            total += weight;
        }
        if (tiers.isEmpty()) return null;

        double roll = random.nextDouble() * total;
        for (int i = 0; i < tiers.size(); i++) {
            roll -= tiers.get(i).weight();
            if (roll <= 0.0) {
                List<ResourceLocation> pool = pools.get(i);
                return pool.get(random.nextInt(pool.size()));
            }
        }
        List<ResourceLocation> pool = pools.get(pools.size() - 1);
        return pool.get(random.nextInt(pool.size()));
    }

    public static List<ResourceLocation> roll(RandomSource random, MinecraftServer server) {
        return roll(random, server, false, 100.0 - ConfigDivineProtection.NONE_CHANCE.get());
    }

    public static List<ResourceLocation> roll(RandomSource random, MinecraftServer server,
                                              boolean forMob, double firstChance) {
        List<ResourceLocation> granted = new ArrayList<>();
        if (!ConfigDivineProtection.ENABLED.get()) return granted;

        double chance = firstChance;
        double decay = ConfigDivineProtection.EXTRA_ROLL_DECAY.get();
        while (chance > 0.0) {
            if (random.nextDouble() * 100.0 >= chance) break;
            ResourceLocation picked = pick(random, granted, server, forMob);
            if (picked == null) break;
            granted.add(picked);
            chance -= decay;
        }
        return granted;
    }

    public static boolean barredByWitchFactor(Player player) {
        return HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().hasAnyWitchFactor(player.getUUID());
    }

    public static void stripForWitchFactor(net.minecraft.world.entity.LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            stripForWitchFactor(player);
            return;
        }
        if (entity instanceof net.minecraft.world.entity.Mob mob) MobProtections.clear(mob);
    }

    public static void stripForWitchFactor(ServerPlayer player) {
        List<ResourceLocation> current = held(player);
        if (current.isEmpty()) return;
        set(player, List.of());
        for (ResourceLocation id : current) {
            DivineProtection protection = REGISTRY.get(id);
            if (protection == null) continue;
            player.displayClientMessage(Component.translatable(
                            "hahueuh.message.divine_protection_burned_away", protection.displayName())
                    .withStyle(net.minecraft.ChatFormatting.DARK_PURPLE), false);
        }
    }

    public static void ensureRolled(ServerPlayer player) {
        if (!ConfigDivineProtection.ENABLED.get()) return;
        CompoundTag tag = net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections();
        if (tag.getBoolean(ROLLED_KEY)) return;

        List<ResourceLocation> granted = barredByWitchFactor(player)
                ? List.of()
                : roll(player.getRandom(), player.getServer());
        set(player, granted);

        announce(player, granted);
    }

    private static void announce(ServerPlayer player, List<ResourceLocation> granted) {
        for (ResourceLocation id : granted) {
            DivineProtection protection = get(id);
            if (protection == null) continue;
            DivineProtectionRarity rarity = rarityOf(id);
            player.displayClientMessage(Component.translatable("hahueuh.message.divine_protection_granted",
                            protection.displayName().copy().withStyle(
                                    rarity == null ? net.minecraft.ChatFormatting.WHITE : rarity.colour))
                    .withStyle(net.minecraft.ChatFormatting.GRAY), false);
        }
    }

    public static List<ResourceLocation> heldIn(CompoundTag tag) {
        ListTag list = tag.getList(HELD_KEY, Tag.TAG_STRING);
        List<ResourceLocation> out = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) out.add(id);
        }
        return out;
    }

    public static List<ResourceLocation> held(Player player) {
        return heldIn(net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections());
    }

    public static Component displayNameFor(net.minecraft.world.entity.LivingEntity player, ResourceLocation id) {
        if (Phoenix.PROTECTION_ID.equals(id) && player instanceof ServerPlayer holder) {
            return Phoenix.displayName(holder);
        }
        DivineProtection protection = REGISTRY.get(id);
        return protection == null ? Component.literal(id.toString()) : protection.displayName();
    }

    public static boolean hasIn(CompoundTag tag, ResourceLocation id) {
        String key = id.toString();
        ListTag list = tag.getList(HELD_KEY, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            if (key.equals(list.getString(i))) return true;
        }
        return false;
    }

    public static boolean owns(Player player, ResourceLocation id) {
        return hasIn(net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections(), id);
    }

    public static boolean has(Player player, ResourceLocation id) {
        return owns(player, id) && !isDisabled(player, id);
    }

    public static boolean has(net.minecraft.world.entity.LivingEntity entity, ResourceLocation id) {
        if (entity instanceof Player player) return has(player, id);
        return MobProtections.has(entity, id);
    }

    public static boolean owns(net.minecraft.world.entity.LivingEntity entity, ResourceLocation id) {
        if (entity instanceof Player player) return owns(player, id);
        return MobProtections.has(entity, id);
    }

    public static List<ResourceLocation> heldBy(net.minecraft.world.entity.LivingEntity entity) {
        if (entity instanceof Player player) return held(player);
        return MobProtections.held(entity);
    }

    public static boolean grantTo(net.minecraft.world.entity.LivingEntity entity, ResourceLocation id) {
        if (entity instanceof Player player) return grant(player, id);
        if (!(entity instanceof net.minecraft.world.entity.Mob mob)) return false;
        if (SwordSaint.PROTECTION_ID.equals(id)) return false;
        if (MobProtections.has(mob, id)) return false;
        MobProtections.add(mob, id);
        return true;
    }

    public static void clearAll(net.minecraft.world.entity.LivingEntity entity) {
        if (entity instanceof Player player) {
            set(player, List.of());
            return;
        }
        if (entity instanceof net.minecraft.world.entity.Mob mob) MobProtections.clear(mob);
    }

    public static boolean revokeFrom(net.minecraft.world.entity.LivingEntity entity, ResourceLocation id) {
        if (entity instanceof Player player) return revoke(player, id);
        if (entity instanceof net.minecraft.world.entity.Mob mob) return MobProtections.consume(mob, id);
        return false;
    }

    public static int deedCount(Player player, ResourceLocation id) {
        return net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections().getCompound(DEEDS_KEY).getInt(id.toString());
    }

    public static int bumpDeed(Player player, ResourceLocation id) {
        CompoundTag tag = net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections().copy();
        CompoundTag deeds = tag.getCompound(DEEDS_KEY).copy();
        int next = deeds.getInt(id.toString()) + 1;
        deeds.putInt(id.toString(), next);
        tag.put(DEEDS_KEY, deeds);
        net.noiilive.hahueuh.capability.PlayerData.get(player).setDivineProtections(tag);
        if (player instanceof ServerPlayer sp) net.noiilive.hahueuh.capability.PlayerDataEvents.sync(sp);
        return next;
    }

    public static List<ResourceLocation> disabledIn(CompoundTag tag) {
        ListTag list = tag.getList(DISABLED_KEY, Tag.TAG_STRING);
        List<ResourceLocation> out = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) out.add(id);
        }
        return out;
    }

    public static List<ResourceLocation> disabled(Player player) {
        return disabledIn(net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections());
    }

    public static boolean isDisabled(Player player, ResourceLocation id) {
        ListTag list = net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections().getList(DISABLED_KEY, Tag.TAG_STRING);
        String key = id.toString();
        for (int i = 0; i < list.size(); i++) {
            if (key.equals(list.getString(i))) return true;
        }
        return false;
    }

    public static void setDisabled(Player player, ResourceLocation id, boolean off) {
        if (!owns(player, id)) return;
        List<ResourceLocation> current = disabled(player);
        if (off ? !current.add(id) : !current.remove(id)) return;
        CompoundTag tag = net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections().copy();
        ListTag list = new ListTag();
        for (ResourceLocation each : current) list.add(StringTag.valueOf(each.toString()));
        tag.put(DISABLED_KEY, list);
        net.noiilive.hahueuh.capability.PlayerData.get(player).setDivineProtections(tag);
        if (player instanceof ServerPlayer sp) net.noiilive.hahueuh.capability.PlayerDataEvents.sync(sp);
    }

    public static void set(Player player, List<ResourceLocation> ids) {
        List<ResourceLocation> before = held(player);
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ResourceLocation id : ids) list.add(StringTag.valueOf(id.toString()));
        tag.put(HELD_KEY, list);
        tag.putBoolean(ROLLED_KEY, true);
        tag.put(DISABLED_KEY, net.noiilive.hahueuh.capability.PlayerData.get(player).getDivineProtections().getList(DISABLED_KEY, Tag.TAG_STRING).copy());
        net.noiilive.hahueuh.capability.PlayerData.get(player).setDivineProtections(tag);
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        net.noiilive.hahueuh.capability.PlayerDataEvents.sync(serverPlayer);

        for (ResourceLocation id : ids) {
            if (!before.contains(id)) applyGained(serverPlayer, id);
        }
        for (ResourceLocation id : before) {
            if (!ids.contains(id)) applyLost(serverPlayer, id);
        }
    }

    private static void applyGained(ServerPlayer player, ResourceLocation id) {
        DivineProtection protection = REGISTRY.get(id);
        MinecraftServer server = player.getServer();
        if (protection != null && protection.unique() && server != null) {
            DivineProtectionOwners owners = DivineProtectionOwners.get(server);
            if (owners.ownerOf(id) == null) owners.setOwner(id, player.getUUID());
        }
        if (SwordSaint.PROTECTION_ID.equals(id)) SwordSaint.onGranted(player);
        else if (Detoxification.PROTECTION_ID.equals(id)) Detoxification.onGained(player);
        else if (Sorcery.PROTECTION_ID.equals(id)) MagicGate.perfectFor(player);
        else if (OdLagna.PROTECTION_ID.equals(id)) MagicGate.crippleFor(player);
        else if (isAffinity(id)) MagicGate.openFor(player);
    }

    private static boolean isAffinity(ResourceLocation id) {
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            if (school.affinityProtectionId().equals(id)) return true;
        }
        return false;
    }

    private static void applyLost(ServerPlayer player, ResourceLocation id) {
        DivineProtection protection = REGISTRY.get(id);
        MinecraftServer server = player.getServer();
        if (protection != null && protection.unique() && server != null) {
            DivineProtectionOwners.get(server).clearOwner(id, player.getUUID());
        }
        if (SwordSaint.PROTECTION_ID.equals(id)) SwordSaint.onLost(player);
        else if (Sorcery.PROTECTION_ID.equals(id)) Sorcery.onLost(player);
        else if (OdLagna.PROTECTION_ID.equals(id)) StartingMagic.rerollGate(player);
        else if (GatheringSpirits.PROTECTION_ID.equals(id)) GatheringSpirits.onLost(player);
        else if (StatMastery.statFor(id) != null) StatMastery.onLost(player, id);
    }

    public static boolean grant(Player player, ResourceLocation id) {
        DivineProtection protection = REGISTRY.get(id);
        if (protection == null) return false;
        if (barredByWitchFactor(player)) return false;
        List<ResourceLocation> current = held(player);
        if (current.contains(id)) return false;

        if (protection.unique() && player instanceof ServerPlayer serverPlayer
                && serverPlayer.getServer() != null) {
            takeFromPreviousHolder(serverPlayer, protection);
        }
        current.add(id);
        set(player, current);
        return true;
    }

    private static void takeFromPreviousHolder(ServerPlayer newOwner, DivineProtection protection) {
        MinecraftServer server = newOwner.getServer();
        DivineProtectionOwners owners = DivineProtectionOwners.get(server);
        UUID previous = owners.ownerOf(protection.id());
        owners.setOwner(protection.id(), newOwner.getUUID());
        if (previous == null || previous.equals(newOwner.getUUID())) return;

        ServerPlayer online = server.getPlayerList().getPlayer(previous);
        if (online != null) {
            if (revoke(online, protection.id())) {
                online.displayClientMessage(Component.translatable(
                                "hahueuh.message.divine_protection_lost", protection.displayName())
                        .withStyle(net.minecraft.ChatFormatting.RED), false);
            }
        }
    }

    public static void reconcileUnique(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        DivineProtectionOwners owners = DivineProtectionOwners.get(server);
        List<ResourceLocation> current = held(player);
        List<ResourceLocation> kept = new ArrayList<>(current.size());
        List<DivineProtection> lost = new ArrayList<>();
        for (ResourceLocation id : current) {
            DivineProtection protection = REGISTRY.get(id);
            if (protection == null || !protection.unique()) {
                kept.add(id);
                continue;
            }
            UUID owner = owners.ownerOf(id);
            if (owner == null) {
                owners.setOwner(id, player.getUUID());
                kept.add(id);
            } else if (owner.equals(player.getUUID())) {
                kept.add(id);
            } else {
                lost.add(protection);
            }
        }
        if (lost.isEmpty()) return;
        set(player, kept);
        for (DivineProtection protection : lost) {
            player.displayClientMessage(Component.translatable(
                            "hahueuh.message.divine_protection_lost", protection.displayName())
                    .withStyle(net.minecraft.ChatFormatting.RED), false);
        }
    }

    public static boolean revoke(Player player, ResourceLocation id) {
        List<ResourceLocation> current = held(player);
        if (!current.remove(id)) return false;
        set(player, current);
        return true;
    }

    public static void releaseUniquesOnHardcoreDeath(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || !player.level().getLevelData().isHardcore()) return;
        for (ResourceLocation id : held(player)) {
            DivineProtection protection = REGISTRY.get(id);
            if (protection != null && protection.unique()) revoke(player, id);
        }
    }

    public static void reroll(ServerPlayer player) {
        set(player, List.of());
        net.noiilive.hahueuh.capability.PlayerData.get(player).setDivineProtections(new CompoundTag());
        ensureRolled(player);
    }
}
