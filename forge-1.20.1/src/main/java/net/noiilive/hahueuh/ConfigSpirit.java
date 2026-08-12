package net.noiilive.hahueuh;

import net.minecraftforge.common.ForgeConfigSpec;

import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class ConfigSpirit {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.DoubleValue SPIRIT_MANA_PER_HEALTH_LESSER = BUILDER
            .comment("Mana capacity multiplier for a lesser spirit, applied to its max health instead of",
                     "mobManaPerHealth. Spirits are vessels of mana first, so they hold far more than an",
                     "ordinary magic-using mob of the same size. Default: 5. Range: 0.01 to 10000.")
            .defineInRange("spiritManaPerHealthLesser", 5.0, 0.01, 10000.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_MANA_PER_HEALTH_QUASI = BUILDER
            .comment("Mana capacity multiplier for a quasi spirit. Default: 10. Range: 0.01 to 10000.")
            .defineInRange("spiritManaPerHealthQuasi", 10.0, 0.01, 10000.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_MANA_PER_HEALTH_NORMAL = BUILDER
            .comment("Mana capacity multiplier for a normal spirit. Default: 15. Range: 0.01 to 10000.")
            .defineInRange("spiritManaPerHealthNormal", 15.0, 0.01, 10000.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_MANA_PER_HEALTH_GREAT = BUILDER
            .comment("Mana capacity multiplier for a great spirit. Default: 20. Range: 0.01 to 10000.")
            .defineInRange("spiritManaPerHealthGreat", 20.0, 0.01, 10000.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_MANA_PER_HEALTH_NAMED = BUILDER
            .comment("Mana capacity multiplier for a named spirit such as Beatrice or Puck. At 150 health",
                     "and the default 30 that is 4500 capacity, charging to 6750 at the 150%% ceiling --",
                     "enough to fund high-tier spells even on a deliberately poor efficiency gate.",
                     "Default: 30. Range: 0.01 to 10000.")
            .defineInRange("spiritManaPerHealthNamed", 30.0, 0.01, 10000.0);

    public static final ForgeConfigSpec.DoubleValue PUCK_ENVIRONMENT_SIPHON_PERCENT = BUILDER
            .comment("Percent of the normal mana charge rate Puck draws when set to siphon from the environment.",
                     "He takes the heat out of the air rather than the ambient mana of the chunk, so this costs",
                     "his contractor nothing but freezes the ground around him and does not work anywhere already",
                     "at or below freezing. Default: 35. Range: 0 to 1000.")
            .defineInRange("puckEnvironmentSiphonPercent", 35.0, 0.0, 1000.0);

    public static final ForgeConfigSpec.IntValue PUCK_FREEZE_RADIUS = BUILDER
            .comment("How far, in blocks, the frost spreads while Puck siphons from the environment.",
                     "0 disables the freezing entirely. Default: 4. Range: 0 to 32.")
            .defineInRange("puckFreezeRadius", 4, 0, 32);

    public static final ForgeConfigSpec.IntValue PUCK_FREEZE_ATTEMPTS = BUILDER
            .comment("How many blocks Puck tries to freeze each second while siphoning from the environment.",
                     "Most attempts land on air or on something he cannot touch, so raising this thickens the",
                     "frost. Default: 3. Range: 0 to 64.")
            .defineInRange("puckFreezeAttempts", 3, 0, 64);

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> PUCK_FREEZABLE_BLOCKS = BUILDER
            .comment("Blocks Puck may convert to snow, packed ice or blue ice while siphoning from the",
                     "environment. Accepts block tags and plain block ids alike. This only applies when the",
                     "rezeroBlockDestruction game rule is on; with it off he still ices over water and lays snow",
                     "on open ground, but never replaces a solid block.")
            .defineList("puckFreezableBlocks", List.of("minecraft:dirt", "minecraft:sand",
                            "minecraft:terracotta", "minecraft:base_stone_overworld", "minecraft:logs",
                            "minecraft:leaves", "minecraft:snow", "minecraft:ice"),
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ForgeConfigSpec.IntValue PUCK_GATE_OUTPUT_PERCENT = BUILDER
            .comment("Percentage of the maximum gate Output that Puck casts at. Output is cast speed, so a high",
                     "value means his spells land almost instantly. Default: 95. Range: 1 to 100.")
            .defineInRange("puckGateOutputPercent", 95, 1, 100);

    public static final ForgeConfigSpec.IntValue PUCK_GATE_EFFICIENCY_PERCENT = BUILDER
            .comment("Percentage of the maximum gate Efficiency that Puck casts at. Efficiency lowers mana cost,",
                     "so a low value means his spells are expensive despite being fast.",
                     "Default: 15. Range: 1 to 100.")
            .defineInRange("puckGateEfficiencyPercent", 15, 1, 100);

    public static final ForgeConfigSpec.IntValue BEATRICE_GATE_OUTPUT_PERCENT = BUILDER
            .comment("Percentage of the maximum gate Output that Beatrice casts at. Default: 90. Range: 1 to 100.")
            .defineInRange("beatriceGateOutputPercent", 90, 1, 100);

    public static final ForgeConfigSpec.IntValue BEATRICE_GATE_EFFICIENCY_PERCENT = BUILDER
            .comment("Percentage of the maximum gate Efficiency that Beatrice casts at.",
                     "Default: 10. Range: 1 to 100.")
            .defineInRange("beatriceGateEfficiencyPercent", 10, 1, 100);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_SHARED_POOL_RADIUS = BUILDER
            .comment("How close a contracted spirit must be, in blocks, to lend its mana pool to its",
                     "contractor's casting. Outside this the caster is on their own mana and Od. A spirit in",
                     "an unloaded chunk can never assist regardless of this value.",
                     "Default: 16. Range: 1 to 256.")
            .defineInRange("spiritSharedPoolRadius", 16.0, 1.0, 256.0);

    public static final ForgeConfigSpec.IntValue SPIRIT_AFFINITY_MAX = BUILDER
            .comment("Highest Spirit Affinity a player can roll (rolled 1 to this). Affinity is hidden and",
                     "judged as a PERCENTAGE of this cap, so raising the cap does not itself change odds.",
                     "Default: 10. Range: 1 to 1000.")
            .defineInRange("spiritAffinityMax", 10, 1, 1000);

    public static final ForgeConfigSpec.IntValue SPIRIT_COMMUNE_COOLDOWN_MINUTES = BUILDER
            .comment("Cooldown on Spirit Commune, in minutes. Default: 10. Range: 0 to 1440.")
            .defineInRange("spiritCommuneCooldownMinutes", 10, 0, 1440);

    public static final ForgeConfigSpec.IntValue TEMP_CONTRACT_MANA_COST = BUILDER
            .comment("Total raw mana a Temporary Contract costs (before Efficiency scaling). The spell ignores",
                     "Gate Output entirely, so any gate can cast it — only the mana matters.",
                     "Default: 150. Range: 0 to 1000000.")
            .defineInRange("temporaryContractManaCost", 150, 0, 1000000);

    public static final ForgeConfigSpec.IntValue TEMP_CONTRACT_COOLDOWN_MINUTES = BUILDER
            .comment("Cooldown on Temporary Contract, in minutes. Default: 5. Range: 0 to 1440.")
            .defineInRange("temporaryContractCooldownMinutes", 5, 0, 1440);

    public static final ForgeConfigSpec.IntValue TEMP_CONTRACT_DURATION_MINUTES = BUILDER
            .comment("How long spirits from a Temporary Contract stay with the player, in minutes. They need no",
                     "anchor for this time: their mana pools stack onto yours and they grant their school.",
                     "Default: 3. Range: 1 to 1440.")
            .defineInRange("temporaryContractDurationMinutes", 3, 1, 1440);

    public static final ForgeConfigSpec.IntValue TEMP_CONTRACT_ROLLS_MIN = BUILDER
            .comment("Contract attempts a Temporary Contract makes at zero Spirit Affinity. The roll count",
                     "scales linearly from this up to temporaryContractRollsMax at maximum affinity.",
                     "Default: 1. Range: 1 to 100.")
            .defineInRange("temporaryContractRollsMin", 1, 1, 100);

    public static final ForgeConfigSpec.IntValue TEMP_CONTRACT_ROLLS_MAX = BUILDER
            .comment("Contract attempts a Temporary Contract makes at maximum Spirit Affinity. Every attempt",
                     "that succeeds grants its own temporary spirit. Default: 5. Range: 1 to 100.")
            .defineInRange("temporaryContractRollsMax", 5, 1, 100);

    public static final ForgeConfigSpec.DoubleValue TEMP_CONTRACT_BONUS_CHANCE = BUILDER
            .comment("Percentage points added to each Temporary Contract roll's success chance over a",
                     "permanent commune, because the bond is fleeting. Temporary rolls also ignore the",
                     "soft-cap crowding penalty entirely. Default: 5. Range: 0 to 100.")
            .defineInRange("temporaryContractBonusChance", 5.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_HIGH_MIN = BUILDER
            .comment("Success chance at the bottom of the high affinity band (80%+ of the cap).",
                     "Default: 75. Range: 0 to 100.")
            .defineInRange("spiritCommuneHighAffinityMin", 75.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_HIGH_MAX = BUILDER
            .comment("Success chance at full affinity. Default: 90. Range: 0 to 100.")
            .defineInRange("spiritCommuneHighAffinityMax", 90.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_MID_MIN = BUILDER
            .comment("Success chance at the bottom of the middle band (35%+ of the cap).",
                     "Default: 30. Range: 0 to 100.")
            .defineInRange("spiritCommuneMidAffinityMin", 30.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_MID_MAX = BUILDER
            .comment("Success chance at the top of the middle band. Default: 40. Range: 0 to 100.")
            .defineInRange("spiritCommuneMidAffinityMax", 40.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_LOW = BUILDER
            .comment("Success chance below the middle band. Deliberately near-hopeless: without affinity",
                     "a player essentially cannot contract spirits. Default: 1. Range: 0 to 100.")
            .defineInRange("spiritCommuneLowAffinity", 1.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_MIASMA_PENALTY = BUILDER
            .comment("Multiplier applied when the chunk holds any miasma. Default: 0.35. Range: 0 to 1.")
            .defineInRange("spiritCommuneMiasmaPenalty", 0.35, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_LOW_MANA_PENALTY = BUILDER
            .comment("Multiplier applied when the chunk's ambient mana is below half its cap.",
                     "Default: 0.5. Range: 0 to 1.")
            .defineInRange("spiritCommuneLowManaPenalty", 0.5, 0.0, 1.0);

    public static final ForgeConfigSpec.IntValue SPIRIT_COMMUNE_MANA_COST = BUILDER
            .comment("Total raw mana each Spirit Commune attempt costs, success or not (before Efficiency",
                     "scaling). Spent through the normal casting system, so Od covers any shortfall.",
                     "Default: 100. Range: 0 to 1000000.")
            .defineInRange("spiritCommuneManaCost", 100, 0, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_COMMUNE_MANA_PER_TICK = BUILDER
            .comment("Spirit Commune: mana-per-tick draw rate, compared against Gate Output to decide cast",
                     "speed and strain (see castFailRatio in magic_main). Default: 3.",
                     "Range: 1 to 100000000.")
            .defineInRange("spiritCommuneManaPerTick", 3, 1, 100_000_000);

    public static final ForgeConfigSpec.IntValue SPIRIT_COMMUNE_SOFT_CAP = BUILDER
            .comment("How many spirits a player at MAXIMUM Spirit Affinity may hold before commune success",
                     "starts decaying. The cap scales linearly with affinity: 1 spirit at affinity 1, this",
                     "value at the affinity cap. Holding more than the soft cap does not block a contract, it",
                     "just makes each further one less likely (see spiritCommuneSoftCapDecay).",
                     "Default: 6. Range: 1 to 1000.")
            .defineInRange("spiritCommuneSoftCap", 6, 1, 1000);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_SOFT_CAP_DECAY = BUILDER
            .comment("Percentage POINTS of commune success subtracted per spirit held beyond the soft cap.",
                     "Taken off the final chance, so the ceiling falls out of how good that chance was: at",
                     "maximum affinity (90%%) five deductions of 20 exhaust it, giving a hard ceiling of about",
                     "11 spirits, while a player on the 1%% low-affinity rate is stopped by the first one.",
                     "Default: 20. Range: 0 to 100.")
            .defineInRange("spiritCommuneSoftCapDecay", 20.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_OWNED_SCHOOL_CHANCE = BUILDER
            .comment("Percent chance the spirit that answers shares an element the caster already",
                     "commands. Spirits are drawn to a familiar gate, so an unrelated element is rare",
                     "but not impossible. Default: 90. Range: 0 to 100.")
            .defineInRange("spiritCommuneOwnedSchoolChance", 90.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_RATE_LESSER = BUILDER
            .comment("Relative weight of a lesser spirit answering. Default: 54. Range: 0 to 1000.")
            .defineInRange("spiritCommuneRateLesser", 54.0, 0.0, 1000.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_RATE_QUASI = BUILDER
            .comment("Relative weight of a quasi spirit. Default: 25. Range: 0 to 1000.")
            .defineInRange("spiritCommuneRateQuasi", 25.0, 0.0, 1000.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_RATE_NORMAL = BUILDER
            .comment("Relative weight of a normal spirit. Default: 10. Range: 0 to 1000.")
            .defineInRange("spiritCommuneRateNormal", 10.0, 0.0, 1000.0);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_COMMUNE_RATE_GREAT = BUILDER
            .comment("Relative weight of a great spirit; high affinity nudges this up at roll time.",
                     "Default: 1. Range: 0 to 1000.")
            .defineInRange("spiritCommuneRateGreat", 1.0, 0.0, 1000.0);

    public static final ForgeConfigSpec.IntValue SPIRIT_SPELL_CAP_LESSER = BUILDER
            .comment("Highest total mana cost of a spell a LESSER spirit can grant its contractor.",
                     "Spirits only teach what they can carry, so grade gates the spell list.",
                     "Default: 250. Range: 0 to 1000000.")
            .defineInRange("spiritSpellCapLesser", 250, 0, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_SPELL_CAP_QUASI = BUILDER
            .comment("Spell cost ceiling granted by a quasi spirit. Default: 500. Range: 0 to 1000000.")
            .defineInRange("spiritSpellCapQuasi", 500, 0, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_SPELL_CAP_NORMAL = BUILDER
            .comment("Spell cost ceiling granted by a normal spirit. Default: 750. Range: 0 to 1000000.")
            .defineInRange("spiritSpellCapNormal", 750, 0, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_SPELL_CAP_GREAT = BUILDER
            .comment("Spell cost ceiling granted by a great or NAMED spirit. Set high enough to cover",
                     "every spell, but kept configurable so it can be tightened.",
                     "Default: 1500. Range: 0 to 1000000.")
            .defineInRange("spiritSpellCapGreat", 1500, 0, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_LEVEL_MAX = BUILDER
            .comment("Highest level a spirit can reach. Default: 100. Range: 1 to 10000.")
            .defineInRange("spiritLevelMax", 100, 1, 10000);

    public static final ForgeConfigSpec.IntValue SPIRIT_LEVEL_QUASI = BUILDER
            .comment("Level at which a lesser spirit becomes quasi. Spirits grow into higher grades, so",
                     "a lesser spirit kept and used long enough eventually becomes a great one.",
                     "Default: 15. Range: 1 to 10000.")
            .defineInRange("spiritLevelQuasi", 15, 1, 10000);

    public static final ForgeConfigSpec.IntValue SPIRIT_LEVEL_NORMAL = BUILDER
            .comment("Level at which a quasi spirit becomes normal. Default: 40. Range: 1 to 10000.")
            .defineInRange("spiritLevelNormal", 40, 1, 10000);

    public static final ForgeConfigSpec.IntValue SPIRIT_LEVEL_GREAT = BUILDER
            .comment("Level at which a normal spirit becomes great. Default: 80. Range: 1 to 10000.")
            .defineInRange("spiritLevelGreat", 80, 1, 10000);

    public static final ForgeConfigSpec.IntValue SPIRIT_GATE_PERCENT_LESSER = BUILDER
            .comment("A lesser spirit's Output and Efficiency, as a percentage of gateOutputMax and",
                     "gateEfficiencyMax. The result is rounded DOWN and floored at 1, so at the default caps",
                     "of 10 this gives 2 of each. Carried spirits of the same school add their shares",
                     "together, so this is the per-spirit contribution rather than a ceiling.",
                     "Default: 20. Range: 1 to 100.")
            .defineInRange("spiritGatePercentLesser", 20, 1, 100);

    public static final ForgeConfigSpec.IntValue SPIRIT_GATE_PERCENT_QUASI = BUILDER
            .comment("A quasi spirit's Output and Efficiency as a percentage of the gate caps.",
                     "Default: 40 (4 of each at the default caps). Range: 1 to 100.")
            .defineInRange("spiritGatePercentQuasi", 40, 1, 100);

    public static final ForgeConfigSpec.IntValue SPIRIT_GATE_PERCENT_NORMAL = BUILDER
            .comment("A normal spirit's Output and Efficiency as a percentage of the gate caps.",
                     "Default: 65 (6 of each at the default caps, since the result is rounded down).",
                     "Range: 1 to 100.")
            .defineInRange("spiritGatePercentNormal", 65, 1, 100);

    public static final ForgeConfigSpec.IntValue SPIRIT_GATE_PERCENT_GREAT = BUILDER
            .comment("A great spirit's Output and Efficiency as a percentage of the gate caps.",
                     "Default: 85 (8 of each at the default caps, since the result is rounded down).",
                     "Range: 1 to 100.")
            .defineInRange("spiritGatePercentGreat", 85, 1, 100);

    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_LESSER = BUILDER
            .comment("Mana pool a single contracted lesser spirit contributes. Elemental spirits have no",
                     "body, so their pool is a flat figure per rank rather than health-derived. Kept in step",
                     "with spiritSpellCapLesser so a grade holds as much mana as the spells it may grant.",
                     "Default: 250. Range: 1 to 1000000.")
            .defineInRange("spiritPoolLesser", 250, 1, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_QUASI = BUILDER
            .comment("Mana pool a single contracted quasi spirit contributes. Default: 500. Range: 1 to 1000000.")
            .defineInRange("spiritPoolQuasi", 500, 1, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_NORMAL = BUILDER
            .comment("Mana pool a single contracted normal spirit contributes. Default: 750. Range: 1 to 1000000.")
            .defineInRange("spiritPoolNormal", 750, 1, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_GREAT = BUILDER
            .comment("Mana pool a single contracted great spirit contributes. Default: 1500. Range: 1 to 1000000.")
            .defineInRange("spiritPoolGreat", 1500, 1, 1000000);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_SIPHON_PERCENT = BUILDER
            .comment("Percent of the normal mana charge rate a contracted spirit siphons from its user.",
                     "Spirits cannot draw mana from the atmosphere the way gate-bearers do — they feed off",
                     "their contractor instead, and only while that player permits it. Applies to spirits in",
                     "general, not just Beatrice. Default: 50. Range: 0 to 1000.")
            .defineInRange("spiritSiphonPercent", 50.0, 0.0, 1000.0);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private ConfigSpirit() {}
}
