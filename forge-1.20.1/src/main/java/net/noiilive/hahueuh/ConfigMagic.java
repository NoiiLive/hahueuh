package net.noiilive.hahueuh;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class ConfigMagic {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue OD_LIFESPAN_MULTIPLIER = BUILDER
            .comment("A player's max Od is their Lifespan multiplied by this. Od is far more potent than",
                     "mana, so its pool is deliberately the larger of the two -- spending it should be a",
                     "slow burn rather than something a player exhausts in a fight.",
                     "Default: 5. Range: 1 to 100.")
            .defineInRange("odLifespanMultiplier", 5, 1, 100);

    public static final ForgeConfigSpec.IntValue MANA_LIFESPAN_MULTIPLIER = BUILDER
            .comment("A player's max Mana is their Lifespan multiplied by this, independently of Od.",
                     "Default: 2. Range: 1 to 100.")
            .defineInRange("manaLifespanMultiplier", 2, 1, 100);

    public static final ForgeConfigSpec.IntValue GATE_OUTPUT_MAX = BUILDER
            .comment("Highest value a player's Gate Output can roll (rolled 1 to this, inclusive). Output is",
                     "per-tick mana throughput: it sets how fast a spell charges, and a spell demanding more",
                     "per tick than this can strain or outright fail the cast. Raising it makes strong gates",
                     "possible; the roll is uniform, so it also raises the average. Default: 10. Range: 1 to 1000.")
            .defineInRange("gateOutputMax", 10, 1, 1000);

    public static final ForgeConfigSpec.IntValue GATE_EFFICIENCY_MAX = BUILDER
            .comment("Highest value a player's Gate Efficiency can roll (rolled 1 to this, inclusive).",
                     "Efficiency divides a spell's mana cost relative to castEfficiencyBaseline, so a value",
                     "above the baseline spends less than the raw cost. Default: 10. Range: 1 to 1000.")
            .defineInRange("gateEfficiencyMax", 10, 1, 1000);

    public static final ForgeConfigSpec.DoubleValue MANA_CHARGE_PERCENT_PER_SECOND = BUILDER
            .comment("Percent of max Mana gained per second while holding the charge-mana key (default",
                     "Left Alt). Default: 10. Range: 0.01 to 1000.")
            .defineInRange("manaChargePercentPerSecond", 10.0, 0.01, 1000.0);

    public static final ForgeConfigSpec.IntValue GATE_STRAIN_DAMAGED = BUILDER
            .comment("Gate Strain (0-100) at or above which a player's Gate status auto-transitions to",
                     "Damaged — only while their current status is Open or Damaged; other statuses are",
                     "left alone regardless of Strain. Default: 75. Range: 1 to 100.")
            .defineInRange("gateStrainDamaged", 75, 1, 100);

    public static final ForgeConfigSpec.IntValue GATE_STRAIN_DESTROYED = BUILDER
            .comment("Gate Strain (0-100) at or above which a player's Gate status auto-transitions to",
                     "Destroyed (unsalvageable — never reverts even if Strain drops back down). Same",
                     "Open/Damaged-only restriction as gateStrainDamaged. Default: 100. Range: 1 to 100.")
            .defineInRange("gateStrainDestroyed", 100, 1, 100);

    public static final ForgeConfigSpec.IntValue OVERCHARGE_FREE_HEADROOM_PERCENT = BUILDER
            .comment("Charging mana is allowed to overcharge up to double (200%) a player's normal max mana.",
                     "This much overcharge, as a percentage of max mana above 100%, can be held with NO Gate",
                     "Strain at all — so a small or moderate overcharge is safe to sit on. Only overcharge",
                     "beyond this headroom strains the gate. Default: 50 (i.e. up to 150% is free).",
                     "Range: 0 to 100.")
            .defineInRange("overchargeFreeHeadroomPercent", 50, 0, 100);

    public static final ForgeConfigSpec.IntValue OVERCHARGE_STRAIN_PER_TIER_PER_SECOND = BUILDER
            .comment("Gate Strain added per second, per 10% overcharge tier BEYOND the free headroom",
                     "(overchargeFreeHeadroomPercent), while an overcharge is held. There is no longer any",
                     "one-time strain for reaching a tier — only this gentle sustained drip. E.g. at the",
                     "defaults (headroom 50, rate 1): 150% is free, 180% bleeds 3 Strain/sec, 200% bleeds 5.",
                     "Default: 1. Range: 0 to 100.")
            .defineInRange("overchargeStrainPerTierPerSecond", 1, 0, 100);

    public static final ForgeConfigSpec.IntValue CHUNK_AMBIENT_MANA_CAP = BUILDER
            .comment("Maximum ambient mana held in each chunk — the pool players draw from when charging",
                     "(the mana 'in the air'). A fresh/undrained chunk starts full at this cap; drain a",
                     "chunk dry and you can't charge there until it replenishes, so you must move on.",
                     "Default: 5000. Range: 1 to 100000000.")
            .defineInRange("chunkAmbientManaCap", 5000, 1, 100_000_000);

    public static final ForgeConfigSpec.DoubleValue CHUNK_REPLENISH_DAYS = BUILDER
            .comment("In-game days for a fully-drained chunk to replenish its ambient mana back to the",
                     "cap (chunkAmbientManaCap). Replenishment is linear and computed lazily, so chunks",
                     "refill even while unloaded — measured in game-time ticks (24000 per day); time the",
                     "server spends offline does not count. Default: 3. Range: 0.01 to 365.")
            .defineInRange("chunkReplenishDays", 3.0, 0.01, 365.0);

    public static final ForgeConfigSpec.IntValue MIASMA_CAP = BUILDER
            .comment("Maximum miasma (corruption) a chunk can hold. Raised by sin (Sloth/Greed) ability",
                     "use in that chunk; decays back toward 0 over time (miasmaDecayDays) when unused.",
                     "Default: 500. Range: 1 to 100000000.")
            .defineInRange("miasmaCap", 500, 1, 100_000_000);

    public static final ForgeConfigSpec.IntValue MIASMA_EFFECT_THRESHOLD_PERCENT = BUILDER
            .comment("Miasma concentration, as a percentage of miasmaCap, at/above which a chunk's",
                     "effects kick in: gate-bearing players standing there sicken (and go 'mad'), and",
                     "food harvested/killed there is contaminated. Below this, miasma is inert.",
                     "Default: 30. Range: 1 to 100.")
            .defineInRange("miasmaEffectThresholdPercent", 30, 1, 100);

    public static final ForgeConfigSpec.DoubleValue MIASMA_DECAY_DAYS = BUILDER
            .comment("In-game days for a fully-saturated chunk's miasma to decay from the cap back to 0",
                     "with no further ability use. Linear and computed lazily (fades even while the chunk",
                     "is unloaded; offline server time does not count). Default: 3. Range: 0.01 to 365.")
            .defineInRange("miasmaDecayDays", 3.0, 0.01, 365.0);

    public static final ForgeConfigSpec.IntValue MIASMA_PER_SINGLE_USE = BUILDER
            .comment("Miasma added to a chunk each time a single-use sin ability is activated there",
                     "(by a player, a Finger recipient, or an authority-wielding mob). Default: 1.",
                     "Range: 0 to 100000000.")
            .defineInRange("miasmaPerSingleUse", 1, 0, 100_000_000);

    public static final ForgeConfigSpec.IntValue MIASMA_PER_TOGGLE_SECOND = BUILDER
            .comment("Miasma added to a chunk each second a sustained/toggle sin ability (Lion's Heart,",
                     "Material Phase, summoned Unseen Hands, Visions, Shifts, Book of Wisdom, etc.) is",
                     "active there. Default: 1. Range: 0 to 100000000.")
            .defineInRange("miasmaPerToggleSecond", 1, 0, 100_000_000);


    public static final ForgeConfigSpec.DoubleValue CAST_EFFICIENCY_BASELINE = BUILDER
            .comment("Baseline Gate Efficiency for spell mana cost. A spell's raw mana cost is scaled by",
                     "(this / the caster's Efficiency): a caster at exactly this Efficiency pays the raw",
                     "cost, higher Efficiency pays less, lower Efficiency pays more (e.g. at baseline 5,",
                     "Efficiency 10 halves the cost and Efficiency 2 makes it 2.5x). Default: 5. Range: 1 to 10.")
            .defineInRange("castEfficiencyBaseline", 5.0, 1.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue CAST_FAIL_RATIO = BUILDER
            .comment("A spell fails outright if its manaPerTick divided by the caster's Gate Output is at or",
                     "above this ratio — i.e. the spell demands far more flow per tick than the gate can give.",
                     "A failed cast applies the fatigue debuff and strain below instead of casting. Between",
                     "1 and this ratio, the cast still succeeds but strains the gate. Default: 3. Range: 1 to 100.")
            .defineInRange("castFailRatio", 3.0, 1.0, 100.0);

    public static final ForgeConfigSpec.IntValue CAST_FAIL_FATIGUE_SECONDS = BUILDER
            .comment("Duration, in seconds, of the heavy Fatigue debuff (Weakness + Mining Fatigue) applied",
                     "when a cast fails outright. Default: 10. Range: 0 to 3600.")
            .defineInRange("castFailFatigueSeconds", 10, 0, 3600);

    public static final ForgeConfigSpec.IntValue CAST_FAIL_FATIGUE_AMPLIFIER = BUILDER
            .comment("Amplifier (0 = level I) of the Weakness + Mining Fatigue applied on a failed cast.",
                     "Default: 2 (level III). Range: 0 to 255.")
            .defineInRange("castFailFatigueAmplifier", 2, 0, 255);

    public static final ForgeConfigSpec.IntValue CAST_FAIL_STRAIN = BUILDER
            .comment("Gate Strain added when a cast fails outright (the difference was too great). Default: 15.",
                     "Range: 0 to 100.")
            .defineInRange("castFailStrain", 15, 0, 100);

    public static final ForgeConfigSpec.IntValue CAST_STRAIN_PER_SECOND = BUILDER
            .comment("Gate Strain added per second while sustaining a cast whose manaPerTick exceeds the",
                     "caster's Gate Output (the gate is queuing energy it can't release fast enough).",
                     "Default: 2. Range: 0 to 100.")
            .defineInRange("castStrainPerSecond", 2, 0, 100);


    public static final ForgeConfigSpec.DoubleValue SPELL_HEAT_PER_MANA_PER_TICK = BUILDER
            .comment("Heat a cast adds to the caster's Gate = the spell's raw manaPerTick multiplied by",
                     "this. Heat is capped at the caster max Mana, and bleeds off over spellHeatDecaySeconds",
                     "or clears instantly by sleeping. Casting",
                     "past the cap doesn't add more heat — instead it strains the Gate by exactly the",
                     "amount that would have overflowed the cap. E.g. on a 100-max gate, a 25-heat spell",
                     "(manaPerTick 5 at this default) can be cast 4 times heat-free; a 5th cast (already at",
                     "the 100 cap) strains the gate by the full 25; casting at 90 heat instead strains by",
                     "just the 15 that would have overflowed. Default: 5. Range: 0.01 to 1000.")
            .defineInRange("spellHeatPerManaPerTick", 5.0, 0.01, 1000.0);

    public static final ForgeConfigSpec.IntValue SPELL_HEAT_DECAY_SECONDS = BUILDER
            .comment("How long Gate heat takes to bleed away to nothing once you stop casting. The countdown",
                     "restarts every time you gain heat, and always empties the bar over exactly this long —",
                     "so 10 heat and a full bar both finish at the same moment, the full bar just falls much",
                     "faster. Sleeping through a night clears heat instantly instead. Default: 900 (15",
                     "minutes). Range: 1 to 100000.")
            .defineInRange("spellHeatDecaySeconds", 900, 1, 100_000);

    public static final ForgeConfigSpec.IntValue GATE_STRAIN_DECAY_SECONDS = BUILDER
            .comment("How long Gate strain takes to bleed away to nothing, on the same countdown-from-last-gain",
                     "rule as spellHeatDecaySeconds. Unlike heat, sleeping does NOT clear strain — you can only",
                     "wait it off. Note this only lowers the strain number; a Gate already knocked down to",
                     "Damaged or Destroyed stays that way. Default: 1200 (20 minutes). Range: 1 to 100000.")
            .defineInRange("gateStrainDecaySeconds", 1200, 1, 100_000);


    public static final ForgeConfigSpec.BooleanValue CRIPPLED_ENABLED = BUILDER
            .comment("Whether spending Od to 0 inflicts the permanent, irreversible crippled ('withered')",
                     "state at all. If disabled, spending Od to 0 instead just refills Od (as though the",
                     "player had died) and locks out every magic skill for crippledMagicLockoutMinutes —",
                     "a much softer punishment. Default: true.")
            .define("crippledEnabled", true);

    public static final ForgeConfigSpec.IntValue CRIPPLED_MAGIC_LOCKOUT_MINUTES = BUILDER
            .comment("When crippledEnabled is false, spending Od to 0 locks every magic skill's cooldown for",
                     "this many minutes instead of permanently crippling the player. Default: 20.",
                     "Range: 0 to 1440.")
            .defineInRange("crippledMagicLockoutMinutes", 20, 0, 1440);

    public static final ForgeConfigSpec.BooleanValue MOB_MAGIC_ENABLED = BUILDER
            .comment("If true, mobs on mobMagicEligibleEntities may roll into magic users: they simulate a",
                     "gate (output and efficiency), charge mana, and cast spells at their targets. Mobs never",
                     "take strain and their gates are never damaged, defective or destroyed — a mob either",
                     "rolls into a magic user or behaves as though its gate were merely partly open.",
                     "Default: true.")
            .define("mobMagicEnabled", true);

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MOB_MAGIC_ELIGIBLE_ENTITIES = BUILDER
            .comment("Entity types eligible to roll into magic users when mobMagicEnabled is true.",
                     "Use full entity type ids, e.g. \"minecraft:witch\". Default: the same list used for",
                     "Witch Factor eligibility (see mobWitchFactorEligibleEntities).")
            .defineList("mobMagicEligibleEntities",
                    List.of("minecraft:villager", "minecraft:zombie_villager", "minecraft:pillager", "minecraft:vindicator",
                            "minecraft:evoker", "minecraft:zombie", "minecraft:husk", "minecraft:drowned",
                            "minecraft:skeleton", "minecraft:stray", "minecraft:creeper", "minecraft:enderman"),
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ForgeConfigSpec.DoubleValue MOB_MAGIC_USER_CHANCE = BUILDER
            .comment("Percent chance an eligible mob rolls into a magic user the first time it is considered.",
                     "A failed roll is permanent for that mob and leaves it with the equivalent of a partly",
                     "open gate — it can never cast. Default: 5. Range: 0 to 100.")
            .defineInRange("mobMagicUserChance", 5.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue MOB_MAGIC_EXTRA_SCHOOL_CHANCE = BUILDER
            .comment("Percent chance a magic-user mob rolls an ADDITIONAL magic type beyond its first. The",
                     "first type is always free; this roll repeats, decaying by mobMagicExtraSchoolDecay each",
                     "time, until it fails or the mob holds all six. At the defaults the chances are 35, 28,",
                     "21, 14 and 7 percent, so more than two types is rare and all six is extremely rare.",
                     "Default: 35. Range: 0 to 100.")
            .defineInRange("mobMagicExtraSchoolChance", 35.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue MOB_MAGIC_EXTRA_SCHOOL_DECAY = BUILDER
            .comment("Percentage points subtracted from mobMagicExtraSchoolChance after each successful extra",
                     "magic type roll. Default: 7. Range: 0 to 100.")
            .defineInRange("mobMagicExtraSchoolDecay", 7.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue MOB_MANA_PER_HEALTH = BUILDER
            .comment("Mana capacity for a magic-user mob is its max health multiplied by this. Mobs have no",
                     "Od, so health stands in for the player's Od-derived pool — a 20 HP zombie gets 200 mana",
                     "and a 40 HP enderman twice that. They charge to 150% of it (the ceiling a player reaches",
                     "just before overcharge strain begins) and then stop. Default: 10. Range: 0.01 to 10000.")
            .defineInRange("mobManaPerHealth", 10.0, 0.01, 10000.0);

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

    public static final ForgeConfigSpec.IntValue MAGIC_SPELL_CAP_NOVICE = BUILDER
            .comment("Highest total mana cost of a spell a player may cast from their OWN gate while their",
                     "Magic stat is below magicSpellLevelAdept. Spells past this ceiling can still be cast if",
                     "a contracted spirit of that school is strong enough to carry them.",
                     "Default: 250. Range: 0 to 1000000.")
            .defineInRange("magicSpellCapNovice", 250, 0, 1000000);

    public static final ForgeConfigSpec.IntValue MAGIC_SPELL_CAP_ADEPT = BUILDER
            .comment("Native spell cost ceiling from magicSpellLevelAdept upward. Default: 500.",
                     "Range: 0 to 1000000.")
            .defineInRange("magicSpellCapAdept", 500, 0, 1000000);

    public static final ForgeConfigSpec.IntValue MAGIC_SPELL_CAP_EXPERT = BUILDER
            .comment("Native spell cost ceiling from magicSpellLevelExpert upward. Default: 750.",
                     "Range: 0 to 1000000.")
            .defineInRange("magicSpellCapExpert", 750, 0, 1000000);

    public static final ForgeConfigSpec.IntValue MAGIC_SPELL_CAP_MASTER = BUILDER
            .comment("Native spell cost ceiling from magicSpellLevelMaster upward. Default: 1500.",
                     "Range: 0 to 1000000.")
            .defineInRange("magicSpellCapMaster", 1500, 0, 1000000);

    public static final ForgeConfigSpec.IntValue MAGIC_SPELL_LEVEL_ADEPT = BUILDER
            .comment("Magic stat level at which the native spell ceiling rises to magicSpellCapAdept.",
                     "A stat's level cap is its Capacity times statCapPerCapacity, so a low Capacity roll can",
                     "put the higher bands permanently out of reach and leave spirits as the only way up.",
                     "Default: 15. Range: 1 to 10000.")
            .defineInRange("magicSpellLevelAdept", 15, 1, 10000);

    public static final ForgeConfigSpec.IntValue MAGIC_SPELL_LEVEL_EXPERT = BUILDER
            .comment("Magic stat level at which the native spell ceiling rises to magicSpellCapExpert.",
                     "Default: 40. Range: 1 to 10000.")
            .defineInRange("magicSpellLevelExpert", 40, 1, 10000);

    public static final ForgeConfigSpec.IntValue MAGIC_SPELL_LEVEL_MASTER = BUILDER
            .comment("Magic stat level at which the native spell ceiling rises to magicSpellCapMaster.",
                     "Default: 80. Range: 1 to 10000.")
            .defineInRange("magicSpellLevelMaster", 80, 1, 10000);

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
    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_LESSER = BUILDER
            .comment("Mana pool a single contracted lesser spirit contributes. Elemental spirits have no",
                     "body, so their pool is a flat figure per rank rather than health-derived.",
                     "Default: 100. Range: 1 to 1000000.")
            .defineInRange("spiritPoolLesser", 100, 1, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_QUASI = BUILDER
            .comment("Mana pool a single contracted quasi spirit contributes. Default: 250. Range: 1 to 1000000.")
            .defineInRange("spiritPoolQuasi", 250, 1, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_NORMAL = BUILDER
            .comment("Mana pool a single contracted normal spirit contributes. Default: 500. Range: 1 to 1000000.")
            .defineInRange("spiritPoolNormal", 500, 1, 1000000);

    public static final ForgeConfigSpec.IntValue SPIRIT_POOL_GREAT = BUILDER
            .comment("Mana pool a single contracted great spirit contributes. Default: 1000. Range: 1 to 1000000.")
            .defineInRange("spiritPoolGreat", 1000, 1, 1000000);

    public static final ForgeConfigSpec.BooleanValue CHANT_LOCAL_ONLY = BUILDER
            .comment("Whether spell chant messages are local. When true they reach only players within",
                     "64 blocks of the caster, in the same dimension. When false every chant is announced",
                     "server-wide. Applies to players and casting spirits alike. Default: true.")
            .define("chantLocalOnly", true);

    public static final ForgeConfigSpec.DoubleValue SPIRIT_SIPHON_PERCENT = BUILDER
            .comment("Percent of the normal mana charge rate a contracted spirit siphons from its user.",
                     "Spirits cannot draw mana from the atmosphere the way gate-bearers do — they feed off",
                     "their contractor instead, and only while that player permits it. Applies to spirits in",
                     "general, not just Beatrice. Default: 50. Range: 0 to 1000.")
            .defineInRange("spiritSiphonPercent", 50.0, 0.0, 1000.0);

    public static final ForgeConfigSpec.IntValue MOB_CAST_ATTEMPT_SECONDS = BUILDER
            .comment("How often (in seconds) a magic-user mob with a target considers starting a spell.",
                     "Default: 3. Range: 1 to 600.")
            .defineInRange("mobCastAttemptSeconds", 3, 1, 600);

    public static final ForgeConfigSpec.IntValue MOB_MAGIC_RETALIATION_SECONDS = BUILDER
            .comment("How long (in seconds) a normally-passive magic-user mob stays angry at whoever last hurt",
                     "it, so it can fight back with spells. A mob that already has its own melee AI is",
                     "unaffected. Default: 30. Range: 0 to 3600.")
            .defineInRange("mobMagicRetaliationSeconds", 30, 0, 3600);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ConfigMagic() {}
}
