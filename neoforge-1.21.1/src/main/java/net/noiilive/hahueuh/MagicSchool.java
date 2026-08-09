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
    YANG("yang");

    public static final ResourceLocation GENERAL_AUTHORITY =
            ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, "magic_general");

    public final String id;
    public final ResourceLocation authorityId;
    public final String translationKey;

    MagicSchool(String id) {
        this.id = id;
        this.authorityId = ResourceLocation.fromNamespaceAndPath(HahUeuh.MODID, id);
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

    public boolean acquiredBy(IAttachmentHolder holder) {
        if ((holder.getData(ModAttachments.PLAYER_MAGIC_SCHOOLS.get()) & bit()) != 0) return true;
        return grantedBySpirit(holder);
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
    public boolean acquiredNatively(IAttachmentHolder holder) {
        return (holder.getData(ModAttachments.PLAYER_MAGIC_SCHOOLS.get()) & bit()) != 0;
    }

    public boolean grantedBySpirit(IAttachmentHolder holder) {
        // Off the roster, so a spirit granted after the count array was retired still unlocks its school.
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
        GateStatus status = holder.getData(ModAttachments.PLAYER_GATE_STATUS.get());
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(holder.getData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get()))
                    == GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }

    public static boolean canReleaseMagic(IAttachmentHolder holder) {
        GateStatus status = holder.getData(ModAttachments.PLAYER_GATE_STATUS.get());
        if (status == GateStatus.DESTROYED) return false;
        if (status == GateStatus.DEFECTIVE) {
            return GateDefectiveVariant.byOrdinal(holder.getData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get()))
                    != GateDefectiveVariant.NO_RELEASE;
        }
        return true;
    }
}
