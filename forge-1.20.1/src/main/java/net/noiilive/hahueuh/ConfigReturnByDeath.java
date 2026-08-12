package net.noiilive.hahueuh;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ConfigReturnByDeath {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue CHECKPOINT_REQUIRES_ONLINE_PLAYERS = BUILDER
            .comment("If true, no checkpoint is taken while the server has nobody online. An empty server has",
                     "nothing to roll back and no loaded chunks worth capturing, so the work is wasted. Turn this",
                     "off only if something else on your server changes the world while it is empty and you want",
                     "those changes captured. Default: true.")
            .define("checkpointRequiresOnlinePlayers", true);

    public static final ForgeConfigSpec.BooleanValue CHECKPOINT_TIMER_ENABLED = BUILDER
            .comment("If true, checkpoints are periodically created on a timer.",
                     "Default: true.")
            .define("checkpointTimerEnabled", true);

    public static final ForgeConfigSpec.IntValue CHECKPOINT_INTERVAL_SECONDS = BUILDER
            .comment("How often (in seconds) the world creates a checkpoint.",
                     "On death, the entire world reverts to the last checkpoint.",
                     "Lower values = more frequent saves, higher safety, but more disk I/O.",
                     "Default: 30 seconds. Range: 5 seconds to 24 hours.")
            .defineInRange("checkpointIntervalSeconds", 60, 5, 86400);

    public static final ForgeConfigSpec.IntValue CHECKPOINT_INTERVAL_RANDOMNESS_SECONDS = BUILDER
            .comment("Adds random jitter to the timer-based checkpoint interval, so saves don't",
                     "happen at a perfectly predictable cadence.",
                     "Each checkpoint's actual interval is checkpointIntervalSeconds +/- a random",
                     "amount up to this value. E.g. with an interval of 30 and randomness of 5,",
                     "checkpoints happen every 25-35 seconds.",
                     "Set to 0 to disable and use a fixed interval. Default: 5 seconds.")
            .defineInRange("checkpointIntervalRandomnessSeconds", 15, 0, 86400);

    public static final ForgeConfigSpec.IntValue CHECKPOINT_TIMER_CHANCE = BUILDER
            .comment("Percent chance (0-100) that a checkpoint actually gets created each time the",
                     "timer interval elapses. E.g. 50 means only half of timer-triggered checkpoints",
                     "actually happen. Default: 100 (always).")
            .defineInRange("checkpointTimerChance", 80, 0, 100);

    public static final ForgeConfigSpec.IntValue CHECKPOINT_MENU_DEFER_MAX_SECONDS = BUILDER
            .comment("How long a due checkpoint will wait for players to close their inventories before",
                     "it goes ahead anyway. While a checkpoint is queued no further ones are triggered, and",
                     "it fires the moment the last menu closes -- so nobody gets a screen yanked shut mid-use.",
                     "Set to 0 to disable queuing entirely and restore the old behaviour of force-closing any",
                     "open menu immediately. Domain checkpoints ignore this: they must capture on demand.",
                     "Default: 60. Range: 0 to 3600.")
            .defineInRange("checkpointMenuDeferMaxSeconds", 60, 0, 3600);


    public static final ForgeConfigSpec.BooleanValue CHECKPOINT_ON_ADVANCEMENT_ENABLED = BUILDER
            .comment("If true, earning an advancement (achievement) has a chance to create a checkpoint.",
                     "Default: true.")
            .define("checkpointOnAdvancementEnabled", true);

    public static final ForgeConfigSpec.IntValue CHECKPOINT_ON_ADVANCEMENT_CHANCE = BUILDER
            .comment("Percent chance (0-100) that earning an advancement creates a checkpoint.",
                     "Default: 100 (always).")
            .defineInRange("checkpointOnAdvancementChance", 80, 0, 100);


    public static final ForgeConfigSpec.BooleanValue CHECKPOINT_ON_SLEEP_ENABLED = BUILDER
            .comment("If true, waking up from sleeping in a bed has a chance to create a checkpoint.",
                     "Default: true.")
            .define("checkpointOnSleepEnabled", true);

    public static final ForgeConfigSpec.IntValue CHECKPOINT_ON_SLEEP_CHANCE = BUILDER
            .comment("Percent chance (0-100) that waking up from sleep creates a checkpoint.",
                     "Default: 100 (always).")
            .defineInRange("checkpointOnSleepChance", 80, 0, 100);


    public static final ForgeConfigSpec.BooleanValue WITCH_SCENT_ENABLED = BUILDER
            .comment("If true, using Return by Death inflicts a stacking \"Witch's Scent\" effect that",
                     "draws nearby hostile mobs toward the player. Creative/spectator players are always",
                     "excluded. Exclusive to Return by Death — unrelated to the chunk miasma system (see",
                     "the magic config). Default: true.")
            .define("witchScentEnabled", true);

    public static final ForgeConfigSpec.IntValue WITCH_SCENT_MAX_LEVEL = BUILDER
            .comment("Highest level Witch's Scent can stack to (level I = 1). Default: 5. Range: 1 to 20.")
            .defineInRange("witchScentMaxLevel", 5, 1, 20);


    public static final ForgeConfigSpec.BooleanValue SHOW_CHECKPOINT_NOTIFICATION = BUILDER
            .comment("If true, a chat message will be sent to all players when a checkpoint is saved.",
                     "If false, checkpoints are silent — no messages or sounds.",
                     "Default: false.")
            .define("showCheckpointNotification", false);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ConfigReturnByDeath() {}
}
