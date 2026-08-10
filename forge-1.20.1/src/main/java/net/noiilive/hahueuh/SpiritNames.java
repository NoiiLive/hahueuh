package net.noiilive.hahueuh;

import net.minecraft.util.RandomSource;

public final class SpiritNames {

    private static final String[] PAIRS = {
            "ka", "ki", "ku", "ke", "ko", "sa", "shi", "su", "se", "so",
            "ta", "chi", "tsu", "te", "to", "na", "ni", "nu", "ne", "no",
            "ha", "hi", "fu", "he", "ho", "ma", "mi", "mu", "me", "mo",
            "ya", "yu", "yo", "ra", "ri", "ru", "re", "ro", "wa",
            "ga", "gi", "gu", "ge", "go", "za", "ji", "zu", "ze", "zo",
            "da", "de", "do", "ba", "bi", "bu", "be", "bo",
            "pa", "pi", "pu", "pe", "po",
            "la", "li", "lu", "le", "lo",
            "ti", "tu", "di", "du", "si", "zi",
            "fa", "fi", "fe", "fo", "va", "vi", "vu", "ve", "vo",
            "wi", "we", "wo", "ye", "je", "che", "she",
            "cha", "chu", "cho", "sha", "shu", "sho",
            "ja", "ju", "jo", "hu", "wu",
            "tha", "the", "thi", "tho"
    };

    private static final String[] VOWELS = {"a", "i", "u", "e", "o"};

    private static final String[] VOWEL_RUNS = {
            "era", "ia", "ea", "ua", "ai", "ei", "io", "oa", "au", "eo", "ou",
            "ie", "ue", "oi", "ae", "oe", "iu", "ao", "eu", "ui",
            "ara", "ira", "ora", "ura", "ela", "ila", "ola", "ula"
    };

    private static final String[] CLOSED_ENDINGS = {"n", "r", "l", "s", "m", "d", "k", "t"};

    private static final String[] CLOSED_ENDINGS_FINAL = {
            "n", "r", "l", "s", "m", "d", "k", "t", "p", "z", "g", "b", "f", "v",
            "st", "nd", "ld", "rd", "rk", "ng", "sh", "ch"
    };

    private static final String[] CLOSED = closedSyllables(CLOSED_ENDINGS);

    private static final String[] CLOSED_FINAL = closedSyllables(CLOSED_ENDINGS_FINAL);

    private static final String[] CODAS = {"s", "l", "n", "r", "m", "k", "t", "z", "d", "p"};

    private static final String[] CODAS_FINAL = {
            "s", "l", "n", "r", "m", "k", "t", "z", "d", "p", "g", "b", "f", "v", "x",
            "st", "nd", "ld", "rd", "rk", "ng", "sh", "ch", "ss", "ll"
    };

    private static final int PAIR = 0;
    private static final int VOWEL = 1;
    private static final int VOWEL_RUN = 2;
    private static final int CLOSED_SYLLABLE = 3;
    private static final int CODA = 4;

    private static final int MAX_CONSONANT_RUN = 2;
    private static final int MAX_VOWEL_RUN = 3;
    private static final int CHUNK_ATTEMPTS = 24;

    private SpiritNames() {
    }

    private static String[] closedSyllables(String[] endings) {
        String[] out = new String[VOWELS.length * endings.length];
        int i = 0;
        for (String vowel : VOWELS) {
            for (String ending : endings) out[i++] = vowel + ending;
        }
        return out;
    }

    private static int syllableCount(SpiritRank rank, RandomSource random) {
        return switch (rank) {
            case LESSER -> 1 + random.nextInt(2);
            case QUASI -> 2 + random.nextInt(2);
            case NORMAL -> 3 + random.nextInt(2);
            case GREAT -> 4 + random.nextInt(3);
        };
    }

    private static boolean isVowel(char c) {
        return "aeiou".indexOf(Character.toLowerCase(c)) >= 0;
    }

