package net.noiilive.hahueuh.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.noiilive.hahueuh.SpiritData;
import net.noiilive.hahueuh.SpiritRoster;
import net.noiilive.hahueuh.SpiritRecord;
import net.noiilive.hahueuh.ChunkManaData;
import net.noiilive.hahueuh.ChunkMiasmaData;
import net.noiilive.hahueuh.MagicSchool;
import net.noiilive.hahueuh.NamedSpirit;
import net.noiilive.hahueuh.SpiritArts;
import net.noiilive.hahueuh.SpiritContracts;
import net.noiilive.hahueuh.SpiritSummons;
import net.noiilive.hahueuh.SpiritRank;
import net.noiilive.hahueuh.ConfigMagic;
import net.noiilive.hahueuh.ConfigMain;
import net.noiilive.hahueuh.HahUeuh;
import net.noiilive.hahueuh.BookOfLifeAging;
import net.noiilive.hahueuh.BookOfLifeStats;
import net.noiilive.hahueuh.GateDefectiveState;
import net.noiilive.hahueuh.GateStrain;
import net.noiilive.hahueuh.ConfigPlayer;
import net.noiilive.hahueuh.PlayerLifespan;
import net.noiilive.hahueuh.PlayerStats;
import net.noiilive.hahueuh.StatBonuses;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.StatEntry;
import net.noiilive.hahueuh.capability.PlayerData;
import net.noiilive.hahueuh.capability.PlayerDataEvents;
import net.noiilive.hahueuh.network.GateDefectiveVariant;
import net.noiilive.hahueuh.network.GateStatus;
import net.noiilive.hahueuh.network.PlayerRace;
import net.noiilive.hahueuh.network.GreedVariant;
import net.noiilive.hahueuh.network.WitchFactorAuthority;
import net.noiilive.hahueuh.ConfigSloth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.GameType;
import net.noiilive.hahueuh.network.SlothVariant;
import net.noiilive.hahueuh.snapshot.PlayerAuthorityManager;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

public class RezeroCommand {
    private static final float HALF_HEART = 1.0f;

