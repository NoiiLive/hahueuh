package net.noiilive.hahueuh;

import net.minecraft.server.level.ServerPlayer;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.capability.PlayerDataEvents;

public final class BookOfLifeStats {
    public static final int OVERCHARGE_CAP_MULTIPLIER = 2;

    private BookOfLifeStats() {}

    public static int maxOd(PlayerData data) {
        int lifespan = Math.max(0, data.getLifespan());
        return lifespan * ConfigMagic.OD_LIFESPAN_MULTIPLIER.get();
    }

    public static int maxMana(PlayerData data) {
        // Mana scales off lifespan directly, NOT off max Od -- the two pools are sized independently
        // so Od can be the deeper reserve without dragging the mana pool up with it.
        int lifespan = Math.max(0, data.getLifespan());
        int base = lifespan * ConfigMagic.MANA_LIFESPAN_MULTIPLIER.get();
        return (int) Math.round(base * StatBonuses.manaCapacityMultiplier(data));
    }

    public static int maxOd(ServerPlayer player) {
        return maxOd(PlayerData.get(player));
    }

    public static int maxMana(ServerPlayer player) {
        return maxMana(PlayerData.get(player));
    }

    public static void setOdToMax(ServerPlayer player) {
        PlayerData data = PlayerData.get(player);
        data.setOdCurrent(maxOd(data));
        PlayerDataEvents.sync(player);
        HahUeuh.CRIPPLED_STATE.checkRecovery(player);
    }

    public static void clampToMax(ServerPlayer player) {
        PlayerData data = PlayerData.get(player);
        boolean changed = false;

        int maxOd = maxOd(data);
        if (data.getOdCurrent() > maxOd) {
            data.setOdCurrent(maxOd);
            changed = true;
        }

        int overchargeCap = maxMana(data) * OVERCHARGE_CAP_MULTIPLIER;
        if (data.getManaCurrent() > overchargeCap) {
            data.setManaCurrent(overchargeCap);
            changed = true;
        }

        if (changed) PlayerDataEvents.sync(player);
    }
}