    private static boolean endsWithVowel(CharSequence text) {
        if (text.length() == 0) return false;
        return isVowel(text.charAt(text.length() - 1));
    }

    private static String pick(String[] pool, RandomSource random) {
        return pool[random.nextInt(pool.length)];
    }

    private static int junctionRun(CharSequence current, String chunk, boolean vowels) {
        int run = 0;
        for (int i = current.length() - 1; i >= 0 && isVowel(current.charAt(i)) == vowels; i--) run++;
        for (int i = 0; i < chunk.length() && isVowel(chunk.charAt(i)) == vowels; i++) run++;
        return run;
    }

    private static boolean junctionOk(CharSequence current, String chunk) {
        if (current.length() == 0 || chunk.isEmpty()) return true;
        char previous = current.charAt(current.length() - 1);
        char next = chunk.charAt(0);
        boolean previousVowel = isVowel(previous);
        boolean nextVowel = isVowel(next);
        if (previousVowel && nextVowel) {
            return previous != next && junctionRun(current, chunk, true) <= MAX_VOWEL_RUN;
        }
        if (previousVowel || nextVowel) return true;
        return junctionRun(current, chunk, false) <= MAX_CONSONANT_RUN;
    }

    private static int nextKind(RandomSource random, boolean first, boolean afterVowelChunk,
                                boolean vowelEnding) {
        if (first) return random.nextInt(6) == 0 ? CLOSED_SYLLABLE : PAIR;
        for (int attempt = 0; attempt < 8; attempt++) {
            int roll = random.nextInt(20);
            int kind = roll < 10 ? PAIR
                    : roll < 13 ? CLOSED_SYLLABLE
                    : roll < 16 ? CODA
                    : roll < 18 ? VOWEL
                    : VOWEL_RUN;
            if (kind == CODA && !vowelEnding) continue;
            if ((kind == VOWEL || kind == VOWEL_RUN) && afterVowelChunk) continue;
            return kind;
        }
        return PAIR;
    }

    private static String chunkFor(int kind, RandomSource random, boolean last) {
        return switch (kind) {
            case VOWEL -> pick(VOWELS, random);
            case VOWEL_RUN -> pick(VOWEL_RUNS, random);
            case CLOSED_SYLLABLE -> pick(last ? CLOSED_FINAL : CLOSED, random);
            case CODA -> pick(last ? CODAS_FINAL : CODAS, random);
            default -> pick(PAIRS, random);
        };
    }

    private static String appendOne(StringBuilder name, RandomSource random, boolean first,
                                    boolean afterVowelChunk, boolean last, int[] kindOut) {
        for (int attempt = 0; attempt < CHUNK_ATTEMPTS; attempt++) {
            int kind = nextKind(random, first, afterVowelChunk, endsWithVowel(name));
            String chunk = chunkFor(kind, random, last);
            if (junctionOk(name, chunk)) {
                kindOut[0] = kind;
                return chunk;
            }
        }
        for (String chunk : PAIRS) {
            if (junctionOk(name, chunk)) {
                kindOut[0] = PAIR;
                return chunk;
            }
        }
        kindOut[0] = PAIR;
        return pick(PAIRS, random);
    }

    public static String extend(String current, RandomSource random) {
        if (current == null || current.isEmpty()) return "";
        StringBuilder name = new StringBuilder(current);
        int[] kind = new int[1];
        return current + appendOne(name, random, false, false, true, kind);
    }

    public static String generate(SpiritRank rank, RandomSource random) {
        int count = syllableCount(rank, random);
        StringBuilder name = new StringBuilder();
        int lastKind = PAIR;
        int[] kind = new int[1];
        for (int i = 0; i < count; i++) {
            boolean afterVowelChunk = lastKind == VOWEL || lastKind == VOWEL_RUN;
            name.append(appendOne(name, random, i == 0, i > 0 && afterVowelChunk,
                    i == count - 1, kind));
            lastKind = kind[0];
        }
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
