package net.noiilive.hahueuh;

import net.noiilive.hahueuh.network.GateDefectiveVariant;
import net.noiilive.hahueuh.network.GateStatus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

public enum MagicSchool {
    FIRE("fire"),
    WATER("water"),
    EARTH("earth"),
    WIND("wind"),
    YIN("yin"),
    YANG("yang"),
    GENERAL("general", "magic_general");

    public static final ResourceLocation GENERAL_AUTHORITY =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "magic_general");

    public static final MagicSchool[] ELEMENTS = {FIRE, WATER, EARTH, WIND, YIN, YANG};

    public final String id;
    public final ResourceLocation authorityId;
    public final String translationKey;

    MagicSchool(String id) {
        this(id, id);
    }

    MagicSchool(String id, String authorityPath) {
        this.id = id;
        this.authorityId = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, authorityPath);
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

    public boolean acquiredBy(IAttachmentHolder holder) {
        return acquiredNatively(holder) || grantedBySpirit(holder);
    }

    public ResourceLocation affinityProtectionId() {
        return ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "affinity_" + id);
    }

    public boolean rolledNatively(IAttachmentHolder holder) {
        if (this == GENERAL) return true;
        return (holder.getData(ModAttachments.PLAYER_MAGIC_SCHOOLS.get()) & bit()) != 0;
    }

    public boolean grantedByProtection(IAttachmentHolder holder) {
        if (this == GENERAL) return false;
        if (Sorcery.heldBy(holder)) return true;
        return holder instanceof net.minecraft.world.entity.player.Player player
                && DivineProtections.has(player, affinityProtectionId());
    }

    public boolean acquiredNatively(IAttachmentHolder holder) {
        if (OdLagna.heldBy(holder)) return false;
        if (this == GENERAL) return true;
        if ((holder.getData(ModAttachments.PLAYER_MAGIC_SCHOOLS.get()) & bit()) != 0) return true;
        return grantedByProtection(holder);
    }

    public boolean grantedBySpirit(IAttachmentHolder holder) {
        if (this == GENERAL) return false;
        if (TempSpirits.hasSchoolIn(holder.getData(ModAttachments.PLAYER_TEMP_SPIRITS.get()), this)) return true;
        if (holder instanceof net.minecraft.world.entity.player.Player player
                && SpiritRoster.hasSchool(SpiritData.roster(player), this)) return true;
        int named = holder.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get());
        for (NamedSpirit spirit : NamedSpirit.values()) {
            if (spirit.commands(this) && SpiritContracts.hasNamed(named, spirit)) return true;
        }
        return false;
    }

    public void grant(ServerPlayer player, boolean acquired) {
        int mask = player.getData(ModAttachments.PLAYER_MAGIC_SCHOOLS.get());
        mask = acquired ? (mask | bit()) : (mask & ~bit());
        player.setData(ModAttachments.PLAYER_MAGIC_SCHOOLS.get(), mask);
    }

    public static boolean canUseGeneralMagic(IAttachmentHolder holder) {
        GateStatus status = MagicGate.statusOf(holder);
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(holder.getData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get()))
                    == GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }

    public static boolean canReleaseMagic(IAttachmentHolder holder) {
        GateStatus status = MagicGate.statusOf(holder);
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(holder.getData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get()))
                    != GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }
}
