package net.noiilive.hahueuh;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public final class SpiritManagementFlow {

    private SpiritManagementFlow() {}

    public static void open(ServerPlayer player) {
        List<SpiritManagement.Entry> entries = SpiritManagement.manageable(player);
        if (entries.isEmpty()) {
            SpiritManagement.forget(player);
            player.displayClientMessage(Component.translatable("hahueuh.message.no_spirits_to_manage")
                    .withStyle(ChatFormatting.GRAY), true);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new net.noiilive.hahueuh.network.SpiritManageListPayload(List.of(), List.of(), 0L, List.of()));
            return;
        }

        List<String> names = new ArrayList<>();
        List<Integer> namedOrdinals = new ArrayList<>();
        List<Integer> stats = new ArrayList<>();
        for (SpiritManagement.Entry entry : entries) {
            names.add(entry.displayName().getString());
            namedOrdinals.add(entry.isNamed() ? entry.named().ordinal() : -1);
            SpiritRecord record = entry.record();
            SpiritStats.append(stats, record.school(), entry.isNamed() ? null : record.rank(),
                    entry.named(), record.level(), record.exp());
        }
        SpiritManagement.remember(player, entries);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new net.noiilive.hahueuh.network.SpiritManageListPayload(names, namedOrdinals,
                        SpiritAbilityLocks.locks(player), stats));
    }
}
