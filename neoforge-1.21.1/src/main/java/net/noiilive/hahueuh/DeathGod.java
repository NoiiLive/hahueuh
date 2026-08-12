package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class DeathGod {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "death_god");

    private static final String MARKS_KEY = "Marks";
    private static final String WOUNDS_KEY = "Wounds";
    private static final int REFRESH_TICKS = 40;

    private static net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect() {
        return ModEffects.ETERNAL_BLEEDING;
    }

    private DeathGod() {}

    private static CompoundTag data(LivingEntity victim) {
        return victim.getData(ModAttachments.ENTITY_WOUNDS.get());
    }

    private static void store(LivingEntity victim, CompoundTag tag) {
        victim.setData(ModAttachments.ENTITY_WOUNDS.get(), tag);
    }

    public static List<UUID> marks(LivingEntity victim) {
        ListTag list = data(victim).getList(MARKS_KEY, Tag.TAG_INT_ARRAY);
        List<UUID> out = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) out.add(NbtUtils.loadUUID(list.get(i)));
        return out;
    }

    public static boolean isMarkedBy(LivingEntity victim, UUID inflictor) {
        return marks(victim).contains(inflictor);
    }

    public static Map<UUID, Integer> wounds(LivingEntity victim) {
        ListTag list = data(victim).getList(WOUNDS_KEY, Tag.TAG_COMPOUND);
        Map<UUID, Integer> out = new LinkedHashMap<>();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!entry.hasUUID("Inflictor")) continue;
            out.put(entry.getUUID("Inflictor"), Math.max(1, entry.getInt("Max")));
        }
        return out;
    }

    private static void writeWounds(LivingEntity victim, Map<UUID, Integer> wounds, List<UUID> marks) {
        CompoundTag tag = new CompoundTag();
        ListTag markList = new ListTag();
        for (UUID id : marks) markList.add(NbtUtils.createUUID(id));
        tag.put(MARKS_KEY, markList);
        ListTag woundList = new ListTag();
        wounds.forEach((id, level) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Inflictor", id);
            entry.putInt("Max", Math.max(1, level));
            woundList.add(entry);
        });
        tag.put(WOUNDS_KEY, woundList);
        store(victim, tag);
    }

    public static void cut(LivingEntity inflictor, LivingEntity victim) {
        if (victim == inflictor || !victim.isAlive()) return;
        Map<UUID, Integer> wounds = wounds(victim);
        List<UUID> marks = marks(victim);
        if (!marks.contains(inflictor.getUUID())) marks.add(inflictor.getUUID());

        int max = ConfigDivineProtection.DEATH_GOD_MAX_LEVEL.getAsInt();
        int level = Math.min(max, wounds.getOrDefault(inflictor.getUUID(), 0) + 1);
        wounds.put(inflictor.getUUID(), level);
        writeWounds(victim, wounds, marks);
        applyEffect(victim, 1);
    }

    public static boolean closeWound(ServerPlayer inflictor, LivingEntity victim) {
        Map<UUID, Integer> wounds = wounds(victim);
        if (wounds.remove(inflictor.getUUID()) == null) return false;
        writeWounds(victim, wounds, marks(victim));
        if (wounds.isEmpty()) victim.removeEffect(ModEffects.ETERNAL_BLEEDING);
        return true;
    }

    public static boolean openWound(ServerPlayer inflictor, LivingEntity victim) {
        if (!isMarkedBy(victim, inflictor.getUUID())) return false;
        Map<UUID, Integer> wounds = wounds(victim);
        if (wounds.containsKey(inflictor.getUUID())) return false;
        wounds.put(inflictor.getUUID(), 1);
        writeWounds(victim, wounds, marks(victim));
        applyEffect(victim, 1);
        return true;
    }

    public static void onDeath(LivingEntity victim) {
        Map<UUID, Integer> wounds = wounds(victim);
        if (wounds.isEmpty()) return;
        writeWounds(victim, new LinkedHashMap<>(), marks(victim));
        victim.removeEffect(ModEffects.ETERNAL_BLEEDING);
    }


    private static int effectiveLevel(LivingEntity victim, UUID inflictorId, int maxLevel, MinecraftServer server) {
        if (maxLevel <= 1) return 1;
        ServerPlayer inflictor = server.getPlayerList().getPlayer(inflictorId);
        if (inflictor == null || inflictor.level() != victim.level()) return 1;
        double range = Math.max(1.0, ConfigDivineProtection.DEATH_GOD_FALLOFF_BLOCKS.get());
        double distance = Math.min(range, inflictor.distanceTo(victim));
        double closeness = 1.0 - (distance / range);
        return Math.max(1, (int) Math.round(1 + (maxLevel - 1) * closeness));
    }

    private static void applyEffect(LivingEntity victim, int level) {
        victim.addEffect(new MobEffectInstance(effect(), REFRESH_TICKS * 4, Math.max(0, level - 1), false, true, true));
    }

    public static void onLivingTick(LivingEntity victim) {
        if (!victim.hasEffect(effect())) return;
        if (!(victim.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        MinecraftServer server = level.getServer();
        if (server == null) return;

        Map<UUID, Integer> wounds = wounds(victim);
        UUID holder = DivineProtectionOwners.get(server).ownerOf(PROTECTION_ID);
        if (wounds.keySet().retainAll(holder == null ? java.util.Set.of() : java.util.Set.of(holder))) {
            writeWounds(victim, wounds, marks(victim));
        }
        if (wounds.isEmpty()) {
            victim.removeEffect(effect());
            return;
        }

        int effective = 1;
        for (Map.Entry<UUID, Integer> entry : wounds.entrySet()) {
            effective = Math.max(effective, effectiveLevel(victim, entry.getKey(), entry.getValue(), server));
        }

        level.sendParticles(ModParticles.BLOOD_DRIP.get(),
                victim.getX(), victim.getY() + victim.getBbHeight() * 0.5, victim.getZ(),
                effective, victim.getBbWidth() * 0.3, 0.1, victim.getBbWidth() * 0.3, 0.0);

        if (victim.tickCount % REFRESH_TICKS == 0) {
            MobEffectInstance current = victim.getEffect(effect());
            if (current == null || current.getAmplifier() != effective - 1
                    || current.getDuration() < REFRESH_TICKS * 2) {
                applyEffect(victim, effective);
            }
        }

        int interval = Math.max(1, ConfigDivineProtection.DEATH_GOD_DAMAGE_INTERVAL_SECONDS.getAsInt()) * 20;
        if (victim.tickCount % interval != 0) return;
        float damage = (float) (ConfigDivineProtection.DEATH_GOD_DAMAGE_PER_LEVEL.get()
                * Math.pow(effective, ConfigDivineProtection.DEATH_GOD_DAMAGE_EXPONENT.get()));
        if (damage <= 0.0f) return;
        victim.invulnerableTime = 0;
        victim.hurt(victim.damageSources().magic(), damage);
    }

    public static void reportClose(ServerPlayer inflictor, LivingEntity victim, boolean success) {
        inflictor.displayClientMessage(Component.translatable(success
                        ? "hahueuh.message.wound_closed" : "hahueuh.message.wound_not_yours",
                victim.getName()).withStyle(success ? ChatFormatting.GRAY : ChatFormatting.RED), true);
    }

    public static void reportOpen(ServerPlayer inflictor, LivingEntity victim, boolean success) {
        inflictor.displayClientMessage(Component.translatable(success
                        ? "hahueuh.message.wound_opened" : "hahueuh.message.wound_no_mark",
                victim.getName()).withStyle(success ? ChatFormatting.DARK_RED : ChatFormatting.RED), true);
        if (success && victim instanceof ServerPlayer target) {
            target.displayClientMessage(Component.translatable("hahueuh.message.wound_reopened")
                    .withStyle(ChatFormatting.DARK_RED), true);
        }
    }

    public static void handleCloseWound(ServerPlayer player) {
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.CLOSE_WOUND_ABILITY)) return;
        LivingEntity target = lookingAt(player, 8.0);
        if (target == null) return;
        boolean closed = closeWound(player, target);
        reportClose(player, target, closed);
        if (closed) ProtectionCooldowns.start(player, HahUeuhAbilities.CLOSE_WOUND_ABILITY,
                ConfigDivineProtection.CLOSE_WOUND_COOLDOWN_SECONDS.getAsInt());
    }

    public static void handleOpenWound(ServerPlayer player) {
        if (!ProtectionCooldowns.ready(player, HahUeuhAbilities.OPEN_WOUND_ABILITY)) return;
        LivingEntity target = lookingAt(player, 8.0);
        if (target == null) return;
        boolean opened = openWound(player, target);
        reportOpen(player, target, opened);
        if (opened) ProtectionCooldowns.start(player, HahUeuhAbilities.OPEN_WOUND_ABILITY,
                ConfigDivineProtection.OPEN_WOUND_COOLDOWN_SECONDS.getAsInt());
    }

    public static LivingEntity lookingAt(ServerPlayer player, double reach) {
        net.minecraft.world.phys.Vec3 eye = player.getEyePosition();
        net.minecraft.world.phys.Vec3 end = eye.add(player.getViewVector(1.0f).scale(reach));
        net.minecraft.world.phys.AABB box = player.getBoundingBox().expandTowards(
                player.getViewVector(1.0f).scale(reach)).inflate(1.0);
        net.minecraft.world.phys.EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil
                .getEntityHitResult(player, eye, end, box,
                        e -> e instanceof LivingEntity && e != player && e.isAlive(), reach * reach);
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }
}
