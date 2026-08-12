package net.noiilive.hahueuh.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.noiilive.hahueuh.network.GateStatus;
import net.noiilive.hahueuh.network.PlayerRace;
import net.noiilive.hahueuh.network.PlayerStatBlock;

public class PlayerData {
    public static final int DEFAULT_AGE = 16;

    private PlayerRace race = PlayerRace.HUMAN;
    private int age = DEFAULT_AGE;
    private int ageLastDay = -1;
    private GateStatus gateStatus = GateStatus.OPEN;
    private int gateDefectiveVariant = -1;
    private int gateOutput = -1;
    private int gateEfficiency = -1;
    private int gateStrain;
    private int manaCurrent;
    private int odCurrent = 100;
    private int lifespan = -1;
    private int reputation;
    private int magicSchools;
    private int[] spiritContracts = net.noiilive.hahueuh.SpiritContracts.empty();
    private net.minecraft.nbt.CompoundTag spiritRoster = new net.minecraft.nbt.CompoundTag();
    private net.minecraft.nbt.CompoundTag tempSpirits = new net.minecraft.nbt.CompoundTag();
    private net.minecraft.nbt.CompoundTag divineProtections = new net.minecraft.nbt.CompoundTag();
    private net.minecraft.nbt.CompoundTag wounds = new net.minecraft.nbt.CompoundTag();
    private boolean magicRolled;
    private int namedSpirits;
    private long spiritAbilityLocks;
    private int spiritAffinity;
    private boolean cooldownsEnabled = true;
    private boolean manaCostEnabled = true;
    private boolean odDepleted;
    private boolean hasTrappedEntities;
    private String storedSpell = "";
    private int spellHeat;
    private int heatDecayBase;
    private long heatDecayStart;
    private int strainDecayBase;
    private long strainDecayStart;
    private PlayerStatBlock stats = PlayerStatBlock.UNROLLED;
    private boolean sealed;
    private boolean emmActive;

    private final int[] tempStats = new int[net.noiilive.hahueuh.network.PlayerStat.ORDERED.length];

    public int getTempStat(int index) { return index >= 0 && index < tempStats.length ? tempStats[index] : 0; }
    public void setTempStat(int index, int value) { if (index >= 0 && index < tempStats.length) tempStats[index] = value; }

