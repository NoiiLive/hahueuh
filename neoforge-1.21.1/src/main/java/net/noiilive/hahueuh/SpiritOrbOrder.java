package net.noiilive.hahueuh;

import java.util.ArrayList;
import java.util.List;

public final class SpiritOrbOrder {

    private SpiritOrbOrder() {
    }

    /**
     * Display order for the spirit orbs, which is deliberately NOT {@code MagicSchool.values()} --
     * the enum runs fire, water, earth, wind while the HUD shows wind before earth.
     */
    public static final MagicSchool[] DISPLAY_ORDER = {
            MagicSchool.FIRE, MagicSchool.WATER, MagicSchool.WIND,
            MagicSchool.EARTH, MagicSchool.YIN, MagicSchool.YANG
    };

    /**
     * The schools a player actually holds contracts for, in display order. Orbs are drawn packed from
     * slot zero so a player with only yang spirits sees one orb rather than a gap-filled row.
     */
    public static List<MagicSchool> contracted(int[] contracts) {
        List<MagicSchool> out = new ArrayList<>(DISPLAY_ORDER.length);
        for (MagicSchool school : DISPLAY_ORDER) {
            for (SpiritRank rank : SpiritRank.values()) {
                if (SpiritContracts.count(contracts, school, rank) > 0) {
                    out.add(school);
                    break;
                }
            }
        }
        return out;
    }
}
