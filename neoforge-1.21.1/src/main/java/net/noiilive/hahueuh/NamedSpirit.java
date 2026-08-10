package net.noiilive.hahueuh;

public enum NamedSpirit {
    PUCK("puck", 95, 15, 250.0f,
            MagicSchool.FIRE, MagicSchool.YIN, MagicSchool.WATER, MagicSchool.EARTH),
    BEATRICE("beatrice", 90, 10, 150.0f,
            MagicSchool.YIN, MagicSchool.WATER, MagicSchool.WIND);

    public final MagicSchool[] schools;

    public final MagicSchool school;

    public boolean commands(MagicSchool candidate) {
        for (MagicSchool s : schools) {
            if (s == candidate) return true;
        }
        return false;
    }

    public int schoolMask() {
        int mask = 0;
        for (MagicSchool s : schools) mask |= 1 << s.ordinal();
        return mask;
    }

    public final int outputPercent;
    public final int efficiencyPercent;

    public final float baseHealth;

    public final String id;
    public final String translationKey;

    NamedSpirit(String id, int outputPercent, int efficiencyPercent, float baseHealth,
                MagicSchool... schools) {
        this.baseHealth = baseHealth;
        this.schools = schools;
        this.school = schools[0];
        this.outputPercent = outputPercent;
        this.efficiencyPercent = efficiencyPercent;
        this.id = id;
        this.translationKey = "hahueuh.spirit.named." + id;
    }

    public static NamedSpirit byId(String id) {
        for (NamedSpirit spirit : values()) {
            if (spirit.id.equalsIgnoreCase(id)) return spirit;
        }
        return null;
    }
}
