package net.noiilive.hahueuh.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.noiilive.hahueuh.network.WitchFactorAuthority;

public class MobWitchFactorData {
    private WitchFactorAuthority authority = WitchFactorAuthority.NONE;
    private String variant = "";
    private int fingerHands;
    private int magicRolled;
    private int magicSchools;
    private int gateOutput;
    private int gateEfficiency;
    private int manaCurrent;
    private CompoundTag divineProtections = new CompoundTag();
    private net.noiilive.hahueuh.network.PlayerStatBlock stats = net.noiilive.hahueuh.network.PlayerStatBlock.UNROLLED;

    public net.noiilive.hahueuh.network.PlayerStatBlock getStats() { return stats; }
    public void setStats(net.noiilive.hahueuh.network.PlayerStatBlock value) {
        this.stats = value == null ? net.noiilive.hahueuh.network.PlayerStatBlock.UNROLLED : value;
    }

    public CompoundTag getDivineProtections() { return divineProtections; }
    public void setDivineProtections(CompoundTag tag) { this.divineProtections = tag; }

    public WitchFactorAuthority getAuthority() { return authority; }
    public void setAuthority(WitchFactorAuthority authority) { this.authority = authority; }

    public String getVariant() { return variant; }
    public void setVariant(String variant) { this.variant = variant; }

    public int getFingerHands() { return fingerHands; }
    public void setFingerHands(int hands) { this.fingerHands = hands; }

    public int getMagicRolled() { return magicRolled; }
    public void setMagicRolled(int value) { this.magicRolled = value; }
    public int getMagicSchools() { return magicSchools; }
    public void setMagicSchools(int value) { this.magicSchools = value; }
    public int getGateOutput() { return gateOutput; }
    public void setGateOutput(int value) { this.gateOutput = value; }
    public int getGateEfficiency() { return gateEfficiency; }
    public void setGateEfficiency(int value) { this.gateEfficiency = value; }
    public int getManaCurrent() { return manaCurrent; }
    public void setManaCurrent(int value) { this.manaCurrent = value; }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Authority", authority.id);
        tag.putString("Variant", variant);
        tag.putInt("FingerHands", fingerHands);
        tag.putInt("MagicRolled", magicRolled);
        tag.putInt("MagicSchools", magicSchools);
        tag.putInt("GateOutput", gateOutput);
        tag.putInt("GateEfficiency", gateEfficiency);
        tag.putInt("ManaCurrent", manaCurrent);
        tag.put("DivineProtections", divineProtections);
        tag.put("Stats", stats.save());
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        authority = WitchFactorAuthority.byId(tag.getString("Authority"));
        variant = tag.getString("Variant");
        fingerHands = tag.getInt("FingerHands");
        magicRolled = tag.getInt("MagicRolled");
        magicSchools = tag.getInt("MagicSchools");
        gateOutput = tag.getInt("GateOutput");
        gateEfficiency = tag.getInt("GateEfficiency");
        manaCurrent = tag.getInt("ManaCurrent");
        divineProtections = tag.getCompound("DivineProtections");
        stats = net.noiilive.hahueuh.network.PlayerStatBlock.load(tag.getList("Stats", net.minecraft.nbt.Tag.TAG_COMPOUND));
    }

    public static MobWitchFactorData get(Entity entity) {
        return entity.getCapability(ModCapabilities.MOB_WITCH_FACTOR)
                .orElseGet(MobWitchFactorData::new);
    }
}
