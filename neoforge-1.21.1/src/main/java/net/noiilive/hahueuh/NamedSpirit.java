package net.noiilive.hahueuh;

public enum NamedSpirit {
    PUCK("puck", 250.0f, true,
            MagicSchool.FIRE, MagicSchool.YIN, MagicSchool.WATER, MagicSchool.EARTH),
    BEATRICE("beatrice", 150.0f, false,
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

    public SpiritRank rankFor(MagicSchool candidate) {
        if (this == PUCK && candidate == MagicSchool.YIN) return SpiritRank.QUASI;
        return SpiritRank.GREAT;
    }

    public int outputPercent() {
        return switch (this) {
            case PUCK -> ConfigSpirit.PUCK_GATE_OUTPUT_PERCENT.getAsInt();
            case BEATRICE -> ConfigSpirit.BEATRICE_GATE_OUTPUT_PERCENT.getAsInt();
        };
    }

    public int efficiencyPercent() {
        return switch (this) {
            case PUCK -> ConfigSpirit.PUCK_GATE_EFFICIENCY_PERCENT.getAsInt();
            case BEATRICE -> ConfigSpirit.BEATRICE_GATE_EFFICIENCY_PERCENT.getAsInt();
        };
    }

    public final float baseHealth;

    public final String id;
    public final String translationKey;

    public final boolean usesAnchor;

    NamedSpirit(String id, float baseHealth, boolean usesAnchor, MagicSchool... schools) {
        this.usesAnchor = usesAnchor;
        this.baseHealth = baseHealth;
        this.schools = schools;
        this.school = schools[0];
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