    public PlayerRace getRace() { return race; }
    public void setRace(PlayerRace race) { this.race = race; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public int getAgeLastDay() { return ageLastDay; }
    public void setAgeLastDay(int day) { this.ageLastDay = day; }

    public GateStatus getGateStatus() { return gateStatus; }
    public void setGateStatus(GateStatus status) { this.gateStatus = status; }

    public int getGateDefectiveVariant() { return gateDefectiveVariant; }
    public void setGateDefectiveVariant(int variant) { this.gateDefectiveVariant = variant; }

    public int getGateOutput() { return gateOutput; }
    public void setGateOutput(int output) { this.gateOutput = output; }

    public int getGateEfficiency() { return gateEfficiency; }
    public void setGateEfficiency(int efficiency) { this.gateEfficiency = efficiency; }

    public int getGateStrain() { return gateStrain; }
    public void setGateStrain(int strain) { this.gateStrain = strain; }

    public int getManaCurrent() { return manaCurrent; }
    public void setManaCurrent(int mana) { this.manaCurrent = mana; }

    public int getOdCurrent() { return odCurrent; }
    public void setOdCurrent(int od) { this.odCurrent = od; }

    public int getLifespan() { return lifespan; }
    public void setLifespan(int lifespan) { this.lifespan = lifespan; }

    public int getReputation() { return reputation; }
    public void setReputation(int reputation) { this.reputation = reputation; }

    public int getMagicSchools() { return magicSchools; }
    public void setMagicSchools(int schools) { this.magicSchools = schools; }
    public net.minecraft.nbt.CompoundTag getSpiritRoster() { return spiritRoster; }
    public void setSpiritRoster(net.minecraft.nbt.CompoundTag value) { this.spiritRoster = value == null ? new net.minecraft.nbt.CompoundTag() : value; }
    public net.minecraft.nbt.CompoundTag getTempSpirits() { return tempSpirits; }
    public void setTempSpirits(net.minecraft.nbt.CompoundTag value) { this.tempSpirits = value == null ? new net.minecraft.nbt.CompoundTag() : value; }
    public net.minecraft.nbt.CompoundTag getDivineProtections() { return divineProtections; }
    public void setDivineProtections(net.minecraft.nbt.CompoundTag value) { this.divineProtections = value == null ? new net.minecraft.nbt.CompoundTag() : value; }
    public net.minecraft.nbt.CompoundTag getWounds() { return wounds; }
    public void setWounds(net.minecraft.nbt.CompoundTag value) { this.wounds = value == null ? new net.minecraft.nbt.CompoundTag() : value; }
    public boolean isMagicRolled() { return magicRolled; }
    public void setMagicRolled(boolean value) { this.magicRolled = value; }
    public int[] getSpiritContracts() { return spiritContracts; }
    public void setSpiritContracts(int[] value) { this.spiritContracts = net.noiilive.hahueuh.SpiritContracts.normalize(value); }
    public boolean isCooldownsEnabled() { return cooldownsEnabled; }
    public void setCooldownsEnabled(boolean value) { this.cooldownsEnabled = value; }
    public boolean isManaCostEnabled() { return manaCostEnabled; }
    public void setManaCostEnabled(boolean value) { this.manaCostEnabled = value; }
    public int getSpiritAffinity() { return spiritAffinity; }
    public void setSpiritAffinity(int value) { this.spiritAffinity = Math.max(0, value); }
    public int getNamedSpirits() { return namedSpirits; }
    public void setNamedSpirits(int value) { this.namedSpirits = value; }
    public long getSpiritAbilityLocks() { return spiritAbilityLocks; }
    public void setSpiritAbilityLocks(long value) { this.spiritAbilityLocks = value; }

    public boolean isOdDepleted() { return odDepleted; }
    public void setOdDepleted(boolean depleted) { this.odDepleted = depleted; }

    public boolean hasTrappedEntities() { return hasTrappedEntities; }
    public void setHasTrappedEntities(boolean value) { this.hasTrappedEntities = value; }

    public String getStoredSpell() { return storedSpell; }
    public void setStoredSpell(String id) { this.storedSpell = id == null ? "" : id; }

    public int getSpellHeat() { return spellHeat; }
    public void setSpellHeat(int heat) { this.spellHeat = heat; }

    public int getHeatDecayBase() { return heatDecayBase; }
    public void setHeatDecayBase(int value) { this.heatDecayBase = value; }

    public long getHeatDecayStart() { return heatDecayStart; }
    public void setHeatDecayStart(long tick) { this.heatDecayStart = tick; }

    public int getStrainDecayBase() { return strainDecayBase; }
    public void setStrainDecayBase(int value) { this.strainDecayBase = value; }

    public long getStrainDecayStart() { return strainDecayStart; }
    public void setStrainDecayStart(long tick) { this.strainDecayStart = tick; }

    public boolean isEmmActive() { return emmActive; }
    public void setEmmActive(boolean active) { this.emmActive = active; }

    public boolean isSealed() { return sealed; }
    public void setSealed(boolean sealed) { this.sealed = sealed; }

    public PlayerStatBlock getStats() { return stats; }
    public void setStats(PlayerStatBlock stats) { this.stats = stats == null ? PlayerStatBlock.UNROLLED : stats; }

    public void copyFrom(PlayerData other) {
        this.race = other.race;
        this.age = other.age;
        this.ageLastDay = other.ageLastDay;
        this.gateStatus = other.gateStatus;
        this.gateDefectiveVariant = other.gateDefectiveVariant;
        this.gateOutput = other.gateOutput;
        this.gateEfficiency = other.gateEfficiency;
        this.gateStrain = other.gateStrain;
        this.manaCurrent = other.manaCurrent;
        this.odCurrent = other.odCurrent;
        this.lifespan = other.lifespan;
        this.reputation = other.reputation;
        this.magicSchools = other.magicSchools;
        this.spiritContracts = other.spiritContracts.clone();
        this.spiritRoster = other.spiritRoster.copy();
        this.tempSpirits = other.tempSpirits.copy();
        this.divineProtections = other.divineProtections.copy();
        this.wounds = other.wounds.copy();
        this.magicRolled = other.magicRolled;
        this.namedSpirits = other.namedSpirits;
        this.spiritAbilityLocks = other.spiritAbilityLocks;
        this.spiritAffinity = other.spiritAffinity;
        this.cooldownsEnabled = other.cooldownsEnabled;
        this.manaCostEnabled = other.manaCostEnabled;
        this.odDepleted = other.odDepleted;
        this.hasTrappedEntities = other.hasTrappedEntities;
        this.storedSpell = other.storedSpell;
        this.spellHeat = other.spellHeat;
        this.heatDecayBase = other.heatDecayBase;
        this.heatDecayStart = other.heatDecayStart;
        this.strainDecayBase = other.strainDecayBase;
        this.strainDecayStart = other.strainDecayStart;
        this.stats = other.stats;
        this.sealed = other.sealed;
        this.emmActive = other.emmActive;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Race", race.id);
        tag.putInt("Age", age);
        tag.putInt("AgeLastDay", ageLastDay);
        tag.putString("GateStatus", gateStatus.id);
        tag.putInt("GateDefectiveVariant", gateDefectiveVariant);
        tag.putInt("GateOutput", gateOutput);
        tag.putInt("GateEfficiency", gateEfficiency);
        tag.putInt("GateStrain", gateStrain);
        tag.putInt("ManaCurrent", manaCurrent);
        tag.putInt("OdCurrent", odCurrent);
        tag.putInt("Lifespan", lifespan);
        tag.putInt("Reputation", reputation);
        tag.putInt("MagicSchools", magicSchools);
        tag.putIntArray("SpiritContracts", spiritContracts);
        tag.putInt("SpiritAffinity", spiritAffinity);
        tag.putBoolean("CooldownsEnabled", cooldownsEnabled);
        tag.putBoolean("ManaCostEnabled", manaCostEnabled);
        tag.put("SpiritRoster", spiritRoster);
        tag.put("TempSpirits", tempSpirits);
        tag.put("DivineProtections", divineProtections);
        tag.put("Wounds", wounds);
        tag.putBoolean("MagicRolled", magicRolled);
        tag.putInt("NamedSpirits", namedSpirits);
        tag.putLong("SpiritAbilityLocks", spiritAbilityLocks);
        tag.putBoolean("OdDepleted", odDepleted);
        tag.putBoolean("HasTrappedEntities", hasTrappedEntities);
        tag.putString("StoredSpell", storedSpell);
        tag.putInt("SpellHeat", spellHeat);
        tag.putInt("HeatDecayBase", heatDecayBase);
        tag.putLong("HeatDecayStart", heatDecayStart);
        tag.putInt("StrainDecayBase", strainDecayBase);
        tag.putLong("StrainDecayStart", strainDecayStart);
        tag.put("Stats", stats.save());
        tag.putBoolean("Sealed", sealed);
        tag.putBoolean("EmmActive", emmActive);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        race = PlayerRace.byId(tag.getString("Race"));
        age = tag.contains("Age") ? tag.getInt("Age") : DEFAULT_AGE;
        ageLastDay = tag.contains("AgeLastDay") ? tag.getInt("AgeLastDay") : -1;
        gateStatus = GateStatus.byId(tag.getString("GateStatus"));
        gateDefectiveVariant = tag.contains("GateDefectiveVariant") ? tag.getInt("GateDefectiveVariant") : -1;
        gateOutput = tag.contains("GateOutput") ? tag.getInt("GateOutput") : -1;
        gateEfficiency = tag.contains("GateEfficiency") ? tag.getInt("GateEfficiency") : -1;
        gateStrain = tag.getInt("GateStrain");
        manaCurrent = tag.getInt("ManaCurrent");
        odCurrent = tag.contains("OdCurrent") ? tag.getInt("OdCurrent") : 100;
        lifespan = tag.contains("Lifespan") ? tag.getInt("Lifespan") : -1;
        reputation = tag.getInt("Reputation");
        magicSchools = tag.getInt("MagicSchools");
        spiritContracts = net.noiilive.hahueuh.SpiritContracts.normalize(tag.getIntArray("SpiritContracts"));
        spiritAffinity = tag.getInt("SpiritAffinity");
        cooldownsEnabled = !tag.contains("CooldownsEnabled") || tag.getBoolean("CooldownsEnabled");
        manaCostEnabled = !tag.contains("ManaCostEnabled") || tag.getBoolean("ManaCostEnabled");
        spiritRoster = tag.getCompound("SpiritRoster");
        tempSpirits = tag.getCompound("TempSpirits");
        divineProtections = tag.getCompound("DivineProtections");
        wounds = tag.getCompound("Wounds");
        magicRolled = tag.getBoolean("MagicRolled");
        namedSpirits = tag.getInt("NamedSpirits");
        spiritAbilityLocks = tag.getLong("SpiritAbilityLocks");
        odDepleted = tag.getBoolean("OdDepleted");
        hasTrappedEntities = tag.getBoolean("HasTrappedEntities");
        storedSpell = tag.getString("StoredSpell");
        spellHeat = tag.getInt("SpellHeat");
        heatDecayBase = tag.getInt("HeatDecayBase");
        heatDecayStart = tag.getLong("HeatDecayStart");
        strainDecayBase = tag.getInt("StrainDecayBase");
        strainDecayStart = tag.getLong("StrainDecayStart");
        stats = PlayerStatBlock.load(tag.getList("Stats", net.minecraft.nbt.Tag.TAG_COMPOUND));
        sealed = tag.getBoolean("Sealed");
        emmActive = tag.getBoolean("EmmActive");
    }

    private static final Map<Player, PlayerData> ATTACHED =
            Collections.synchronizedMap(new WeakHashMap<>());

    static void register(Player player, PlayerData data) {
        ATTACHED.put(player, data);
    }

    public static PlayerData get(Player player) {
        if (player.level().isClientSide) {
            return net.noiilive.hahueuh.network.ClientPlayerData.of(player);
        }
        PlayerData capability = player.getCapability(ModCapabilities.PLAYER_DATA).orElse(null);
        if (capability != null) return capability;

        PlayerData attached = ATTACHED.get(player);
        return attached != null ? attached : new PlayerData();
    }

    public static PlayerData getOrDefault(Player player) {
        return get(player);
    }
}
