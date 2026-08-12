package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.noiilive.hahueuh.network.ClientSwiftRunningState;
import net.noiilive.hahueuh.network.SwiftRunningClimbPayload;
import net.noiilive.hahueuh.network.SwiftRunningPeakPayload;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SwiftRunning {

    public static final ResourceLocation PROTECTION_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "swift_running");

    private static final ResourceLocation SPRINT_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "swift_running_sprint");
    private static final ResourceLocation STEP_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "swift_running_step");

    private static final double DEFAULT_STEP_HEIGHT = 0.6;
    private static final double GROUND_SPEED_PER_ATTRIBUTE = 2.1585;
    private static final double PEAK_EPSILON = 1.0E-4;

    private static final Map<UUID, Double> momentum = new HashMap<>();
    private static final Set<UUID> atPeak = new HashSet<>();
    private static final Set<Integer> climbing = new HashSet<>();

    private SwiftRunning() {}

    public static boolean heldBy(net.minecraft.world.entity.LivingEntity entity) {
        return DivineProtections.has(entity, PROTECTION_ID);
    }

    public static boolean canClimb(net.minecraft.world.entity.LivingEntity entity) {
        if (entity.isSpectator() || !entity.horizontalCollision || !heldBy(entity)) return false;
        if (entity instanceof net.minecraft.world.entity.Mob) return atPeak.contains(entity.getUUID());
        return entity.level().isClientSide
                ? ClientSwiftRunningState.isAtPeak()
                : atPeak.contains(entity.getUUID());
    }

    public static double climbSpeedFor(net.minecraft.world.entity.LivingEntity player) {
        double attribute = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        return attribute * GROUND_SPEED_PER_ATTRIBUTE * ConfigDivineProtection.SWIFT_RUNNING_CLIMB_RATIO.get();
    }

    public static boolean isClimbingVisually(net.minecraft.world.entity.LivingEntity player) {
        return player.level().isClientSide
                ? ClientSwiftRunningState.isClimbing(player.getId())
                : climbing.contains(player.getId());
    }

    public static void forgetAll() {
        momentum.clear();
        atPeak.clear();
        climbing.clear();
    }

    public static void setClimbing(ServerPlayer player, boolean reported) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        boolean allowed = reported && heldBy(player) && atPeak.contains(player.getUUID());
        boolean changed = allowed ? climbing.add(player.getId()) : climbing.remove(player.getId());
        if (changed) broadcastClimbing(server);
    }

    private static void broadcastClimbing(MinecraftServer server) {
        java.util.List<Integer> ids = new java.util.ArrayList<>(climbing);
        for (ServerPlayer viewer : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(viewer, new SwiftRunningClimbPayload(ids));
        }
    }

    public static void syncTo(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,
                new SwiftRunningPeakPayload(atPeak.contains(player.getUUID())));
        PacketDistributor.sendToPlayer(player,
                new SwiftRunningClimbPayload(new java.util.ArrayList<>(climbing)));
    }

    public static void tick(MinecraftServer server) {
        boolean climbChanged = false;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            if (!heldBy(player)) {
                if (momentum.remove(uuid) != null) applyModifiers(player, 0.0);
                if (atPeak.remove(uuid)) syncTo(player);
                if (climbing.remove(player.getId())) climbChanged = true;
                continue;
            }

            double current = momentum.getOrDefault(uuid, 0.0);
            double rampUp = Math.max(1, ConfigDivineProtection.SWIFT_RUNNING_RAMP_UP_TICKS.getAsInt());
            double rampDown = Math.max(1, ConfigDivineProtection.SWIFT_RUNNING_RAMP_DOWN_TICKS.getAsInt());
            boolean building = player.isSprinting() && !player.isPassenger();

            double next = building ? current + 1.0 / rampUp : current - 1.0 / rampDown;
            next = Math.max(0.0, Math.min(1.0, next));
            if (next <= 0.0) momentum.remove(uuid);
            else momentum.put(uuid, next);

            if (Math.abs(next - current) > 1.0E-6 || next > 0.0) applyModifiers(player, next);

            boolean peaked = next >= 1.0 - PEAK_EPSILON;
            if (peaked != atPeak.contains(uuid)) {
                if (peaked) atPeak.add(uuid);
                else atPeak.remove(uuid);
                syncTo(player);
            }

            if (!peaked && climbing.remove(player.getId())) climbChanged = true;
        }
        if (!climbing.isEmpty()) {
            Set<Integer> online = new HashSet<>();
            for (ServerPlayer player : server.getPlayerList().getPlayers()) online.add(player.getId());
            if (climbing.retainAll(online)) climbChanged = true;
        }
        if (climbChanged) broadcastClimbing(server);
    }

    public static boolean tracksMomentum(net.minecraft.world.entity.LivingEntity entity) {
        return momentum.containsKey(entity.getUUID());
    }

    public static void tickMob(net.minecraft.world.entity.Mob mob) {
        UUID uuid = mob.getUUID();
        if (!heldBy(mob)) {
            if (momentum.remove(uuid) != null) applyModifiers(mob, 0.0);
            atPeak.remove(uuid);
            return;
        }

        double current = momentum.getOrDefault(uuid, 0.0);
        double rampUp = Math.max(1, ConfigDivineProtection.SWIFT_RUNNING_RAMP_UP_TICKS.get());
        double rampDown = Math.max(1, ConfigDivineProtection.SWIFT_RUNNING_RAMP_DOWN_TICKS.get());
        boolean building = mob.getTarget() != null && mob.getTarget().isAlive() && !mob.isPassenger();

        double next = building ? current + 1.0 / rampUp : current - 1.0 / rampDown;
        next = Math.max(0.0, Math.min(1.0, next));
        if (next <= 0.0) momentum.remove(uuid);
        else momentum.put(uuid, next);

        if (Math.abs(next - current) > 1.0E-6 || next > 0.0) applyModifiers(mob, next);

        boolean peaked = next >= 1.0 - PEAK_EPSILON;
        if (peaked) atPeak.add(uuid);
        else atPeak.remove(uuid);
    }

    private static void applyModifiers(net.minecraft.world.entity.LivingEntity player, double ratio) {
        double peakSpeed = Math.max(1.0, ConfigDivineProtection.SWIFT_RUNNING_PEAK_MULTIPLIER.get());
        setModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), SPRINT_MODIFIER_ID,
                (peakSpeed - 1.0) * ratio, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        double peakStep = Math.max(DEFAULT_STEP_HEIGHT, ConfigDivineProtection.SWIFT_RUNNING_PEAK_STEP_HEIGHT.get());
        setModifier(player.getAttribute(Attributes.STEP_HEIGHT), STEP_MODIFIER_ID,
                (peakStep - DEFAULT_STEP_HEIGHT) * ratio, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void setModifier(AttributeInstance instance, ResourceLocation id, double amount,
                                    AttributeModifier.Operation operation) {
        if (instance == null) return;
        if (Math.abs(amount) < 1.0E-6) {
            instance.removeModifier(id);
            return;
        }
        instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
    }
}
