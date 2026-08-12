package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public final class StartingMagic {

    private StartingMagic() {}

    private static List<MagicSchool> available(ServerPlayer player) {
        List<MagicSchool> out = new ArrayList<>();
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            if (!school.rolledNatively(net.noiilive.hahueuh.capability.PlayerData.get(player))) out.add(school);
        }
        return out;
    }

    public static List<MagicSchool> roll(ServerPlayer player) {
        List<MagicSchool> granted = new ArrayList<>();
        if (!ConfigMagic.STARTING_MAGIC_ENABLED.get()) return granted;

        RandomSource random = player.getRandom();
        double chance = 100.0 - ConfigMagic.STARTING_MAGIC_NONE_CHANCE.get();
        double decay = ConfigMagic.STARTING_MAGIC_DECAY.get();
        double floor = ConfigMagic.STARTING_MAGIC_MINIMUM_CHANCE.get();

        while (chance > 0.0) {
            List<MagicSchool> pool = available(player);
            pool.removeAll(granted);
            if (pool.isEmpty()) break;
            if (random.nextDouble() * 100.0 >= chance) break;
            granted.add(pool.get(random.nextInt(pool.size())));
            chance = Math.max(floor, chance - decay);
        }
        return granted;
    }

    public static void ensureRolled(ServerPlayer player) {
        if (!ConfigMagic.STARTING_MAGIC_ENABLED.get()) return;
        if (net.noiilive.hahueuh.capability.PlayerData.get(player).isMagicRolled()) return;
        net.noiilive.hahueuh.capability.PlayerData.get(player).setMagicRolled(true);
        net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);

        List<MagicSchool> granted = roll(player);
        for (MagicSchool school : granted) school.grant(player, true);
        for (MagicSchool school : granted) {
            player.displayClientMessage(Component.translatable("hahueuh.message.starting_magic_granted",
                            Component.translatable(school.translationKey))
                    .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        }
        rollGate(player, granted.isEmpty());
    }

    public static void rerollGate(ServerPlayer player) {
        boolean bornWithoutMagic = true;
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            if (school.rolledNatively(net.noiilive.hahueuh.capability.PlayerData.get(player))) {
                bornWithoutMagic = false;
                break;
            }
        }
        rollGate(player, bornWithoutMagic);
        GateStrain.reroll(player);
    }

    private static void rollGate(ServerPlayer player, boolean bornWithoutMagic) {
        net.noiilive.hahueuh.network.GateStatus status;
        if (player.getRandom().nextDouble() * 100.0 < ConfigMagic.STARTING_GATE_DEFECTIVE_CHANCE.get()) {
            status = net.noiilive.hahueuh.network.GateStatus.DEFECTIVE;
        } else {
            status = bornWithoutMagic
                    ? net.noiilive.hahueuh.network.GateStatus.PARTLY_OPEN
                    : net.noiilive.hahueuh.network.GateStatus.OPEN;
        }
        net.noiilive.hahueuh.capability.PlayerData.get(player).setGateStatus(status);
        net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
        if (status == net.noiilive.hahueuh.network.GateStatus.DEFECTIVE) GateDefectiveState.reroll(player);

        player.displayClientMessage(Component.translatable("hahueuh.message.starting_gate",
                        Component.translatable(status.translationKey))
                .withStyle(ChatFormatting.GRAY), false);
    }

    public static void reroll(ServerPlayer player) {
        for (MagicSchool school : MagicSchool.ELEMENTS) school.grant(player, false);
        net.noiilive.hahueuh.capability.PlayerData.get(player).setMagicRolled(false);
        ensureRolled(player);
    }
}
