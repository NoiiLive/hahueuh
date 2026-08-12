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


    public static final ForgeConfigSpec.BooleanValue STARTING_MAGIC_ENABLED = BUILDER
            .comment("Whether players roll for magic they are born with the first time they join. With this",
                     "off nobody is granted a school at birth and every roll below is skipped.",
                     "Default: true.")
            .define("startingMagicEnabled", true);

    public static final ForgeConfigSpec.DoubleValue STARTING_MAGIC_NONE_CHANCE = BUILDER
            .comment("Chance, in percent, that a player's FIRST starting-magic roll grants nothing. The",
                     "remainder is their chance at a school, so the default 75 means a 25% chance to be born",
                     "with at least one. Default: 75. Range: 0 to 100.")
            .defineInRange("startingMagicNoneChance", 75.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue STARTING_MAGIC_DECAY = BUILDER
            .comment("Percentage points removed from the success chance for each EXTRA school after the",
                     "first, so knowing several is progressively rarer. A player keeps rolling until one",
                     "fails or they hold all six. Because the rolls compound, even a shallow decay thins",
                     "out fast: at the defaults the chain runs 25/23/21/19/17/15, which works out to about",
                     "a fivefold drop per extra school -- 20% for one, 1 in 22 for two, 1 in 102 for three,",
                     "1 in 525 for four, 1 in 3000 for five, 1 in 17000 for all six.",
                     "Default: 2. Range: 0 to 100.")
            .defineInRange("startingMagicDecay", 2.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue STARTING_MAGIC_MINIMUM_CHANCE = BUILDER
            .comment("Floor the starting-magic chance never decays below, which sets the odds of the last",
                     "few schools. It only bites if startingMagicDecay is steep enough to drive the chain",
                     "below it, so at the default decay it never engages. Set to 0 to let a steep decay run",
                     "all the way to impossible. Default: 10. Range: 0 to 100.")
            .defineInRange("startingMagicMinimumChance", 10.0, 0.0, 100.0);


    public static final ForgeConfigSpec.DoubleValue STARTING_GATE_DEFECTIVE_CHANCE = BUILDER
            .comment("Chance, in percent, that a player is born with a DEFECTIVE Gate. This is rolled",
                     "independently of the starting-magic roll, so it can land on someone who rolled no",
                     "magic and on someone who rolled several. A defective gate then splits evenly between",
                     "its two variants. Otherwise the gate opens from the magic roll: Partly Open for a",
                     "player born with no magic, Open for one born with at least one school.",
                     "Default: 5. Range: 0 to 100.")
            .defineInRange("startingGateDefectiveChance", 5.0, 0.0, 100.0);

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
                            "minecraft:skeleton", "minecraft:stray", "minecraft:creeper", "minecraft:enderman",
                            "minecraft:piglin", "minecraft:zombified_piglin", "minecraft:piglin_brute"),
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

    public static final ForgeConfigSpec.BooleanValue CHANT_LOCAL_ONLY = BUILDER
            .comment("Whether spell chant messages are local. When true they reach only players within",
                     "64 blocks of the caster, in the same dimension. When false every chant is announced",
                     "server-wide. Applies to players and casting spirits alike. Default: true.")
            .define("chantLocalOnly", true);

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
