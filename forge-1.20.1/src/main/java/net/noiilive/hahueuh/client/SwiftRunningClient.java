package net.noiilive.hahueuh.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.noiilive.hahueuh.ConfigDivineProtection;
import net.noiilive.hahueuh.SwiftRunning;
import net.noiilive.hahueuh.network.ClientSwiftRunningState;
import net.noiilive.hahueuh.network.ModNetworking;
import net.noiilive.hahueuh.network.SwiftRunningClimbStatePacket;

@Mod.EventBusSubscriber(modid = net.noiilive.hahueuh.HahUeuh.MODID, value = Dist.CLIENT)
public final class SwiftRunningClient {

    private static boolean reportedClimbing;

    private SwiftRunningClient() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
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
            ModNetworking.CHANNEL.sendToServer(new SwiftRunningClimbStatePacket(climbing));
        }

        int ticks = Math.max(1, ConfigDivineProtection.SWIFT_RUNNING_TILT_TICKS.get());
        ClientSwiftRunningState.advanceTilts(1.0f / ticks);
    }
}
