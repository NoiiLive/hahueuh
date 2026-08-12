package net.noiilive.hahueuh;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class ConfigDivineProtection {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Whether Divine Protections are rolled at all. With this off nobody is granted one and",
                     "every roll below is skipped. Default: true.")
            .define("divineProtectionsEnabled", true);

    public static final ModConfigSpec.DoubleValue NONE_CHANCE = BUILDER
            .comment("Chance, in percent, that a player's FIRST Divine Protection roll grants nothing. The",
                     "remainder is their chance at a protection, so the default 75 means a 25% chance to be",
                     "born with at least one. Rolls happen once, the first time a player joins the world.",
                     "Default: 75. Range: 0 to 100.")
            .defineInRange("noneChance", 75.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue EXTRA_ROLL_DECAY = BUILDER
            .comment("Percentage points removed from the success chance for each EXTRA protection after the",
                     "first, so multiples are progressively rarer. A player keeps rolling until one fails.",
                     "At the defaults the chain runs 25% for a first, 15% for a second, 5% for a third, then",
                     "0% — so four is impossible. Default: 10. Range: 0 to 100.")
            .defineInRange("extraRollDecay", 10.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue WEIGHT_COMMON = BUILDER
            .comment("Relative weight of the Common tier when a protection is granted. The four weights are",
                     "compared against each other, so the defaults (15/5/3/1) make Common roughly 62% of all",
                     "granted protections. Set to 0 to stop that tier appearing. Default: 15. Range: 0 to 10000.")
            .defineInRange("rarityWeightCommon", 15.0, 0.0, 10000.0);

    public static final ModConfigSpec.DoubleValue WEIGHT_RARE = BUILDER
            .comment("Relative weight of the Rare tier when a protection is granted. Default: 5. Range: 0 to 10000.")
            .defineInRange("rarityWeightRare", 5.0, 0.0, 10000.0);

    public static final ModConfigSpec.DoubleValue WEIGHT_LEGENDARY = BUILDER
            .comment("Relative weight of the Legendary tier when a protection is granted. Default: 3. Range: 0 to 10000.")
            .defineInRange("rarityWeightLegendary", 3.0, 0.0, 10000.0);

    public static final ModConfigSpec.DoubleValue WEIGHT_DIVINE = BUILDER
            .comment("Relative weight of the Divine tier when a protection is granted. Default: 1. Range: 0 to 10000.")
            .defineInRange("rarityWeightDivine", 1.0, 0.0, 10000.0);


    public static final ModConfigSpec.DoubleValue DEATH_GOD_DAMAGE_PER_LEVEL = BUILDER
            .comment("Damage each Eternal Bleeding level deals per damage interval. The wound's level rises as",
                     "the Death God's holder lands more hits and falls off with distance, so this is the",
                     "damage at one level. Default: 1. Range: 0 to 1000.")
            .defineInRange("deathGodDamagePerLevel", 1.0, 0.0, 1000.0);

    public static final ModConfigSpec.IntValue DEATH_GOD_DAMAGE_INTERVAL_SECONDS = BUILDER
            .comment("How often, in seconds, an open Eternal Bleeding wound deals its damage.",
                     "Default: 2. Range: 1 to 600.")
            .defineInRange("deathGodDamageIntervalSeconds", 2, 1, 600);


    public static final ModConfigSpec.DoubleValue DEATH_GOD_DAMAGE_EXPONENT = BUILDER
            .comment("Curve applied to the wound level before damage: damage = deathGodDamagePerLevel times",
                     "level raised to this power. 1 makes the bleed scale in a straight line; the default 1.2",
                     "makes deep wounds bite far harder than shallow ones. With the other defaults that gives",
                     "1 damage every 2s at level 1 -- about 0.5 health a second, slightly worse than natural",
                     "regeneration, so it nags rather than kills -- rising to roughly 16 damage every 2s at",
                     "level 10, which outpaces anything a player can drink. Default: 1.2. Range: 0.1 to 5.")
            .defineInRange("deathGodDamageExponent", 1.2, 0.1, 5.0);

    public static final ModConfigSpec.IntValue DEATH_GOD_MAX_LEVEL = BUILDER
            .comment("Highest level an Eternal Bleeding wound can stack to from repeated hits by the same",
                     "attacker. At the default curve level 1 is a nagging bleed you can out-heal with food,",
                     "while level 10 outpaces even constant healing potions. Default: 10. Range: 1 to 100.")
            .defineInRange("deathGodMaxLevel", 10, 1, 100);

    public static final ModConfigSpec.DoubleValue DEATH_GOD_FALLOFF_BLOCKS = BUILDER
            .comment("Distance, in blocks, over which an Eternal Bleeding wound decays from its stacked level",
                     "down to level 1. The victim feels the full wound stood next to the one who cut them and",
                     "the least at this range or beyond, and it climbs back as they close again. An attacker",
                     "who is offline or in another dimension counts as beyond this range.",
                     "Default: 100. Range: 1 to 10000.")
            .defineInRange("deathGodFalloffBlocks", 100.0, 1.0, 10000.0);

    public static final ModConfigSpec.DoubleValue SWORD_SAINT_TRANSFER_CHANCE = BUILDER
            .comment("Chance, as a percentage, that the Sword Saint protection abandons its holder on any given",
                     "tick and settles on another player who is online. The holder does not have to be online",
                     "for this to fire. The default 0.0001% works out to roughly fourteen hours of play before",
                     "it triggers. Set to 0 to pin the protection to whoever holds it. Default: 0.0001.")
            .defineInRange("swordSaintTransferChancePerTick", 0.0001, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue SWORD_SAINT_GLOW_RADIUS = BUILDER
            .comment("How far, in blocks, the Sword Saint sees the yellow outline around Dragon Sword Reid and",
                     "around anything carrying it. Beyond this the sword is still theirs to find, just not lit",
                     "up. Default: 128. Range: 16 to 512.")
            .defineInRange("swordSaintGlowRadius", 128.0, 16.0, 512.0);

    public static final ModConfigSpec.IntValue TELEPATHY_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of the Telepathy skill. Default: 3. Range: 0 to 3600.")
            .defineInRange("telepathyCooldownSeconds", 3, 0, 3600);

    public static final ModConfigSpec.IntValue CLOSE_WOUND_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of the Death God's Close Wound skill. Default: 3.",
                     "Range: 0 to 3600.")
            .defineInRange("closeWoundCooldownSeconds", 3, 0, 3600);

    public static final ModConfigSpec.IntValue OPEN_WOUND_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of the Death God's Open Wound skill. Default: 5.",
                     "Range: 0 to 3600.")
            .defineInRange("openWoundCooldownSeconds", 5, 0, 3600);

    public static final ModConfigSpec.BooleanValue OD_LAGNA_TAKES_SWORD_SAINT = BUILDER
            .comment("If true, an Od-Lagna holder who swings a sword may take Divine Protection of the Sword",
                     "Saint off whoever currently holds it, the same way the protection command reassigns a",
                     "unique. Set false and they can still earn it while nobody holds it, but never off another",
                     "player — so somebody else can roll Sword Saint and keep it. Default: true.")
            .define("odLagnaTakesSwordSaint", true);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> OD_LAGNA_BLOCKED = BUILDER
            .comment("Protections that Divine Protection of Od-Lagna can never earn on its own. The Od-Lagna",
                     "holder is barred from magic entirely and instead earns protections by doing the things",
                     "they represent, but these are either handed out by the world rather than by deed, or would",
                     "undo the cost. Od-Lagna itself is always excluded and never needs listing.")
            .defineList("odLagnaBlockedProtections", List.of("hahueuh:sorcery", "hahueuh:usurpation",
                            "hahueuh:death_god", "hahueuh:gathering_spirits", "hahueuh:sun", "hahueuh:moon",
                            "hahueuh:affinity_fire", "hahueuh:affinity_water", "hahueuh:affinity_earth",
                            "hahueuh:affinity_wind", "hahueuh:affinity_yin", "hahueuh:affinity_yang"),
                    () -> "hahueuh:example_protection",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.DoubleValue OD_LAGNA_JUDGEMENT_RANGE = BUILDER
            .comment("How close, in blocks, an Od-Lagna holder must be to somebody who holds any Divine",
                     "Protection before they earn Judgement from it. 0 disables that one trigger.",
                     "Default: 16. Range: 0 to 128.")
            .defineInRange("odLagnaJudgementRange", 16.0, 0.0, 128.0);

    public static final ModConfigSpec.IntValue OD_LAGNA_MENDING_LEVEL = BUILDER
            .comment("Strength of the Regeneration an Od-Lagna holder receives while injured. Spirits are drawn",
                     "to them and close their wounds without any contract, so this needs no mana and no spirit",
                     "of their own. 1 is Regeneration I. 0 disables the healing but keeps the spirit particles.",
                     "Default: 3. Range: 0 to 10.")
            .defineInRange("odLagnaMendingLevel", 3, 0, 10);

    public static final ModConfigSpec.IntValue OD_LAGNA_MENDING_PARTICLES = BUILDER
            .comment("How many water spirit particles gather around an injured Od-Lagna holder each second.",
                     "Water is the healing element, so the spirits drawn to their wounds are always water ones,",
                     "but each particle picks a random spirit tier so the swarm is a mix. 0 disables the",
                     "particles but keeps the healing. Default: 6. Range: 0 to 64.")
            .defineInRange("odLagnaMendingParticles", 6, 0, 64);

    public static final ModConfigSpec.IntValue OD_LAGNA_ACTIONS_TO_LEARN = BUILDER
            .comment("How many times an Od-Lagna holder must perform a deed before the matching protection is",
                     "granted. 1 means the very first time, as it always used to. Set it to 100 and they must",
                     "swing a sword a hundred times for Sword Saint, take a hundred falls for Air Dashing, and",
                     "so on. Each protection counts its own deeds separately and the tally persists.",
                     "Phoenix ignores this entirely and is still granted on every death, since it is what keeps",
                     "the holder alive. Default: 5. Range: 1 to 100000.")
            .defineInRange("odLagnaActionsToLearn", 5, 1, 100000);

    public static final ModConfigSpec.BooleanValue OD_LAGNA_CAN_REQUEST = BUILDER
            .comment("Whether an Od-Lagna holder may use Request Protection to ask for a protection directly",
                     "instead of earning it by deed. Turn this off and the skill refuses. Default: true.")
            .define("odLagnaCanRequest", true);

    public static final ModConfigSpec.DoubleValue OD_LAGNA_REQUEST_CHANCE = BUILDER
            .comment("Chance, in percent, that a Request Protection attempt is accepted. A refusal still spends",
                     "the cooldown. Default: 50. Range: 0 to 100.")
            .defineInRange("odLagnaRequestChance", 50.0, 0.0, 100.0);

    public static final ModConfigSpec.IntValue OD_LAGNA_REQUEST_COOLDOWN_MINUTES = BUILDER
            .comment("Cooldown, in minutes, between uses of Request Protection. Default: 20. Range: 0 to 1440.")
            .defineInRange("odLagnaRequestCooldownMinutes", 20, 0, 1440);

    public static final ModConfigSpec.IntValue OD_LAGNA_REMOVE_COOLDOWN_MINUTES = BUILDER
            .comment("Cooldown, in minutes, between uses of Remove Protection. Default: 5. Range: 0 to 1440.")
            .defineInRange("odLagnaRemoveCooldownMinutes", 5, 0, 1440);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> OD_LAGNA_REQUEST_BLOCKED = BUILDER
            .comment("Protections that Request Protection will never offer. This is a SEPARATE list from",
                     "odLagnaBlockedProtections: that one says what cannot be EARNED by deed, this one says what",
                     "cannot be ASKED for. So Usurpation or the Sun can stay unearnable while remaining",
                     "requestable. The default holds only what an Od-Lagna holder can never use at all, being",
                     "barred from magic. Od-Lagna itself is always excluded and never needs listing.")
            .defineList("odLagnaRequestBlockedProtections", List.of("hahueuh:usurpation","hahueuh:sorcery", "hahueuh:gathering_spirits",
                            "hahueuh:affinity_fire", "hahueuh:affinity_water", "hahueuh:affinity_earth",
                            "hahueuh:affinity_wind", "hahueuh:affinity_yin", "hahueuh:affinity_yang"),
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.IntValue SECOND_COMING_MEMORY_SECONDS = BUILDER
            .comment("How long, in seconds, a holder of Second Coming or First Sight remembers an attack. Both",
                     "protections read the same memory from opposite ends: First Sight dodges an attack the very",
                     "first time it is ever used on them, and Second Coming dodges every repeat after one has",
                     "landed. Holding both therefore covers the first use and all later ones. An attack is",
                     "remembered by its damage type together with whatever actually struck them, so learning a",
                     "zombie's fist does not teach them a skeleton's arrow. The whole memory empties once they have",
                     "neither attacked nor been attacked for this long, and everything must be learned again.",
                     "Neither dodges what cannot be dodged, nor anything while rooted in place.",
                     "Default: 300, i.e. five minutes. Range: 1 to 86400.")
            .defineInRange("secondComingMemorySeconds", 300, 1, 86400);

    public static final ModConfigSpec.IntValue FIRST_SIGHT_SLOWNESS_LIMIT = BUILDER
            .comment("Slowness level at which Divine Protection of First Sight stops working. The holder dodges",
                     "everything that has an attacker behind it, magic included, but only while they can still",
                     "move: being Crystallized or sealed by Ol Shamak also switches it off, as does any attack",
                     "there is no dodging, such as the constant pull of Ul Shamak and Al Karum.",
                     "Set to 1 to make any Slowness at all disable it. Default: 3. Range: 1 to 256.")
            .defineInRange("firstSightSlownessLimit", 3, 1, 256);

    public static final ModConfigSpec.BooleanValue USURP_TAKES_UNIQUES = BUILDER
            .comment("If true, Usurpation may take a unique Divine Protection — Death God, Sorcery, Phoenix and",
                     "anything else listed in uniqueProtections — straight off its holder. If false it can only",
                     "take protections that several people could hold at once. Divine Protection of the Sword",
                     "Saint is never usurpable either way: it moves on its own terms.",
                     "Note this governs a player using the skill. A mob holding Usurpation never takes a unique,",
                     "so one can never be locked away inside something a player cannot take it back from.",
                     "Default: true.")
            .define("usurpationTakesUniques", true);

    public static final ModConfigSpec.IntValue USURP_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of Usurpation's Usurp skill. Default: 1800, i.e. thirty",
                     "minutes. Range: 0 to 86400.")
            .defineInRange("usurpCooldownSeconds", 1800, 0, 86400);

    public static final ModConfigSpec.DoubleValue USURP_RANGE = BUILDER
            .comment("How far away, in blocks, the Usurp target may stand. Default: 16. Range: 1 to 128.")
            .defineInRange("usurpRange", 16.0, 1.0, 128.0);

    public static final ModConfigSpec.DoubleValue GATHERING_SPIRITS_RARITY_MULTIPLIER = BUILDER
            .comment("How hard Gathering Spirits tilts a commune toward rarer spirits. Each rank above lesser has",
                     "its weight multiplied by this value raised to the rank's position, so at the default 1.5 a",
                     "quasi spirit is 1.5x as likely, a normal one 2.25x and a great one 3.4x, on top of the max",
                     "affinity the protection already grants. 1 disables the tilt and leaves only the affinity.",
                     "Default: 1.5. Range: 1 to 10.")
            .defineInRange("gatheringSpiritsRarityMultiplier", 1.5, 1.0, 10.0);

    public static final ModConfigSpec.IntValue JUDGE_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of Judgement's Judge skill. Default: 5. Range: 0 to 3600.")
            .defineInRange("judgeCooldownSeconds", 5, 0, 3600);

    public static final ModConfigSpec.DoubleValue JUDGE_RANGE = BUILDER
            .comment("How far away, in blocks, Judge can read an entity. Default: 16. Range: 1 to 128.")
            .defineInRange("judgeRange", 16.0, 1.0, 128.0);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> RIDING_ANIMALS_BLACKLIST = BUILDER
            .comment("Entity types that Riding Animals may NOT be used on, by full entity type id. The default",
                     "covers the mod's own bodied spirits, other players, every humanoid in the mob-magic",
                     "eligibility list, and the piglin family. Clear the list to allow riding anything.")
            .defineList("ridingAnimalsBlacklist",
                    List.of("hahueuh:puck", "hahueuh:beatrice", "minecraft:player",
                            "minecraft:villager", "minecraft:zombie_villager", "minecraft:pillager",
                            "minecraft:vindicator", "minecraft:evoker", "minecraft:zombie", "minecraft:husk",
                            "minecraft:drowned", "minecraft:skeleton", "minecraft:stray", "minecraft:creeper",
                            "minecraft:enderman", "minecraft:piglin", "minecraft:piglin_brute",
                            "minecraft:zombified_piglin"),
                    () -> "minecraft:villager",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.IntValue ROASTED_FOOD_SECONDS = BUILDER
            .comment("How long, in seconds, the Saturation effect lasts on food a Roasted Food holder cooked in",
                     "a furnace or smoker. Default: 15. Range: 1 to 3600.")
            .defineInRange("roastedFoodSaturationSeconds", 15, 1, 3600);

    public static final ModConfigSpec.IntValue FLAVOR_KING_SECONDS = BUILDER
            .comment("How long, in seconds, the Saturation and Regeneration effects last on food a Flavor King",
                     "made. A Flavor King's cooking overrides Roasted Food when a player holds both.",
                     "Default: 30. Range: 1 to 3600.")
            .defineInRange("flavorKingEffectSeconds", 30, 1, 3600);

    public static final ModConfigSpec.DoubleValue CLOUDS_LEVEL = BUILDER
            .comment("The Y level at or above which Divine Protection of Clouds lets its holder walk on air.",
                     "192 is where vanilla draws clouds in the overworld. Dropping below this height ends the",
                     "air walk and the holder falls. Default: 192. Range: -512 to 1024.")
            .defineInRange("cloudsWalkLevel", 192.0, -512.0, 1024.0);

    public static final ModConfigSpec.DoubleValue AIR_DASH_STRENGTH = BUILDER
            .comment("How hard the Air Dash skill throws its user, in blocks per tick, along the direction they",
                     "are looking. Default: 1.2. Range: 0.1 to 10.")
            .defineInRange("airDashStrength", 1.2, 0.1, 10.0);

    public static final ModConfigSpec.DoubleValue AIR_DASH_LANDING_STRENGTH = BUILDER
            .comment("How hard the automatic landing dash throws an Air Dashing holder when they hit the ground",
                     "from a fall that would otherwise have hurt. Horizontal only, along their facing.",
                     "Default: 0.8. Range: 0 to 10.")
            .defineInRange("airDashLandingStrength", 0.8, 0.0, 10.0);

    public static final ModConfigSpec.IntValue AIR_DASH_SLOW_FALL_TICKS = BUILDER
            .comment("How long Slow Falling lasts after an Air Dash, in ticks. The default 30 (1.5s) just",
                     "outlasts the default one second cooldown. 0 disables it. Default: 30. Range: 0 to 12000.")
            .defineInRange("airDashSlowFallTicks", 30, 0, 12000);

    public static final ModConfigSpec.IntValue AIR_DASH_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of Air Dash. Default: 1. Range: 0 to 3600.")
            .defineInRange("airDashCooldownSeconds", 1, 0, 3600);



    public static final ModConfigSpec.DoubleValue PHOENIX_NEXT_CHANCE = BUILDER
            .comment("Chance, as a percentage, that spending Divine Protection of the Phoenix rekindles it as",
                     "\"Phoenix: Next\" instead of being used up. Each rekindle appends another \"Next\" to the",
                     "name. Failing the roll returns the protection to the rolling pool. Default: 25.",
                     "Range: 0 to 100.")
            .defineInRange("phoenixNextChance", 25.0, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue SWIFT_RUNNING_PEAK_MULTIPLIER = BUILDER
            .comment("Top speed a Swift Running holder reaches at full sprint momentum, as a multiplier of their",
                     "normal speed. Momentum builds while sprinting and bleeds off when they stop, so they only",
                     "hit this after running for a while. Default: 2. Range: 1 to 10.")
            .defineInRange("swiftRunningPeakMultiplier", 2.0, 1.0, 10.0);

    public static final ModConfigSpec.IntValue SWIFT_RUNNING_RAMP_UP_TICKS = BUILDER
            .comment("How many ticks of continuous sprinting it takes to reach swiftRunningPeakMultiplier.",
                     "Default: 60, i.e. three seconds. Range: 1 to 6000.")
            .defineInRange("swiftRunningRampUpTicks", 60, 1, 6000);

    public static final ModConfigSpec.IntValue SWIFT_RUNNING_RAMP_DOWN_TICKS = BUILDER
            .comment("How many ticks it takes to lose all built-up momentum after they stop sprinting. Should",
                     "be well below swiftRunningRampUpTicks so speed is slow to earn and quick to lose.",
                     "Default: 15, i.e. three quarters of a second. Range: 1 to 6000.")
            .defineInRange("swiftRunningRampDownTicks", 15, 1, 6000);

    public static final ModConfigSpec.DoubleValue SWIFT_RUNNING_PEAK_STEP_HEIGHT = BUILDER
            .comment("Step height a Swift Running holder reaches at full sprint momentum, in blocks. It ramps up",
                     "with the same momentum as their speed, so they step over a block only once fully wound up",
                     "and drop back to the vanilla 0.6 as soon as they stop sprinting. Wall climbing likewise",
                     "only works at full momentum. Default: 2. Range: 0.6 to 10.")
            .defineInRange("swiftRunningPeakStepHeight", 2.0, 0.6, 10.0);

    public static final ModConfigSpec.DoubleValue SWIFT_RUNNING_CLIMB_RATIO = BUILDER
            .comment("How fast a Swift Running holder climbs a wall, as a multiple of the speed they are",
                     "currently running at. At the default 1 they go up a wall exactly as fast as they run",
                     "along the ground, so the climb keeps whatever swiftRunningPeakMultiplier and any speed",
                     "effects give them instead of being a fixed crawl. 2 would climb twice as fast as they",
                     "run. Climbing needs FULL sprint momentum, so this is always measured at their top speed.",
                     "Default: 1. Range: 0.1 to 5.")
            .defineInRange("swiftRunningClimbSpeedRatio", 1.0, 0.1, 5.0);

    public static final ModConfigSpec.DoubleValue SWIFT_RUNNING_TILT_DEGREES = BUILDER
            .comment("How far a Swift Running holder's body tilts while running up a wall, in degrees. 90 would",
                     "lay them fully horizontal with their feet on the wall and their face pointing up the way",
                     "they are travelling; the default 25 is a lean into the wall rather than a full right",
                     "angle. Negative values tilt the other way, 0 disables the visual entirely and leaves them",
                     "upright. Default: 25. Range: -180 to 180.")
            .defineInRange("swiftRunningClimbTiltDegrees", 25.0, -180.0, 180.0);

    public static final ModConfigSpec.IntValue SWIFT_RUNNING_TILT_TICKS = BUILDER
            .comment("How many ticks the wall-running tilt takes to swing fully in or out. The angle is",
                     "interpolated between frames, so low values snap and high values ease over. Default: 5,",
                     "a quarter of a second. Range: 1 to 100.")
            .defineInRange("swiftRunningClimbTiltTicks", 5, 1, 100);

    public static final ModConfigSpec.BooleanValue MOB_PROTECTIONS_ENABLED = BUILDER
            .comment("If true, mobs on mobDivineProtectionEligibleEntities may be born holding Divine",
                     "Protections of their own. Unique protections are NEVER given to a mob, Sword Saint",
                     "included, so none of them can be locked away inside something a player cannot take it",
                     "from. Default: true.")
            .define("mobDivineProtectionsEnabled", true);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> MOB_PROTECTION_ELIGIBLE_ENTITIES = BUILDER
            .comment("Entity types eligible to roll Divine Protections when mobDivineProtectionsEnabled is",
                     "true. Use full entity type ids, e.g. \"minecraft:witch\". This is its own list: it starts",
                     "as a copy of mobMagicEligibleEntities but does not follow that list if you edit it.")
            .defineList("mobDivineProtectionEligibleEntities",
                    List.of("minecraft:villager", "minecraft:zombie_villager", "minecraft:pillager", "minecraft:vindicator",
                            "minecraft:evoker", "minecraft:zombie", "minecraft:husk", "minecraft:drowned",
                            "minecraft:skeleton", "minecraft:stray", "minecraft:creeper", "minecraft:enderman",
                            "minecraft:piglin", "minecraft:zombified_piglin", "minecraft:piglin_brute"),
                    () -> "minecraft:villager",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.DoubleValue MOB_PROTECTION_CHANCE = BUILDER
            .comment("Percent chance an eligible mob is born with at least one Divine Protection, rolled once",
                     "the first time it is considered. Extra protections then follow the same decay chain as",
                     "players (extraRollDecay), so at the defaults a mob that gets one has a smaller chance at",
                     "a second. Players roll 25 for their first; mobs are deliberately rarer.",
                     "Default: 10. Range: 0 to 100.")
            .defineInRange("mobDivineProtectionChance", 10.0, 0.0, 100.0);

    public static final ModConfigSpec.IntValue SHEDDING_BLOOD_MAX_BONUS = BUILDER
            .comment("Temporary Strength, Fortitude and Combat a Shedding Blood holder gains at 1 health. The",
                     "bonus ramps linearly from nothing at full health up to this at a single heart, so it",
                     "tracks the fraction of health they are missing rather than a flat number of hearts. It",
                     "stacks on top of Fireplay's bonus if they hold both, and like every temporary stat it",
                     "does not touch their real stats, caps or experience. Default: 30. Range: 0 to 1000.")
            .defineInRange("sheddingBloodMaxBonus", 30, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ANTI_MALIGNANCE_EFFECTS = BUILDER
            .comment("Status effects Divine Protection of Anti-Malignance is immune to. These are the buffs and",
                     "debuffs magic applies — Shamak's blindness of the senses, Murak and Vita's weight, Minya's",
                     "crystal — and none of them can be placed on a holder, cast by friend or foe alike. The",
                     "protection also makes miasma inert for them: drawing magic in a fouled chunk and eating",
                     "contaminated food both do nothing, exactly as for a Witch Factor holder. That part is not",
                     "governed by this list. Insanity is deliberately absent — it is a state of mind rather than",
                     "a spell laid on someone, and no protection wards it off. Add or remove effect ids freely,",
                     "including modded ones.")
            .defineList("antiMalignanceEffects", List.of("hahueuh:sensory_deprivation",
                            "hahueuh:bodily_disconnect", "hahueuh:crystallized", "hahueuh:reduced_gravity",
                            "hahueuh:increased_gravity", "hahueuh:leashed", "hahueuh:witch_scent"),
                    () -> "minecraft:example_effect",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> DETOXIFICATION_EFFECTS = BUILDER
            .comment("Status effects a Detoxification holder is immune to, by id. Any listed effect can never",
                     "be applied to them, and gaining the protection purges the listed effects they already",
                     "have. Add or remove ids freely, including modded ones. An empty list disables the",
                     "protection's only skill.")
            .defineList("detoxificationEffects", List.of("minecraft:poison", "minecraft:wither",
                            "minecraft:hunger", "minecraft:nausea"),
                    () -> "minecraft:example_effect",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.DoubleValue VEGETATION_GROWTH_MULTIPLIER = BUILDER
            .comment("How much faster plants grow near a Vegetation holder. This multiplies the rate, so 2 means",
                     "a crop reaches maturity in half the usual time. It works by advancing the plant an extra",
                     "stage whenever it grows naturally, so fractional values are honoured by chance: 1.5 gives",
                     "a coin flip on each growth. 1 disables the passive. Default: 2. Range: 1 to 10.")
            .defineInRange("vegetationGrowthMultiplier", 2.0, 1.0, 10.0);

    public static final ModConfigSpec.DoubleValue MOB_REVITALIZE_CHANCE = BUILDER
            .comment("Percent chance per tick that a mob holding Vegetation triggers Revitalize on its own.",
                     "A mob has no way to aim an active skill, so instead it bone-meals whatever is at or",
                     "beside its feet at random as it wanders. The default 0.05 works out to roughly once",
                     "every hundred seconds of being loaded. Default: 0.05. Range: 0 to 100.")
            .defineInRange("mobRevitalizeChancePerTick", 0.05, 0.0, 100.0);

    public static final ModConfigSpec.DoubleValue MOB_TELEPATHY_RANGE = BUILDER
            .comment("How far, in blocks, a mob holding Telepathy reaches when it calls for backup. A mob has",
                     "nobody to send a private message to, so instead the protection makes it summon nearby mobs",
                     "of its own kind onto whatever it just picked a fight with. Default: 24. Range: 0 to 128.")
            .defineInRange("mobTelepathyRange", 24.0, 0.0, 128.0);

    public static final ModConfigSpec.IntValue MOB_TELEPATHY_MAX_ALLIES = BUILDER
            .comment("Most allies a single Telepathy call can pull in. Only mobs of the same entity type answer,",
                     "and only if they are not already fighting something. When the caller is a passive mob the",
                     "answer is narrowed further to allies that hold a Divine Protection, a Witch Factor or",
                     "magic, since an ordinary cow has no way to act on the call. Default: 6. Range: 0 to 64.")
            .defineInRange("mobTelepathyMaxAllies", 6, 0, 64);

    public static final ModConfigSpec.IntValue MOB_TELEPATHY_COOLDOWN_SECONDS = BUILDER
            .comment("Seconds before a mob holding Telepathy may call for backup again. Default: 15.",
                     "Range: 0 to 3600.")
            .defineInRange("mobTelepathyCooldownSeconds", 15, 0, 3600);

    public static final ModConfigSpec.DoubleValue MOB_JOCKEY_RANGE = BUILDER
            .comment("How far, in blocks, a mob holding Riding Animals looks for a spider or chicken to ride.",
                     "This gives the mob the vanilla jockey behaviour: it steers its mount, and it climbs off",
                     "again once it drops below half health. Default: 12. Range: 0 to 64.")
            .defineInRange("mobRidingAnimalsRange", 12.0, 0.0, 64.0);

    public static final ModConfigSpec.IntValue MOB_JOCKEY_COOLDOWN_SECONDS = BUILDER
            .comment("Seconds between attempts by a mob holding Riding Animals to find a mount. This also throttles",
                     "the search itself, so raising it costs less the more of these mobs are loaded. Default: 10.",
                     "Range: 0 to 3600.")
            .defineInRange("mobRidingAnimalsCooldownSeconds", 10, 0, 3600);

    public static final ModConfigSpec.DoubleValue VEGETATION_RADIUS = BUILDER
            .comment("How close, in blocks, a Vegetation holder must be to a plant for the growth bonus to",
                     "apply. Default: 16. Range: 1 to 128.")
            .defineInRange("vegetationRadius", 16.0, 1.0, 128.0);

    public static final ModConfigSpec.DoubleValue REVITALIZE_RANGE = BUILDER
            .comment("How far away, in blocks, Revitalize can reach to bone-meal what the holder is looking at.",
                     "Default: 6. Range: 1 to 64.")
            .defineInRange("revitalizeRange", 6.0, 1.0, 64.0);

    public static final ModConfigSpec.IntValue REVITALIZE_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, on Revitalize. It only starts once the bone meal actually takes,",
                     "so aiming at bare stone does not burn the cooldown. Default: 10. Range: 0 to 3600.")
            .defineInRange("revitalizeCooldownSeconds", 10, 0, 3600);

    public static final ModConfigSpec.DoubleValue ARROW_STRIKING_RANGE = BUILDER
            .comment("Arrow Striking: how far, in blocks, a holder's projectile scans for something to home",
                     "toward. It only locks onto a new target while nothing valid is already locked, and drops",
                     "a lock once the target leaves this range. Default: 24. Range: 1 to 128.")
            .defineInRange("arrowStrikingRange", 24.0, 1.0, 128.0);

    public static final ModConfigSpec.DoubleValue ARROW_STRIKING_TURN_RATE = BUILDER
            .comment("Arrow Striking: how sharply a projectile curves toward its target each tick, as the",
                     "fraction of the way it closes from its current heading to the ideal one. 1 snaps the",
                     "projectile dead at the target every tick, low values arc lazily and can be outrun.",
                     "Minya crystal shards use 0.3. Default: 0.2. Range: 0.01 to 1.")
            .defineInRange("arrowStrikingTurnRate", 0.2, 0.01, 1.0);

    public static final ModConfigSpec.DoubleValue ARROW_STRIKING_FORWARD_DOT = BUILDER
            .comment("Arrow Striking: how far off its heading a target may sit before a projectile ignores it,",
                     "given as the cosine of the angle. 1 homes only at what is dead ahead, 0 allows a full 90",
                     "degrees to either side, and -1 lets projectiles turn around and chase things behind them.",
                     "Default: 0.3, roughly 72 degrees off centre. Range: -1 to 1.")
            .defineInRange("arrowStrikingForwardDot", 0.3, -1.0, 1.0);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ARROW_STRIKING_EXCLUDED = BUILDER
            .comment("Arrow Striking: projectile entity ids that never home, by id. Fishing bobbers are listed",
                     "by default because a bobber that chases fish and squid cannot be cast into open water.")
            .defineList("arrowStrikingExcludedProjectiles", List.of("minecraft:fishing_bobber"),
                    () -> "minecraft:example_projectile",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.DoubleValue ARROW_EVASION_POINT_BLANK = BUILDER
            .comment("Arrow Evasion: how close, in blocks, a projectile must have been fired from for an Arrow",
                     "Evasion holder to be unable to dodge it. Measured from where the projectile was spawned",
                     "to where the holder stands when it lands, so backing away from an archer counts as",
                     "opening the distance. Anything shot from farther than this passes straight through them.",
                     "Default: 3. Range: 0 to 64.")
            .defineInRange("arrowEvasionPointBlankDistance", 3.0, 0.0, 64.0);

    public static final ModConfigSpec.DoubleValue ARROW_EVASION_DASH_STRENGTH = BUILDER
            .comment("Arrow Evasion: how hard the holder is flung sideways when they dodge, in blocks per tick",
                     "of added horizontal velocity. The dash runs perpendicular to the projectile's flight so",
                     "they visibly step out of the line of fire rather than being knocked backwards, and their",
                     "vertical motion is left alone so it never launches them. Set to 0 to dodge on the spot.",
                     "Default: 0.6. Range: 0 to 3.")
            .defineInRange("arrowEvasionDashStrength", 0.6, 0.0, 3.0);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ARROW_EVASION_EXCLUDED = BUILDER
            .comment("Arrow Evasion: projectile entity ids the holder can never dodge, by id. A holder always",
                     "gets hit by their own projectiles regardless of this list. Empty by default, so they",
                     "evade everything: add minecraft:potion here if you would rather splash potions thrown by",
                     "teammates still land on them.")
            .defineList("arrowEvasionExcludedProjectiles", List.of(),
                    () -> "minecraft:example_projectile",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.DoubleValue TRAINING_MULTIPLIER = BUILDER
            .comment("Multiplier applied to all stat training experience a Divine Protection of Training holder",
                     "earns. Default: 2. Range: 1 to 100.")
            .defineInRange("trainingExpMultiplier", 2.0, 1.0, 100.0);

    public static final ModConfigSpec.DoubleValue IMPART_MULTIPLIER = BUILDER
            .comment("Training multiplier for a player who has been taught by Impart Knowledge. This does NOT",
                     "stack with trainingExpMultiplier: a holder of the protection is always exactly",
                     "trainingExpMultiplier and can never be taught, so nobody exceeds the 2x cap.",
                     "Default: 1.5. Range: 1 to 100.")
            .defineInRange("impartKnowledgeMultiplier", 1.5, 1.0, 100.0);

    public static final ModConfigSpec.IntValue IMPART_DURATION_SECONDS = BUILDER
            .comment("How long Impart Knowledge lasts, in seconds. Default: 600, i.e. ten minutes.",
                     "Range: 1 to 86400.")
            .defineInRange("impartKnowledgeDurationSeconds", 600, 1, 86400);

    public static final ModConfigSpec.IntValue IMPART_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of Impart Knowledge. Default: 1200, i.e. twenty",
                     "minutes. Range: 0 to 86400.")
            .defineInRange("impartKnowledgeCooldownSeconds", 1200, 0, 86400);

    public static final ModConfigSpec.DoubleValue IMPART_RANGE = BUILDER
            .comment("How far away, in blocks, the student of Impart Knowledge may stand. The skill is taught to",
                     "the player being looked at, never to the user; a student who already holds Divine",
                     "Protection of Training is refused, since they are permanently at trainingExpMultiplier.",
                     "Default: 16. Range: 1 to 128.")
            .defineInRange("impartKnowledgeRange", 16.0, 1.0, 128.0);

    public static final ModConfigSpec.DoubleValue TUTORING_MAX_MULTIPLIER = BUILDER
            .comment("Highest training multiplier Tutoring can grant. Unlike Impart Knowledge this is decided per",
                     "stat: the bonus scales linearly from 1 up to this value with the tutor's Proficiency in that",
                     "stat, so a tutor at maximum Proficiency in Combat hands out the full multiplier for Combat",
                     "while their untrained stats hand out almost nothing. Whichever of Training, Impart Knowledge",
                     "and Tutoring is largest is the one that applies; they never stack.",
                     "Default: 2. Range: 1 to 100.")
            .defineInRange("tutoringMaxMultiplier", 2.0, 1.0, 100.0);

    public static final ModConfigSpec.IntValue TUTORING_DURATION_SECONDS = BUILDER
            .comment("How long Tutoring lasts, in seconds. The multipliers are locked in when the skill is used, so",
                     "a lesson keeps working even if the tutor logs out, and a tutor whose Proficiency later changes",
                     "does not alter a lesson already given.",
                     "Default: 600, i.e. ten minutes. Range: 1 to 86400.")
            .defineInRange("tutoringDurationSeconds", 600, 1, 86400);

    public static final ModConfigSpec.IntValue TUTORING_COOLDOWN_SECONDS = BUILDER
            .comment("Cooldown, in seconds, between uses of Tutoring. Default: 1200, i.e. twenty minutes.",
                     "Range: 0 to 86400.")
            .defineInRange("tutoringCooldownSeconds", 1200, 0, 86400);

    public static final ModConfigSpec.DoubleValue TUTORING_RANGE = BUILDER
            .comment("How far away, in blocks, the student of Tutoring may stand. The lesson is given to the",
                     "player being looked at and never to the user. Default: 16. Range: 1 to 128.")
            .defineInRange("tutoringRange", 16.0, 1.0, 128.0);

    public static final ModConfigSpec.IntValue INITIATIVE_MEMORY_SECONDS = BUILDER
            .comment("How long, in seconds, Divine Protection of Initiative remembers a fight. The holder negates",
                     "the very first hit taken and their own first strike back cannot be dodged by anything. Both",
                     "guarantees are single use and only come back once the holder has neither attacked nor been",
                     "attacked for this long. Default: 300, i.e. five minutes. Range: 1 to 86400.")
            .defineInRange("initiativeMemorySeconds", 300, 1, 86400);

    public static final ModConfigSpec.IntValue CELESTIAL_STAT_BONUS = BUILDER
            .comment("Stat levels Divine Protection of the Sun adds to every stat during the day, and Divine",
                     "Protection of the Moon adds to every stat during the night. Only one of the two is ever",
                     "active at a time, so holding both is a permanent bonus of this size rather than double it.",
                     "This bonus needs a day cycle, so it never applies in the Nether or the End. The effect",
                     "amplifier passives are unaffected by time or dimension and are always on.",
                     "Like every temporary stat it sits on top of the trained level and never touches the stored",
                     "stat, the level cap or training experience. Default: 25. Range: 0 to 1000.")
            .defineInRange("celestialStatBonus", 25, 0, 1000);

    public static final ModConfigSpec.IntValue STAT_MASTERY_BONUS = BUILDER
            .comment("Stat levels Divine Protection of Unarmed Combat adds to Strength, and Divine Protection of",
                     "the Weapon God adds to Combat. Both also force that stat to maximum Capacity and Proficiency",
                     "while held. The bonus sits on top of the trained level and never touches the stored stat, the",
                     "level cap or training experience, so a holder can still train the stat to its cap and carry",
                     "this on top of it. Losing either protection rerolls the Capacity and Proficiency it was",
                     "holding at maximum. Default: 25. Range: 0 to 1000.")
            .defineInRange("statMasteryBonus", 25, 0, 1000);

    public static final ModConfigSpec.IntValue FIREPLAY_STAT_BONUS = BUILDER
            .comment("Temporary stat levels Divine Protection of Fireplay adds to Strength, Fortitude and Combat",
                     "while its holder is on fire. These are added on top of the trained level when the game",
                     "works out how strong a stat's effects are; they never touch the stored stat, the level",
                     "cap, or training experience, and they vanish the moment the fire goes out.",
                     "Default: 10. Range: 0 to 1000.")
            .defineInRange("fireplayStatBonus", 10, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> UNIQUE_PROTECTIONS = BUILDER
            .comment("Which protections only one player in the world may hold at a time, by id. A protection",
                     "listed here is removed from the rolling pool once somebody owns it, is taken from the",
                     "previous holder when granted to someone new, and is released back to the pool when its",
                     "holder dies in hardcore. Any protection may be listed; leave the list empty to let every",
                     "protection be held by any number of players. Divine Protection of the Sword Saint is the",
                     "one exception and is ALWAYS single-holder whether or not it appears here, because it",
                     "passes itself to another living player rather than returning to the pool.")
            .defineList("uniqueProtections",
                    List.of("hahueuh:death_god", "hahueuh:sorcery", "hahueuh:usurpation","hahueuh:od_lagna"),
                    () -> "hahueuh:death_god",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> POOL_COMMON = BUILDER
            .comment("Which protections sit in the Common tier, by id (e.g. \"hahueuh:example_protection\").",
                     "These four lists ARE the rolling pool: a protection only rolls if it is listed here or",
                     "in another tier's list. Delete an id from every list to remove it from the game's rolls",
                     "entirely, or move it between lists to change how rare it is. An id that is listed but",
                     "not registered by the mod is ignored.")
            .defineList("commonProtections", List.of("hahueuh:riding_animals", "hahueuh:lightning_cloud", "hahueuh:roasted_food", "hahueuh:telepathy"),
                    () -> "hahueuh:example_protection",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> POOL_RARE = BUILDER
            .comment("Which protections sit in the Rare tier, by id. See commonProtections.")
            .defineList("rareProtections", List.of("hahueuh:judgement", "hahueuh:flavor_king", "hahueuh:lakes", "hahueuh:swift_running", "hahueuh:training", "hahueuh:arrow_striking", "hahueuh:arrow_evasion", "hahueuh:vegetation", "hahueuh:detoxification", "hahueuh:instruction",
                            "hahueuh:affinity_fire", "hahueuh:affinity_water", "hahueuh:affinity_earth",
                            "hahueuh:affinity_wind", "hahueuh:affinity_yin", "hahueuh:affinity_yang"),
                    () -> "hahueuh:example_protection",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> POOL_LEGENDARY = BUILDER
            .comment("Which protections sit in the Legendary tier, by id. See commonProtections.")
            .defineList("legendaryProtections", List.of("hahueuh:clouds", "hahueuh:fireplay", "hahueuh:air_dashing", "hahueuh:gathering_spirits", "hahueuh:shedding_blood",
                            "hahueuh:unarmed_combat", "hahueuh:weapon_god", "hahueuh:sun", "hahueuh:moon", "hahueuh:initiative", "hahueuh:second_coming", "hahueuh:first_sight", "hahueuh:anti_malignance"),
                    () -> "hahueuh:example_protection",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> POOL_DIVINE = BUILDER
            .comment("Which protections sit in the Divine tier, by id. See commonProtections.")
            .defineList("divineProtections", List.of("hahueuh:sword_saint", "hahueuh:sorcery", "hahueuh:usurpation", "hahueuh:death_god", "hahueuh:phoenix", "hahueuh:od_lagna"),
                    () -> "hahueuh:example_protection",
                    obj -> obj instanceof String s && ResourceLocation.tryParse(s) != null);

    static final ModConfigSpec SPEC = BUILDER.build();

    private ConfigDivineProtection() {}
}
