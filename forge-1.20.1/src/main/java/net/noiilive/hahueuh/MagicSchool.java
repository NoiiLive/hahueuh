package net.noiilive.hahueuh;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.capability.PlayerDataEvents;
import net.noiilive.hahueuh.network.GateDefectiveVariant;
import net.noiilive.hahueuh.network.GateStatus;

public enum MagicSchool {
    FIRE("fire"),
    WATER("water"),
    EARTH("earth"),
    WIND("wind"),
    YIN("yin"),
    YANG("yang");

    public static final ResourceLocation GENERAL_AUTHORITY =
            new ResourceLocation(HahUeuh.MODID, "magic_general");

    public final String id;
    public final ResourceLocation authorityId;
    public final String translationKey;

    MagicSchool(String id) {
        this.id = id;
        this.authorityId = new ResourceLocation(HahUeuh.MODID, id);
        this.translationKey = "hahueuh.authority." + id;
    }

    private int bit() {
        return 1 << ordinal();
    }

    public static MagicSchool byId(String id) {
        for (MagicSchool school : values()) {
            if (school.id.equalsIgnoreCase(id)) return school;
        }
        return null;
    }

    public boolean acquiredBy(PlayerData data) {
        if ((data.getMagicSchools() & bit()) != 0) return true;
        return grantedBySpirit(data);
    }

    /**
     * A contracted spirit lends its element to its contractor for as long as the contract lasts. This
     * is deliberately NOT written into the magic-school mask: access has to evaporate the moment the
     * last spirit of that school is lost, and a granted bit would linger. Every school gate in the
     * mod runs through {@code acquiredBy}, so the skills tab, spell casting and the client HUD all
     * pick this up at once.
     */
    /**
     * Whether the player has this school in their OWN gate. The book keeps spirit-granted schools in
     * the Spiritual Arts tab rather than Magic, so the two questions have to be asked separately --
     * {@link #acquiredBy} is still the right check for whether a spell may be cast at all.
     */
    public boolean acquiredNatively(PlayerData data) {
        return (data.getMagicSchools() & bit()) != 0;
    }

    public boolean grantedBySpirit(PlayerData data) {
        // Off the roster, so a spirit granted after the count array was retired still unlocks its school.
        if (SpiritRoster.hasSchool(SpiritData.rosterOf(data.getSpiritRoster()), this)) return true;
        int named = data.getNamedSpirits();
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (spirit.commands(this) && SpiritContracts.hasNamed(named, spirit)) return true;
        }
        return false;
    }

    public void grant(ServerPlayer player, boolean acquired) {
        PlayerData data = PlayerData.get(player);
        int mask = data.getMagicSchools();
        data.setMagicSchools(acquired ? (mask | bit()) : (mask & ~bit()));
        PlayerDataEvents.sync(player);
    }

    public static boolean canUseGeneralMagic(PlayerData data) {
        GateStatus status = data.getGateStatus();
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(data.getGateDefectiveVariant())
                    == GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }

    public static boolean canReleaseMagic(PlayerData data) {
        GateStatus status = data.getGateStatus();
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(data.getGateDefectiveVariant())
                    != GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }
}
