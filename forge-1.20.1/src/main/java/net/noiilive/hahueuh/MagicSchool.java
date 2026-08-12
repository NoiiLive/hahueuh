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
    YANG("yang"),
    GENERAL("general", "magic_general");

    public static final ResourceLocation GENERAL_AUTHORITY =
            new ResourceLocation(HahUeuh.MODID, "magic_general");

    public static final MagicSchool[] ELEMENTS = {FIRE, WATER, EARTH, WIND, YIN, YANG};

    public final String id;
    public final ResourceLocation authorityId;
    public final String translationKey;

    MagicSchool(String id) {
        this(id, id);
    }

    MagicSchool(String id, String authorityPath) {
        this.id = id;
        this.authorityId = new ResourceLocation(HahUeuh.MODID, authorityPath);
        this.translationKey = "hahueuh.authority." + authorityPath;
    }

    private int bit() {
        return 1 << ordinal();
    }

    public boolean isElemental() {
        return this != GENERAL;
    }

    public static MagicSchool byId(String id) {
        for (MagicSchool school : values()) {
            if (school.id.equalsIgnoreCase(id)) return school;
        }
        return null;
    }

    public boolean acquiredBy(PlayerData data) {
        return acquiredNatively(data) || grantedBySpirit(data);
    }

    public ResourceLocation affinityProtectionId() {
        return new ResourceLocation(HahUeuh.MODID, "affinity_" + id);
    }

    public boolean rolledNatively(PlayerData data) {
        if (this == GENERAL) return true;
        return (data.getMagicSchools() & bit()) != 0;
    }

    public boolean grantedByProtection(PlayerData data) {
        if (this == GENERAL) return false;
        if (Sorcery.heldBy(data)) return true;
        return DivineProtections.heldIn(data.getDivineProtections()).contains(affinityProtectionId());
    }

    public boolean acquiredNatively(PlayerData data) {
        if (OdLagna.heldBy(data)) return false;
        if (this == GENERAL) return true;
        if ((data.getMagicSchools() & bit()) != 0) return true;
        return grantedByProtection(data);
    }

    public boolean grantedBySpirit(PlayerData data) {
        if (this == GENERAL) return false;
        if (TempSpirits.hasSchoolIn(data.getTempSpirits(), this)) return true;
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
        GateStatus status = MagicGate.statusOf(data);
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(data.getGateDefectiveVariant())
                    == GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }

    public static boolean canReleaseMagic(PlayerData data) {
        GateStatus status = MagicGate.statusOf(data);
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(data.getGateDefectiveVariant())
                    != GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }
}
