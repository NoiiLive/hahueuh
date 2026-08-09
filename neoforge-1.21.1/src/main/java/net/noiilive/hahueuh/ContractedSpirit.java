package net.noiilive.hahueuh;

/**
 * Implemented by spirit entities so their mana pool scales by grade rather than by the flat
 * per-health figure every other magic-using mob uses. Spirits are vessels of mana first and
 * fighters second, so even a low-health one carries far more than its size suggests.
 */
public interface ContractedSpirit {

    /** The spirit's grade, or {@code null} for a named spirit, which uses its own multiplier. */
    SpiritRank spiritGrade();
}
