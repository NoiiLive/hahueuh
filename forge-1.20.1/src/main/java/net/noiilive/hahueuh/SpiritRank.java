package net.noiilive.hahueuh;

public enum SpiritRank {
    LESSER("lesser"),
    QUASI("quasi"),
    NORMAL("normal"),
    GREAT("great");

    public final String id;
    public final String translationKey;

    SpiritRank(String id) {
        this.id = id;
        this.translationKey = "hahueuh.spirit.rank." + id;
    }

    public static SpiritRank byId(String id) {
        for (SpiritRank rank : values()) {
            if (rank.id.equalsIgnoreCase(id)) return rank;
        }
        return null;
    }
}
