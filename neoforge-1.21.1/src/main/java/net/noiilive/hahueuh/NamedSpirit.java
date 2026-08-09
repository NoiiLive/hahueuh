package net.noiilive.hahueuh;

public enum NamedSpirit {
    PUCK("puck", 95, 15, 250.0f,
            MagicSchool.FIRE, MagicSchool.YIN, MagicSchool.WATER, MagicSchool.EARTH),
    BEATRICE("beatrice", 90, 10, 150.0f,
            MagicSchool.YIN, MagicSchool.WATER, MagicSchool.WIND);

    /**
     * Every element this spirit can wield. The FIRST is its primary -- the one an anchor is filed
     * under and whose particles it shows -- but it may cast, and grant its contractor access to, any
     * of them. Named spirits are versatile in a way elemental spirits are not.
     */
    public final MagicSchool[] schools;

    /** Primary element, used wherever exactly one has to be chosen. */
    public final MagicSchool school;

    public boolean commands(MagicSchool candidate) {
        for (MagicSchool s : schools) {
            if (s == candidate) return true;
        }
        return false;
    }

    /** Bitmask form for the mob magic school gate. */
    public int schoolMask() {
        int mask = 0;
        for (MagicSchool s : schools) mask |= 1 << s.ordinal();
        return mask;
    }

    /**
     * Gate values as a percentage of the configured maxima. Puck is near-perfect at both; Beatrice
     * casts fast but ruinously expensively, which is her established character.
     */
    public final int outputPercent;
    public final int efficiencyPercent;

    /** Drives both the entity's max health and its mana pool (health x spiritManaPerHealthNamed). */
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
