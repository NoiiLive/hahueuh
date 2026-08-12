package net.noiilive.hahueuh.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.noiilive.hahueuh.ConfigDivineProtection;
import net.noiilive.hahueuh.HahUeuh;
import net.noiilive.hahueuh.SwiftRunning;
import net.noiilive.hahueuh.network.ClientSwiftRunningState;
import net.noiilive.hahueuh.network.SwiftRunningClimbStatePayload;

@EventBusSubscriber(modid = HahUeuh.MODID, value = Dist.CLIENT)
public final class SwiftRunningClient {

    private static boolean reportedClimbing;

    private SwiftRunningClient() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (mc.level == null || player == null) {
            ClientSwiftRunningState.clear();
            reportedClimbing = false;
            return;
        }
        if (mc.isPaused()) return;

        boolean climbing = SwiftRunning.canClimb(player);
        if (climbing != reportedClimbing) {
            reportedClimbing = climbing;
            PacketDistributor.sendToServer(new SwiftRunningClimbStatePayload(climbing));
        }

        int ticks = Math.max(1, ConfigDivineProtection.SWIFT_RUNNING_TILT_TICKS.getAsInt());
        ClientSwiftRunningState.advanceTilts(1.0f / ticks);
    }
}