    public static void register(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rezero")
                .then(Commands.literal("checkpoint")
                        .requires(source -> source.hasPermission(2))
                        .executes(RezeroCommand::runCheckpoint))
                .then(Commands.literal("halfheart")
                        .executes(RezeroCommand::runHalfHeart))
                .then(Commands.literal("authority")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("returnbydeath")
                                        .then(Commands.literal("acquired")
                                                .then(Commands.argument("value", BoolArgumentType.bool())
                                                        .executes(RezeroCommand::runAuthority))))
                                .then(Commands.literal("domain")
                                        .then(Commands.literal("acquired")
                                                .then(Commands.argument("value", BoolArgumentType.bool())
                                                        .executes(RezeroCommand::runDomainAuthority))))
                                .then(Commands.literal("sloth")
                                        .then(Commands.literal("acquired")
                                                .then(Commands.argument("value", BoolArgumentType.bool())
                                                        .executes(RezeroCommand::runSlothAuthority)))
                                        .then(Commands.literal("witchfactor")
                                                .then(Commands.argument("value", BoolArgumentType.bool())
                                                        .executes(RezeroCommand::runSlothWitchFactor)))
                                        .then(Commands.literal("variant")
                                                .then(Commands.literal("invisibleprovidence")
                                                        .executes(ctx -> runSlothVariant(ctx, SlothVariant.INVISIBLE_PROVIDENCE)))
                                                .then(Commands.literal("unseenhands")
                                                        .executes(ctx -> runSlothVariant(ctx, SlothVariant.UNSEEN_HANDS)))
                                                .then(Commands.literal("sekhmet")
                                                        .executes(ctx -> runSlothVariant(ctx, SlothVariant.SEKHMET))))
                                        .then(Commands.literal("compatibility")
                                                .then(Commands.literal("get")
                                                        .executes(RezeroCommand::runGetSlothCompat))
                                                .then(Commands.literal("set")
                                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                                .executes(RezeroCommand::runSetSlothCompat)))))
                                .then(Commands.literal("greed")
                                        .then(Commands.literal("acquired")
                                                .then(Commands.argument("value", BoolArgumentType.bool())
                                                        .executes(RezeroCommand::runGreedAuthority)))
                                        .then(Commands.literal("witchfactor")
                                                .then(Commands.argument("value", BoolArgumentType.bool())
                                                        .executes(RezeroCommand::runGreedWitchFactor)))
                                        .then(Commands.literal("variant")
                                                .then(Commands.literal("lionsheart")
                                                        .executes(ctx -> runGreedVariant(ctx, GreedVariant.LIONSHEART)))
                                                .then(Commands.literal("corleonis")
                                                        .executes(ctx -> runGreedVariant(ctx, GreedVariant.CORLEONIS)))
                                                .then(Commands.literal("echidna")
                                                        .executes(ctx -> runGreedVariant(ctx, GreedVariant.ECHIDNA))))
                                        .then(Commands.literal("compatibility")
                                                .then(Commands.literal("get")
                                                        .executes(RezeroCommand::runGetGreedCompat))
                                                .then(Commands.literal("set")
                                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                                .executes(RezeroCommand::runSetGreedCompat)))))))
                .then(buildSpiritCommand())
                .then(Commands.literal("cooldown")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(RezeroCommand::runSetCooldownsEnabled))))
                .then(Commands.literal("manacost")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(RezeroCommand::runSetManaCostEnabled))))
                .then(Commands.literal("race")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("get")
                                        .executes(RezeroCommand::runGetRace))
                                .then(Commands.literal("set")
                                        .then(Commands.literal("human")
                                                .executes(ctx -> runSetRace(ctx, PlayerRace.HUMAN)))
                                        .then(Commands.literal("elf")
                                                .executes(ctx -> runSetRace(ctx, PlayerRace.ELF)))
                                        .then(Commands.literal("half_elf")
                                                .executes(ctx -> runSetRace(ctx, PlayerRace.HALF_ELF))))))
                .then(Commands.literal("gate")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("get")
                                        .executes(RezeroCommand::runGetGate))
                                .then(Commands.literal("set")
                                        .then(Commands.literal("open")
                                                .executes(ctx -> runSetGate(ctx, GateStatus.OPEN)))
                                        .then(Commands.literal("partly_open")
                                                .executes(ctx -> runSetGate(ctx, GateStatus.PARTLY_OPEN)))
                                        .then(Commands.literal("damaged")
                                                .executes(ctx -> runSetGate(ctx, GateStatus.DAMAGED)))
                                        .then(Commands.literal("destroyed")
                                                .executes(ctx -> runSetGate(ctx, GateStatus.DESTROYED)))
                                        .then(Commands.literal("defective")
                                                .executes(ctx -> runSetGate(ctx, GateStatus.DEFECTIVE))))
                                .then(Commands.literal("defective")
                                        .then(Commands.literal("get")
                                                .executes(RezeroCommand::runGetGateDefective))
                                        .then(Commands.literal("set")
                                                .then(Commands.literal("no_absorption")
                                                        .executes(ctx -> runSetGateDefective(ctx, GateDefectiveVariant.NO_ABSORPTION)))
                                                .then(Commands.literal("no_release")
                                                        .executes(ctx -> runSetGateDefective(ctx, GateDefectiveVariant.NO_RELEASE)))))
                                .then(Commands.literal("output")
                                        .then(Commands.literal("get")
                                                .executes(RezeroCommand::runGetGateOutput))
                                        .then(Commands.literal("set")
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(RezeroCommand::runSetGateOutput))))
                                .then(Commands.literal("efficiency")
                                        .then(Commands.literal("get")
                                                .executes(RezeroCommand::runGetGateEfficiency))
                                        .then(Commands.literal("set")
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(RezeroCommand::runSetGateEfficiency))))
                                .then(Commands.literal("strain")
                                        .then(Commands.literal("get")
                                                .executes(RezeroCommand::runGetGateStrain))
                                        .then(Commands.literal("set")
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 100))
                                                        .executes(RezeroCommand::runSetGateStrain))))))
                .then(Commands.literal("age")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("get")
                                        .executes(RezeroCommand::runGetAge))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(RezeroCommand::runSetAge)))))
                .then(Commands.literal("lifespan")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("get")
                                        .executes(RezeroCommand::runGetLifespan))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(RezeroCommand::runSetLifespan)))))
                .then(buildStatsNode())
                .then(Commands.literal("od")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("get")
                                        .executes(RezeroCommand::runGetOd))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(RezeroCommand::runSetOd)))
                                .then(Commands.literal("max")
                                        .executes(RezeroCommand::runMaxOd))))
                .then(Commands.literal("mana")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(RezeroCommand::runSetMana)))))
                .then(Commands.literal("ally")
                        .then(Commands.literal("request")
                                .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                        .executes(RezeroCommand::runAllyRequest)))
                        .then(Commands.literal("accept")
                                .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                        .executes(ctx -> runAllyResponse(ctx, true))))
                        .then(Commands.literal("decline")
                                .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                        .executes(ctx -> runAllyResponse(ctx, false))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                        .executes(RezeroCommand::runAllyRemove)))
                        .then(Commands.literal("attacks")
                                .executes(RezeroCommand::runAllyAttacksGet)
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(RezeroCommand::runAllyAttacksSet))))
                .then(Commands.literal("sagecandidate")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(RezeroCommand::runSetSageCandidate))))
                .then(Commands.literal("revive")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(RezeroCommand::runRevive)))
                .then(Commands.literal("witchfactor")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("sloth")
                                        .then(Commands.argument("value", BoolArgumentType.bool())
                                                .executes(ctx -> runSetWitchFactor(ctx, WitchFactorAuthority.SLOTH))))
                                .then(Commands.literal("greed")
                                        .then(Commands.argument("value", BoolArgumentType.bool())
                                                .executes(ctx -> runSetWitchFactor(ctx, WitchFactorAuthority.GREED))))))
                .then(magicCommand())
                .then(Commands.literal("chunkmana")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("get")
                                .executes(RezeroCommand::runGetChunkMana))
                        .then(Commands.literal("set")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(RezeroCommand::runSetChunkMana))))
                .then(Commands.literal("chunkmiasma")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("get")
                                .executes(RezeroCommand::runGetChunkMiasma))
                        .then(Commands.literal("set")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(RezeroCommand::runSetChunkMiasma)))));
    }

    private static int runCheckpoint(CommandContext<CommandSourceStack> ctx) {
        HahUeuh.SNAPSHOT_MANAGER.createSnapshot("command");
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.checkpoint_created")
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runHalfHeart(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.setHealth(HALF_HEART);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.half_heart")
                .withStyle(ChatFormatting.RED), false);
        return 1;
    }

    private static void enforceSingleHolder(CommandContext<CommandSourceStack> ctx, ServerPlayer target,
            List<UUID> currentHolders, BiConsumer<UUID, Boolean> revoke, String messageKey, String authorityNameKey) {
        if (!ConfigMain.SINGLE_AUTHORITY_HOLDER.get()) return;
        MinecraftServer server = ctx.getSource().getServer();
        for (UUID holder : currentHolders) {
            if (holder.equals(target.getUUID())) continue;
            revoke.accept(holder, false);
            ServerPlayer previous = server.getPlayerList().getPlayer(holder);
            if (previous == null) continue;
            previous.displayClientMessage(Component.translatable(messageKey,
                    Component.translatable(authorityNameKey), target.getName()).withStyle(ChatFormatting.RED), true);
        }
    }

    private static void defaultGrantWitchFactor(ServerPlayer target, List<UUID> currentWitchFactorHolders,
            BiConsumer<UUID, Boolean> setWitchFactor, WitchFactorAuthority sin) {
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        UUID uuid = target.getUUID();
        if (!am.isSageCandidate(uuid) && am.hasOtherWitchFactor(uuid, sin)) return;
        boolean conflict = ConfigMain.SINGLE_AUTHORITY_HOLDER.get()
                && currentWitchFactorHolders.stream().anyMatch(u -> !u.equals(uuid));
        if (!conflict) setWitchFactor.accept(uuid, true);
    }

    private static int runGetSlothCompat(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int score = HahUeuh.SLOTH_COMPAT.getScore(target.getUUID());
        int threshold = ConfigSloth.SLOTH_COMPAT_THRESHOLD.get();
        ctx.getSource().sendSuccess(() -> Component.translatable(
                score >= threshold ? "hahueuh.command.sloth_compat_get_compatible" : "hahueuh.command.sloth_compat_get",
                target.getName(), score, threshold
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return score;
    }

    private static int runSetSlothCompat(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        HahUeuh.SLOTH_COMPAT.setScore(target.getUUID(), amount);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.sloth_compat_set",
                target.getName(), amount
        ).withStyle(ChatFormatting.GREEN), true);
        return amount;
    }

    private static int runGetGreedCompat(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int score = HahUeuh.GREED_COMPAT.getScore(target.getUUID());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.greed_compat_get",
                target.getName(), score
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return score;
    }

    private static int runSetGreedCompat(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        HahUeuh.GREED_COMPAT.setScore(target.getUUID(), amount);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.greed_compat_set",
                target.getName(), amount
        ).withStyle(ChatFormatting.GREEN), true);
        return amount;
    }

    private static int runSlothWitchFactor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value && !am.canUseSloth(target.getUUID())) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_authority",
                    target.getName(), Component.translatable("hahueuh.authority.sloth")));
            return 0;
        }
        if (value && !am.isSageCandidate(target.getUUID())
                && am.hasOtherWitchFactor(target.getUUID(), WitchFactorAuthority.SLOTH)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_sage_candidate",
                    target.getName()));
            return 0;
        }
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfWitchFactorSloth(), am::setWitchFactorSloth,
                    "hahueuh.message.witch_factor_reassigned", "hahueuh.authority.sloth");
        }
        am.setWitchFactorSloth(target.getUUID(), value);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.sloth_witch_factor_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runGreedWitchFactor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value && !am.canUseGreed(target.getUUID())) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_authority",
                    target.getName(), Component.translatable("hahueuh.authority.greed")));
            return 0;
        }
        if (value && !am.isSageCandidate(target.getUUID())
                && am.hasOtherWitchFactor(target.getUUID(), WitchFactorAuthority.GREED)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_sage_candidate",
                    target.getName()));
            return 0;
        }
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfWitchFactorGreed(), am::setWitchFactorGreed,
                    "hahueuh.message.witch_factor_reassigned", "hahueuh.authority.greed");
        }
        am.setWitchFactorGreed(target.getUUID(), value);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.greed_witch_factor_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runGreedVariant(CommandContext<CommandSourceStack> ctx, GreedVariant variant)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        HahUeuh.GREED_COMPAT.ensureStartingScore(target.getUUID());
        defaultGrantWitchFactor(target, am.holdersOfWitchFactorGreed(), am::setWitchFactorGreed,
                WitchFactorAuthority.GREED);
        am.setGreed(target.getUUID(), true);
        am.setGreedVariant(target.getUUID(), variant);
        if (variant != GreedVariant.LIONSHEART) {
            HahUeuh.LITTLE_KING.releaseAllImplants(target.getUUID());
        }
        HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.greed_variant_set",
                target.getName(), Component.translatable(variant.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return 1;
    }

    private static int runMaxOd(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        BookOfLifeStats.setOdToMax(target);
        int max = BookOfLifeStats.maxOd(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.od_max",
                target.getName(), max
        ).withStyle(ChatFormatting.GREEN), true);
        return max;
    }

    private static int runRevive(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        MinecraftServer server = ctx.getSource().getServer();

        ServerLevel respawnLevel = server.getLevel(target.getRespawnDimension());
        if (respawnLevel == null) respawnLevel = server.overworld();
        BlockPos respawnPos = target.getRespawnPosition();
        float respawnAngle = target.getRespawnAngle();

        Vec3 destination = null;
        if (respawnPos != null) {
            destination = net.minecraft.world.entity.player.Player.findRespawnPositionAndUseSpawnBlock(
                    respawnLevel, respawnPos, respawnAngle, target.isRespawnForced(), false).orElse(null);
        }
        if (destination == null) {
            respawnLevel = server.overworld();
            BlockPos shared = respawnLevel.getSharedSpawnPos();
            destination = new Vec3(shared.getX() + 0.5, shared.getY(), shared.getZ() + 0.5);
            respawnAngle = respawnLevel.getSharedSpawnAngle();
        }

        target.setGameMode(GameType.SURVIVAL);
        target.teleportTo(respawnLevel, destination.x, destination.y, destination.z, respawnAngle, 0.0f);
        target.setHealth(target.getMaxHealth());

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.revived", target.getName())
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runAuthority(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfReturnByDeath(), am::setReturnByDeath,
                    "hahueuh.message.authority_reassigned", "hahueuh.authority.return_by_death");
        }
        am.setReturnByDeath(target.getUUID(), value);
        HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.rbd_authority_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int feedback(CommandContext<CommandSourceStack> ctx, String key, Object... args) {
        ctx.getSource().sendSuccess(() -> Component.translatable(key, args)
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runSetRace(CommandContext<CommandSourceStack> ctx, PlayerRace race)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerData.get(target).setRace(race);
        PlayerDataEvents.sync(target);
        PlayerLifespan.reroll(target, race);
        return feedback(ctx, "hahueuh.command.race_set", target.getName(),
                Component.translatable(race.translationKey));
    }

    private static int runSetGate(CommandContext<CommandSourceStack> ctx, GateStatus status)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStatus previousGate = PlayerData.get(target).getGateStatus();
        PlayerData.get(target).setGateStatus(status);
        PlayerDataEvents.sync(target);
        if (status == GateStatus.DEFECTIVE && previousGate != GateStatus.DEFECTIVE) {
            GateDefectiveState.reroll(target);
        }
        return feedback(ctx, "hahueuh.command.gate_set", target.getName(),
                Component.translatable(status.translationKey));
    }

    private static int runSetGateDefective(CommandContext<CommandSourceStack> ctx, GateDefectiveVariant variant)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerData.get(target).setGateDefectiveVariant(variant.ordinal());
        PlayerDataEvents.sync(target);
        return feedback(ctx, "hahueuh.command.gate_defective_set", target.getName(),
                Component.translatable(variant.translationKey));
    }

    private static int runSetGateOutput(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = Math.min(IntegerArgumentType.getInteger(ctx, "amount"),
                ConfigMagic.GATE_OUTPUT_MAX.get());
        PlayerData.get(target).setGateOutput(amount);
        PlayerDataEvents.sync(target);
        return feedback(ctx, "hahueuh.command.gate_output_set", target.getName(), amount);
    }

    private static int runSetGateEfficiency(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = Math.min(IntegerArgumentType.getInteger(ctx, "amount"),
                ConfigMagic.GATE_EFFICIENCY_MAX.get());
        PlayerData.get(target).setGateEfficiency(amount);
        PlayerDataEvents.sync(target);
        return feedback(ctx, "hahueuh.command.gate_efficiency_set", target.getName(), amount);
    }

    private static int runSetGateStrain(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        GateStrain.setStrain(target, amount);
        return feedback(ctx, "hahueuh.command.gate_strain_set", target.getName(), amount);
    }

    private static int runSetAge(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        PlayerData.get(target).setAge(amount);
        PlayerDataEvents.sync(target);
        BookOfLifeAging.checkOldAge(target);
        return feedback(ctx, "hahueuh.command.age_set", target.getName(), amount);
    }

    private static int runSetLifespan(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        PlayerData.get(target).setLifespan(amount);
        PlayerDataEvents.sync(target);
        BookOfLifeStats.clampToMax(target);
        BookOfLifeAging.checkOldAge(target);
        return feedback(ctx, "hahueuh.command.lifespan_set", target.getName(), amount);
    }

    private static int runGetAge(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int age = PlayerData.get(target).getAge();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.age_get",
                target.getName(), age
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return age;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> buildStatsNode() {
        com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, ?> playerNode =
                Commands.argument("player", EntityArgument.player());

        for (PlayerStat stat : PlayerStat.ORDERED) {
            playerNode = playerNode.then(Commands.literal(stat.id)
                    .then(Commands.literal("get")
                            .executes(ctx -> runGetStat(ctx, stat)))
                    .then(Commands.literal("set")
                            .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                    .executes(ctx -> runSetStatLevel(ctx, stat))))
                    .then(Commands.literal("proficiency")
                            .then(Commands.literal("get")
                                    .executes(ctx -> runGetStatRoll(ctx, stat, true)))
                            .then(Commands.literal("set")
                                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                            .executes(ctx -> runSetStatRoll(ctx, stat, true)))))
                    .then(Commands.literal("capacity")
                            .then(Commands.literal("get")
                                    .executes(ctx -> runGetStatRoll(ctx, stat, false)))
                            .then(Commands.literal("set")
                                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                            .executes(ctx -> runSetStatRoll(ctx, stat, false))))));
        }

        return Commands.literal("stats")
                .requires(source -> source.hasPermission(2))
                .then(playerNode);
    }

    private static int runGetStat(CommandContext<CommandSourceStack> ctx, PlayerStat stat)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerStats.ensureRolled(target);
        StatEntry entry = PlayerStats.get(target, stat);
        int perLevel = ConfigPlayer.STAT_PROGRESS_PER_LEVEL.get();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.stat_get",
                target.getName(), Component.translatable(stat.translationKey),
                entry.level(), StatBonuses.levelCap(entry), entry.progress(), perLevel,
                entry.proficiency(), entry.capacity()
        ).withStyle(ChatFormatting.AQUA), false);
        return entry.level();
    }

    private static int runSetStatLevel(CommandContext<CommandSourceStack> ctx, PlayerStat stat)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        PlayerStats.setLevel(target, stat, amount);
        StatEntry entry = PlayerStats.get(target, stat);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.stat_level_set",
                target.getName(), Component.translatable(stat.translationKey),
                entry.level(), StatBonuses.levelCap(entry)
        ).withStyle(ChatFormatting.GREEN), true);
        return entry.level();
    }

    private static int runGetStatRoll(CommandContext<CommandSourceStack> ctx, PlayerStat stat, boolean proficiency)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerStats.ensureRolled(target);
        StatEntry entry = PlayerStats.get(target, stat);
        int value = proficiency ? entry.proficiency() : entry.capacity();
        ctx.getSource().sendSuccess(() -> Component.translatable(
                proficiency ? "hahueuh.command.stat_proficiency_get" : "hahueuh.command.stat_capacity_get",
                target.getName(), Component.translatable(stat.translationKey), value
        ).withStyle(ChatFormatting.AQUA), false);
        return value;
    }

    private static int runSetStatRoll(CommandContext<CommandSourceStack> ctx, PlayerStat stat, boolean proficiency)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        int value = proficiency
                ? PlayerStats.setProficiency(target, stat, amount)
                : PlayerStats.setCapacity(target, stat, amount);
        StatEntry entry = PlayerStats.get(target, stat);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                proficiency ? "hahueuh.command.stat_proficiency_set" : "hahueuh.command.stat_capacity_set",
                target.getName(), Component.translatable(stat.translationKey), value,
                entry.level(), StatBonuses.levelCap(entry)
        ).withStyle(ChatFormatting.GREEN), true);
        return value;
    }

    private static int runGetLifespan(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerLifespan.ensureRolled(target);
        int lifespan = PlayerData.get(target).getLifespan();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.lifespan_get",
                target.getName(), lifespan
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return lifespan;
    }

    private static int runGetRace(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerRace race = PlayerData.get(target).getRace();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.race_get",
                target.getName(), Component.translatable(race.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }

    private static int runGetGate(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStatus gate = PlayerData.get(target).getGateStatus();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_get",
                target.getName(), Component.translatable(gate.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }

    private static int runGetGateDefective(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateDefectiveState.ensureRolled(target);
        GateDefectiveVariant variant = GateDefectiveVariant.byOrdinal(
                PlayerData.get(target).getGateDefectiveVariant());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_defective_get",
                target.getName(), Component.translatable(variant.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }

    private static int runGetGateOutput(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStrain.ensureRolled(target);
        int output = PlayerData.get(target).getGateOutput();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_output_get",
                target.getName(), output
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return output;
    }

    private static int runGetGateEfficiency(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStrain.ensureRolled(target);
        int efficiency = PlayerData.get(target).getGateEfficiency();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_efficiency_get",
                target.getName(), efficiency
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return efficiency;
    }

    private static int runGetGateStrain(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int strain = PlayerData.get(target).getGateStrain();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_strain_get",
                target.getName(), strain
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return strain;
    }

    private static int runGetOd(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int od = PlayerData.get(target).getOdCurrent();
        int max = BookOfLifeStats.maxOd(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.od_get",
                target.getName(), od, max
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return od;
    }

    private static int runSetOd(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        PlayerData.get(target).setOdCurrent(amount);
        PlayerDataEvents.sync(target);
        BookOfLifeStats.clampToMax(target);
        HahUeuh.CRIPPLED_STATE.checkRecovery(target);
        return feedback(ctx, "hahueuh.command.od_set", target.getName(),
                PlayerData.get(target).getOdCurrent(), BookOfLifeStats.maxOd(target));
    }

    private static int runSetMana(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        PlayerData.get(target).setManaCurrent(amount);
        PlayerDataEvents.sync(target);
        BookOfLifeStats.clampToMax(target);
        return feedback(ctx, "hahueuh.command.mana_set", target.getName(),
                PlayerData.get(target).getManaCurrent(), BookOfLifeStats.maxMana(target));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> buildSpiritCommand() {
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> add =
                Commands.literal("add");
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> remove =
                Commands.literal("remove");
        remove.then(Commands.literal("all").executes(RezeroCommand::runSpiritRemoveAll));

        for (MagicSchool school : MagicSchool.values()) {
            com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> addSchool =
                    Commands.literal(school.id);
            for (SpiritRank rank : SpiritRank.values()) {
                addSchool.then(Commands.literal(rank.id)
                        .executes(ctx -> runSpiritAdd(ctx, school, rank)));
            }
            add.then(addSchool);
            com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> removeSchool =
                    Commands.literal(school.id);
            for (SpiritRank rank : SpiritRank.values()) {
                removeSchool.then(Commands.literal(rank.id)
                        .executes(ctx -> runSpiritRemove(ctx, school, rank)));
            }
            remove.then(removeSchool);
        }

        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> addNamed =
                Commands.literal("named");
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> removeNamed =
                Commands.literal("named");
        for (NamedSpirit spirit : NamedSpirit.values()) {
            addNamed.then(Commands.literal(spirit.id)
                    .executes(ctx -> runSpiritAddNamed(ctx, spirit)));
            removeNamed.then(Commands.literal(spirit.id)
                    .executes(ctx -> runSpiritRemoveNamed(ctx, spirit)));
        }
        add.then(addNamed);
        remove.then(removeNamed);

        // The permission gate sits on the SUBCOMMANDS, not on "spirit", so unanchor stays reachable
        // without op -- it is a repair for a player's own stuck spirits, and runSpiritUnanchor* refuse
        // a target other than the caller unless they are an operator.
        return Commands.literal("spirit")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("get")
                                .requires(source -> source.hasPermission(2))
                                .executes(RezeroCommand::runSpiritGet))
                        .then(Commands.literal("affinity")
                                .requires(source -> source.hasPermission(2))
                                // get or set must be stated: a bare number silently meaning "write" is too
                                // easy to fire by accident on a hidden stat.
                                .then(Commands.literal("get").executes(RezeroCommand::runSpiritAffinity))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                                .executes(RezeroCommand::runSetSpiritAffinity))))
                        .then(Commands.literal("unanchor")
                                .executes(RezeroCommand::runSpiritUnanchorList)
                                .then(Commands.literal("all").executes(RezeroCommand::runSpiritUnanchorAll))
                                .then(Commands.argument("name", StringArgumentType.greedyString())
                                        .suggests(RezeroCommand::suggestAnchoredSpirits)
                                        .executes(RezeroCommand::runSpiritUnanchor)))
                        .then(add.requires(source -> source.hasPermission(2)))
                        .then(remove.requires(source -> source.hasPermission(2))));
    }

    /**
     * Waives skill cooldowns for one player REGARDLESS of gamemode, so a survival player can be
     * exempted for testing or an event without being handed creative.
     */
    private static int runSetCooldownsEnabled(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        net.noiilive.hahueuh.PlayerExemptions.setCooldownsEnabled(target, value);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                value ? "hahueuh.command.cooldowns_on" : "hahueuh.command.cooldowns_off",
                target.getName()).withStyle(ChatFormatting.GREEN), true);
        return value ? 1 : 0;
    }

    /** Waives casting costs for one player, again independently of gamemode. */
    private static int runSetManaCostEnabled(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        net.noiilive.hahueuh.PlayerExemptions.setManaCostEnabled(target, value);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                value ? "hahueuh.command.manacost_on" : "hahueuh.command.manacost_off",
                target.getName()).withStyle(ChatFormatting.GREEN), true);
        return value ? 1 : 0;
    }

    /** Clamped to the configured cap, like every other stat setter. */
    private static int runSetSpiritAffinity(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int max = ConfigMagic.SPIRIT_AFFINITY_MAX.get();
        int requested = IntegerArgumentType.getInteger(ctx, "value");
        int value = Math.max(0, Math.min(requested, max));
        net.noiilive.hahueuh.SpiritAffinity.set(target, value);
        if (value != requested) {
            ctx.getSource().sendSuccess(() -> Component.translatable(
                    "hahueuh.command.value_clamped", requested, value), false);
        }
        return runSpiritAffinity(ctx);
    }

    /** The only way to see affinity: it is hidden from every UI on purpose. */
    private static int runSpiritAffinity(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int value = net.noiilive.hahueuh.SpiritAffinity.get(target);
        int max = ConfigMagic.SPIRIT_AFFINITY_MAX.get();
        int percent = (int) Math.round(value * 100.0 / Math.max(1, max));
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "hahueuh.command.spirit_affinity", value, max, percent), false);
        return value;
    }

    /** Wipes every contract, graded and named, and strips any stones that held them. */
    private static int runSpiritRemoveAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int removed = SpiritData.roster(target).size();
        for (SpiritRecord record : SpiritData.roster(target)) {
            net.noiilive.hahueuh.SpiritAnchor.clearBound(target, record.id());
        }
        SpiritData.setRoster(target, new java.util.ArrayList<>());
        for (net.minecraft.world.item.ItemStack stack : net.noiilive.hahueuh.SpiritAnchor.carriedAnchors(target)) {
            net.noiilive.hahueuh.SpiritAnchor.clear(stack);
        }
        PlayerData.get(target).setNamedSpirits(0);
        int total = removed;
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirits_removed", total), true);
        return total;
    }

    /**
     * A player may unanchor their OWN spirits without op; touching anyone else needs permission 2.
     * Returns false and complains when refused.
     */
    private static boolean mayUnanchor(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        if (ctx.getSource().hasPermission(2)) return true;
        if (ctx.getSource().getEntity() == target) return true;
        ctx.getSource().sendFailure(Component.translatable("hahueuh.command.unanchor_not_self"));
        return false;
    }

    /** Frees every anchored spirit at once, stones included. */
    private static int runSpiritUnanchorAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        if (!mayUnanchor(ctx, target)) return 0;
        int freed = 0;
        for (SpiritRecord record : SpiritRoster.anchored(SpiritData.roster(target))) {
            SpiritData.update(target, record.withAnchored(false));
            net.noiilive.hahueuh.SpiritAnchor.clearBound(target, record.id());
            freed++;
        }
        for (net.minecraft.world.item.ItemStack stack : net.noiilive.hahueuh.SpiritAnchor.carriedAnchors(target)) {
            net.noiilive.hahueuh.SpiritAnchorData data = net.noiilive.hahueuh.SpiritAnchor.read(stack);
            if (data != null && data.isNamed()) {
                net.noiilive.hahueuh.SpiritAnchor.clear(stack);
                freed++;
            }
        }
        int total = freed;
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirits_unanchored", total), true);
        return total;
    }

    /** Completes on the target's own anchored spirit names, quoted so spaces survive. */
    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestAnchoredSpirits(
            CommandContext<CommandSourceStack> ctx,
            com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        try {
            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
            for (String label : anchoredNames(target)) {
                if (label.toLowerCase(java.util.Locale.ROOT)
                        .startsWith(builder.getRemaining().toLowerCase(java.util.Locale.ROOT))) {
                    builder.suggest(label);
                }
            }
        } catch (Exception ignored) {
            // The player argument may not be resolvable yet while the user is still typing.
        }
        return builder.buildFuture();
    }

    /**
     * Anchored spirit names, INCLUDING named spirits like Puck -- their anchor is a crystal too, and
     * leaving them out meant Puck could never be unanchored.
     */
    private static java.util.List<String> anchoredNames(ServerPlayer target) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (SpiritRecord record : SpiritRoster.anchored(SpiritData.roster(target))) {
            out.add(record.displayName().getString());
        }
        for (net.minecraft.world.item.ItemStack stack : net.noiilive.hahueuh.SpiritAnchor.carriedAnchors(target)) {
            net.noiilive.hahueuh.SpiritAnchorData data = net.noiilive.hahueuh.SpiritAnchor.read(stack);
            if (data != null && data.isNamed()) out.add(data.displayName().getString());
        }
        return out;
    }

    /** Lists what is anchored, so the player can see the exact name to pass. */
    private static int runSpiritUnanchorList(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        if (!mayUnanchor(ctx, target)) return 0;
        java.util.List<String> anchored = anchoredNames(target);
        if (anchored.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.no_anchored_spirits"), false);
            return 0;
        }
        for (String label : anchored) {
            ctx.getSource().sendSuccess(() -> Component.literal(label), false);
        }
        return anchored.size();
    }

    /**
     * Frees a named spirit. Deliberately a NO-OP when it is not anchored, so it is safe to run as a
     * blind repair when a crystal was lost in a way the destruction hooks missed.
     */
    private static int runSpiritUnanchor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        if (!mayUnanchor(ctx, target)) return 0;
        String wanted = StringArgumentType.getString(ctx, "name");
        for (SpiritRecord record : SpiritRoster.anchored(SpiritData.roster(target))) {
            if (record.displayName().getString().equalsIgnoreCase(wanted)) {
                SpiritData.update(target, record.withAnchored(false));
                // Clearing only the flag left the stone still showing its spirit; strip the crystal too
                // so the item and the roster agree.
                net.noiilive.hahueuh.SpiritAnchor.clearBound(target, record.id());
                ctx.getSource().sendSuccess(() -> Component.translatable(
                        "hahueuh.command.spirit_unanchored", record.displayName()), true);
                return 1;
            }
        }
        // Named spirits are not roster records; their anchor is the crystal itself, so freeing one
        // means stripping the stone.
        for (net.minecraft.world.item.ItemStack stack : net.noiilive.hahueuh.SpiritAnchor.carriedAnchors(target)) {
            net.noiilive.hahueuh.SpiritAnchorData data = net.noiilive.hahueuh.SpiritAnchor.read(stack);
            if (data == null || !data.isNamed()) continue;
            if (data.displayName().getString().equalsIgnoreCase(wanted)) {
                net.noiilive.hahueuh.SpiritAnchor.clear(stack);
                ctx.getSource().sendSuccess(() -> Component.translatable(
                        "hahueuh.command.spirit_unanchored", data.displayName()), true);
                return 1;
            }
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.no_anchored_spirits"), false);
        return 0;
    }

    private static int runSpiritGet(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        java.util.List<Component> spirits = SpiritContracts.describe(
                PlayerData.get(target).getSpiritContracts(),
                PlayerData.get(target).getNamedSpirits());
        if (spirits.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_none",
                    target.getName()).withStyle(ChatFormatting.GRAY), false);
            return 1;
        }
        MutableComponent list = Component.empty();
        for (int i = 0; i < spirits.size(); i++) {
            if (i > 0) list.append(Component.literal(", "));
            list.append(spirits.get(i));
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_get",
                target.getName(), list).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    private static int runSpiritAdd(CommandContext<CommandSourceStack> ctx,
                                    MagicSchool school, SpiritRank rank) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int[] counts = PlayerData.get(target).getSpiritContracts();
        PlayerData.get(target).setSpiritContracts(
                SpiritContracts.add(counts, school, rank));
        PlayerDataEvents.sync(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_added",
                SpiritContracts.elementalName(school, rank), target.getName())
                .withStyle(ChatFormatting.AQUA), true);
        return 1;
    }

    private static int runSpiritRemove(CommandContext<CommandSourceStack> ctx,
                                       MagicSchool school, SpiritRank rank) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int[] reduced = SpiritContracts.remove(
                PlayerData.get(target).getSpiritContracts(), school, rank);
        PlayerDataEvents.sync(target);
        if (reduced == null) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.spirit_missing",
                    target.getName()));
            return 0;
        }
        PlayerData.get(target).setSpiritContracts( reduced);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_removed",
                SpiritContracts.elementalName(school, rank), target.getName())
                .withStyle(ChatFormatting.GRAY), true);
        return 1;
    }

    private static int runSpiritAddNamed(CommandContext<CommandSourceStack> ctx,
                                         NamedSpirit spirit) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int mask = PlayerData.get(target).getNamedSpirits();
        if (ConfigMain.SINGLE_NAMED_SPIRIT_HOLDER.get()) {
            SpiritArts.transferNamed(ctx.getSource().getServer(), spirit, target);
        }
        PlayerData.get(target).setNamedSpirits(
                SpiritContracts.withNamed(mask, spirit, true));
        PlayerDataEvents.sync(target);
        SpiritSummons.onNamedContracted(target, spirit);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_added",
                Component.translatable(spirit.translationKey), target.getName())
                .withStyle(ChatFormatting.AQUA), true);
        return 1;
    }

    private static int runSpiritRemoveNamed(CommandContext<CommandSourceStack> ctx,
                                            NamedSpirit spirit) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int mask = PlayerData.get(target).getNamedSpirits();
        if (!SpiritContracts.hasNamed(mask, spirit)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.spirit_missing",
                    target.getName()));
            return 0;
        }
        PlayerData.get(target).setNamedSpirits(
                SpiritContracts.withNamed(mask, spirit, false));
        PlayerDataEvents.sync(target);
        net.noiilive.hahueuh.SpiritRevocations.get(ctx.getSource().getServer()).clearOwner(spirit, target.getUUID());
        SpiritSummons.onNamedReleased(ctx.getSource().getServer(), target.getUUID(), spirit);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_removed",
                Component.translatable(spirit.translationKey), target.getName())
                .withStyle(ChatFormatting.GRAY), true);
        return 1;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> magicCommand() {
        var playerArg = Commands.argument("player", EntityArgument.player());
        for (MagicSchool school : MagicSchool.values()) {
            playerArg.then(Commands.literal(school.id)
                    .then(Commands.literal("acquired")
                            .then(Commands.argument("value", BoolArgumentType.bool())
                                    .executes(ctx -> runMagicAcquired(ctx, school)))));
        }
        return Commands.literal("magic").requires(source -> source.hasPermission(2)).then(playerArg);
    }

    private static int runMagicAcquired(CommandContext<CommandSourceStack> ctx, MagicSchool school)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        school.grant(target, value);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.magic_acquired_set",
                target.getName(), Component.translatable(school.translationKey), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runGetChunkMana(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        int mana = ChunkManaData.available(chunk);
        int cap = ConfigMagic.CHUNK_AMBIENT_MANA_CAP.get();
        ChunkPos pos = chunk.getPos();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_mana_get",
                pos.x, pos.z, mana, cap).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return mana;
    }

    private static int runSetChunkMana(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        ChunkManaData.set(chunk, amount);
        ChunkPos pos = chunk.getPos();
        int stored = ChunkManaData.available(chunk);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_mana_set",
                pos.x, pos.z, stored).withStyle(ChatFormatting.GREEN), true);
        return stored;
    }

    private static int runGetChunkMiasma(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        int miasma = ChunkMiasmaData.get(chunk);
        int cap = ConfigMagic.MIASMA_CAP.get();
        ChunkPos pos = chunk.getPos();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_miasma_get",
                pos.x, pos.z, miasma, cap).withStyle(ChatFormatting.DARK_PURPLE), false);
        return miasma;
    }

    private static int runSetChunkMiasma(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        ChunkMiasmaData.set(chunk, amount);
        ChunkPos pos = chunk.getPos();
        int stored = ChunkMiasmaData.get(chunk);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_miasma_set",
                pos.x, pos.z, stored).withStyle(ChatFormatting.GREEN), true);
        return stored;
    }

    private static int runAllyRequest(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer requester = ctx.getSource().getPlayerOrException();
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "player");
        for (GameProfile profile : profiles) {
            HahUeuh.PLAYER_ALLIES.requestAlly(requester, profile);
        }
        return profiles.size();
    }

    private static int runAllyResponse(CommandContext<CommandSourceStack> ctx, boolean accept)
            throws CommandSyntaxException {
        ServerPlayer target = ctx.getSource().getPlayerOrException();
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "player");
        for (GameProfile profile : profiles) {
            if (accept) {
                HahUeuh.PLAYER_ALLIES.acceptRequest(target, profile);
            } else {
                HahUeuh.PLAYER_ALLIES.declineRequest(target, profile);
            }
        }
        return profiles.size();
    }

    private static int runAllyAttacksGet(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        boolean enabled = HahUeuh.PLAYER_ALLIES.allyAttacksEnabled(player.getUUID());
        ctx.getSource().sendSuccess(() -> Component.translatable(enabled
                ? "hahueuh.command.ally_attacks_on" : "hahueuh.command.ally_attacks_off")
                .withStyle(enabled ? ChatFormatting.YELLOW : ChatFormatting.GREEN), false);
        return enabled ? 1 : 0;
    }

    private static int runAllyAttacksSet(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        boolean enabled = BoolArgumentType.getBool(ctx, "value");
        HahUeuh.PLAYER_ALLIES.setAllyAttacks(player.getUUID(), enabled);
        ctx.getSource().sendSuccess(() -> Component.translatable(enabled
                ? "hahueuh.command.ally_attacks_set_on" : "hahueuh.command.ally_attacks_set_off")
                .withStyle(enabled ? ChatFormatting.YELLOW : ChatFormatting.GREEN), false);
        return enabled ? 1 : 0;
    }

    private static int runAllyRemove(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "player");
        for (GameProfile profile : profiles) {
            HahUeuh.PLAYER_ALLIES.removeAlly(player, profile);
        }
        return profiles.size();
    }

    private static int runSetSageCandidate(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().setSageCandidate(target.getUUID(), value);
        return feedback(ctx, "hahueuh.command.sage_candidate_set", target.getName(), String.valueOf(value));
    }

    private static int runSetWitchFactor(CommandContext<CommandSourceStack> ctx, WitchFactorAuthority sin)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        switch (sin) {
            case SLOTH -> am.setWitchFactorSloth(target.getUUID(), value);
            case GREED -> am.setWitchFactorGreed(target.getUUID(), value);
            case NONE -> {}
        }
        return feedback(ctx, sin == WitchFactorAuthority.SLOTH
                        ? "hahueuh.command.sloth_witch_factor_set"
                        : "hahueuh.command.greed_witch_factor_set",
                target.getName(), String.valueOf(value));
    }

    private static int runSlothAuthority(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfSloth(), am::setSloth,
                    "hahueuh.message.authority_reassigned", "hahueuh.authority.sloth");
        }
        am.setSloth(target.getUUID(), value);
        HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(target);
        return feedback(ctx, "hahueuh.command.sloth_authority_set", target.getName(), String.valueOf(value));
    }

    private static int runSlothVariant(CommandContext<CommandSourceStack> ctx, SlothVariant variant)
            throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        HahUeuh.SLOTH_COMPAT.ensureStartingScore(target.getUUID());
        defaultGrantWitchFactor(target, am.holdersOfWitchFactorSloth(), am::setWitchFactorSloth,
                WitchFactorAuthority.SLOTH);
        am.setSloth(target.getUUID(), true);
        am.setSlothVariant(target.getUUID(), variant);
        HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(target);
        return feedback(ctx, "hahueuh.command.sloth_variant_set", target.getName(),
                Component.translatable(variant.translationKey));
    }

    private static int runGreedAuthority(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfGreed(), am::setGreed,
                    "hahueuh.message.authority_reassigned", "hahueuh.authority.greed");
        }
        am.setGreed(target.getUUID(), value);
        HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(target);
        return feedback(ctx, "hahueuh.command.greed_authority_set", target.getName(), String.valueOf(value));
    }

    private static int runDomainAuthority(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfDomain(), am::setDomain,
                    "hahueuh.message.authority_reassigned", "hahueuh.authority.domain");
        }
        am.setDomain(target.getUUID(), value);
        HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.domain_authority_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }
}
