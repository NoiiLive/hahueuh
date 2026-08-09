package net.noiilive.hahueuh;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

public final class SpiritSummons {

    private SpiritSummons() {}

    public static void onNamedContracted(ServerPlayer player, NamedSpirit spirit) {
        if (spirit != NamedSpirit.BEATRICE) return;
        MinecraftServer server = player.serverLevel().getServer();
        SpiritRevocations.get(server).clear(player.getUUID());
        if (findLoaded(server, player.getUUID()) != null) return;

        ServerLevel level = player.serverLevel();
        BeatriceEntity beatrice = ModEntities.BEATRICE.get().create(level);
        if (beatrice == null) return;
        beatrice.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        beatrice.contractTo(player);
        level.addFreshEntity(beatrice);
    }

    public static void onNamedReleased(MinecraftServer server, UUID owner, NamedSpirit spirit) {
        if (spirit != NamedSpirit.BEATRICE) return;
        BeatriceEntity loaded = findLoaded(server, owner);
        if (loaded != null) {
            loaded.discard();
            SpiritRevocations.get(server).clear(owner);
            return;
        }
        SpiritRevocations.get(server).revoke(owner);
    }

    private static BeatriceEntity findLoaded(MinecraftServer server, UUID owner) {
        for (ServerLevel level : server.getAllLevels()) {
            List<? extends BeatriceEntity> found = level.getEntities(ModEntities.BEATRICE.get(),
                    e -> owner.equals(e.getOwnerUUID()));
            if (!found.isEmpty()) return found.get(0);
        }
        return null;
    }
}
