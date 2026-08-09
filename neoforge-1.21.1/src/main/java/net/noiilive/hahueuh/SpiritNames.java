package net.noiilive.hahueuh;

import net.minecraft.util.RandomSource;

/**
 * Builds a spirit's default name from kana-style syllables, the way Re:Zero spirit names read.
 *
 * <p>Higher grades get more syllables, so a name's length hints at what answered before the label
 * does. A one-syllable name must be a consonant pair rather than a bare vowel -- "A" alone reads as
 * a typo, while "Ka" reads as a name.
 */
public final class SpiritNames {

    private static final String[] PAIRS = {
            "ka", "ki", "ku", "ke", "ko", "sa", "shi", "su", "se", "so",
            "ta", "chi", "tsu", "te", "to", "na", "ni", "nu", "ne", "no",
            "ha", "hi", "fu", "he", "ho", "ma", "mi", "mu", "me", "mo",
            "ya", "yu", "yo", "ra", "ri", "ru", "re", "ro", "wa",
            "ga", "gi", "gu", "ge", "go", "za", "ji", "zu", "ze", "zo",
            "da", "de", "do", "ba", "bi", "bu", "be", "bo",
            "pa", "pi", "pu", "pe", "po"
    };

    private static final String[] SINGLES = {"a", "i", "u", "e", "o"};

    private SpiritNames() {
    }

    private static int syllableCount(SpiritRank rank, RandomSource random) {
        return switch (rank) {
            case LESSER -> 1 + random.nextInt(2);
            case QUASI -> 2 + random.nextInt(2);
            case NORMAL -> 3 + random.nextInt(2);
            case GREAT -> 4 + random.nextInt(3);
        };
    }

    /**
     * Grows a name by one syllable on evolution, so an unrenamed spirit visibly becomes something
     * longer as it rises: Iku -> Ikuro.
     */
    public static String extend(String current, RandomSource random) {
        if (current == null || current.isEmpty()) return "";
        return current + PAIRS[random.nextInt(PAIRS.length)];
    }

    public static String generate(SpiritRank rank, RandomSource random) {
        int count = syllableCount(rank, random);
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < count; i++) {
            // Bare vowels only appear in longer names, and never as the whole name.
            boolean single = count > 1 && random.nextInt(4) == 0;
            name.append(single ? SINGLES[random.nextInt(SINGLES.length)]
                    : PAIRS[random.nextInt(PAIRS.length)]);
        }
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
