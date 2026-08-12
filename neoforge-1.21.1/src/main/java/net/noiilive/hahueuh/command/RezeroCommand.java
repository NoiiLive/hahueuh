package net.noiilive.hahueuh.command;

import net.noiilive.hahueuh.ConfigSpirit;

import net.noiilive.hahueuh.SpiritData;
import net.noiilive.hahueuh.SpiritRoster;
import net.noiilive.hahueuh.SpiritRecord;
import net.noiilive.hahueuh.BookOfLifeStats;
import net.noiilive.hahueuh.ConfigMagic;
import net.noiilive.hahueuh.ConfigMain;
import net.noiilive.hahueuh.ConfigSloth;
import net.noiilive.hahueuh.HahUeuh;
import net.noiilive.hahueuh.BookOfLifeAging;
import net.noiilive.hahueuh.ChunkManaData;
import net.noiilive.hahueuh.ChunkMiasmaData;
import net.noiilive.hahueuh.GateDefectiveState;
import net.noiilive.hahueuh.GateStrain;
import net.noiilive.hahueuh.MagicSchool;
import net.noiilive.hahueuh.ModAttachments;
import net.noiilive.hahueuh.NamedSpirit;
import net.noiilive.hahueuh.SpiritArts;
import net.noiilive.hahueuh.SpiritContracts;
import net.noiilive.hahueuh.SpiritSummons;
import net.noiilive.hahueuh.SpiritRank;
import net.noiilive.hahueuh.ConfigPlayer;
import net.noiilive.hahueuh.PlayerStats;
import net.noiilive.hahueuh.StatBonuses;
import net.noiilive.hahueuh.network.PlayerStat;
import net.noiilive.hahueuh.network.StatEntry;
import net.noiilive.hahueuh.PlayerLifespan;
import net.noiilive.hahueuh.network.GateDefectiveVariant;
import net.noiilive.hahueuh.network.GateStatus;
import net.noiilive.hahueuh.network.GreedVariant;
import net.noiilive.hahueuh.network.PlayerRace;
import net.noiilive.hahueuh.network.SlothVariant;
import net.noiilive.hahueuh.network.WitchFactorAuthority;
import net.noiilive.hahueuh.snapshot.PlayerAuthorityManager;
import com.mojang.authlib.GameProfile;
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
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.portal.DimensionTransition;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;
import java.util.List;
import java.util.Set;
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
                        .then(Commands.argument("player", EntityArgument.entity())
                                .suggests(CommandTargets.SUGGEST_LOOKED_AT)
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
                .then(magicCommand())
                .then(protectionCommand())
                .then(dataCommand())
                .then(Commands.literal("sagecandidate")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", BoolArgumentType.bool())
                                        .executes(RezeroCommand::runSageCandidate))))
                .then(Commands.literal("revive")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(RezeroCommand::runRevive)))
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
                .then(buildSpiritCommand())
                .then(Commands.literal("skill")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("cooldown")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("value", BoolArgumentType.bool())
                                                .executes(RezeroCommand::runSetCooldownsEnabled))
                                        .then(Commands.literal("reset")
                                                .executes(RezeroCommand::runResetCooldowns))))
                        .then(Commands.literal("manacost")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("value", BoolArgumentType.bool())
                                                .executes(RezeroCommand::runSetManaCostEnabled)))))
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
                        .then(Commands.argument("player", EntityArgument.entity()).suggests(CommandTargets.SUGGEST_LOOKED_AT)
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                                .executes(RezeroCommand::runSetMana)))))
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

    private static void syncAuthorities(Object target) {
        if (target instanceof ServerPlayer synced) HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(synced);
    }

    private static void enforceSingleHolder(CommandContext<CommandSourceStack> ctx, net.minecraft.world.entity.LivingEntity target,
            List<UUID> currentHolders, BiConsumer<UUID, Boolean> revoke, String messageKey, String authorityNameKey) {
        if (!ConfigMain.SINGLE_AUTHORITY_HOLDER.get()) return;
        MinecraftServer server = ctx.getSource().getServer();
        for (UUID holder : currentHolders) {
            if (holder.equals(target.getUUID())) continue;
            revoke.accept(holder, false);
            ServerPlayer previous = server.getPlayerList().getPlayer(holder);
            if (previous == null) continue;
            HahUeuh.SNAPSHOT_MANAGER.sendAuthoritiesTo(previous);
            previous.displayClientMessage(Component.translatable(messageKey,
                    Component.translatable(authorityNameKey), target.getName()).withStyle(ChatFormatting.RED), true);
        }
    }

    private static void defaultGrantWitchFactor(net.minecraft.world.entity.LivingEntity target, List<UUID> currentWitchFactorHolders,
            BiConsumer<UUID, Boolean> setWitchFactor, WitchFactorAuthority sin) {
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        UUID uuid = target.getUUID();
        if (!am.isSageCandidate(uuid) && am.hasOtherWitchFactor(uuid, sin)) return;
        boolean conflict = ConfigMain.SINGLE_AUTHORITY_HOLDER.get()
                && currentWitchFactorHolders.stream().anyMatch(u -> !u.equals(uuid));
        if (!conflict) setWitchFactor.accept(uuid, true);
    }

    private static int runAuthority(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfReturnByDeath(), am::setReturnByDeath,
                    "hahueuh.message.authority_reassigned", "hahueuh.authority.return_by_death");
        }
        am.setReturnByDeath(target.getUUID(), value);
        syncAuthorities(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.rbd_authority_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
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
        syncAuthorities(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.domain_authority_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runSlothAuthority(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value) {
            HahUeuh.SLOTH_COMPAT.ensureStartingScore(target.getUUID());
            defaultGrantWitchFactor(target, am.holdersOfWitchFactorSloth(), am::setWitchFactorSloth, WitchFactorAuthority.SLOTH);
        } else {
            am.setWitchFactorSloth(target.getUUID(), false);
        }
        am.setSloth(target.getUUID(), value);
        syncAuthorities(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.sloth_authority_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runSlothWitchFactor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value && !am.canUseSloth(target.getUUID())) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_authority",
                    target.getName(), Component.translatable("hahueuh.authority.sloth")));
            return 0;
        }
        if (value && !am.isSageCandidate(target.getUUID()) && am.hasOtherWitchFactor(target.getUUID(), WitchFactorAuthority.SLOTH)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_sage_candidate",
                    target.getName()));
            return 0;
        }
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfWitchFactorSloth(), am::setWitchFactorSloth,
                    "hahueuh.message.witch_factor_reassigned", "hahueuh.authority.sloth");
        }
        am.setWitchFactorSloth(target.getUUID(), value);
        if (value) net.noiilive.hahueuh.DivineProtections.stripForWitchFactor(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.sloth_witch_factor_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runSlothVariant(CommandContext<CommandSourceStack> ctx, SlothVariant variant) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        HahUeuh.SLOTH_COMPAT.ensureStartingScore(target.getUUID());
        defaultGrantWitchFactor(target, am.holdersOfWitchFactorSloth(), am::setWitchFactorSloth, WitchFactorAuthority.SLOTH);
        am.setSloth(target.getUUID(), true);
        am.setSlothVariant(target.getUUID(), variant);
        syncAuthorities(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.sloth_variant_set",
                target.getName(), Component.translatable(variant.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return 1;
    }

    private static int runGetSlothCompat(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int score = HahUeuh.SLOTH_COMPAT.getScore(target.getUUID());
        int threshold = ConfigSloth.SLOTH_COMPAT_THRESHOLD.getAsInt();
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

    private static int runGreedAuthority(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value) {
            HahUeuh.GREED_COMPAT.ensureStartingScore(target.getUUID());
            defaultGrantWitchFactor(target, am.holdersOfWitchFactorGreed(), am::setWitchFactorGreed, WitchFactorAuthority.GREED);
        } else {
            am.setWitchFactorGreed(target.getUUID(), false);
        }
        am.setGreed(target.getUUID(), value);
        if (!value) {
            HahUeuh.LITTLE_KING.releaseAllImplants(target.getUUID());
        }
        syncAuthorities(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.greed_authority_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runGreedWitchFactor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        if (value && !am.canUseGreed(target.getUUID())) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_authority",
                    target.getName(), Component.translatable("hahueuh.authority.greed")));
            return 0;
        }
        if (value && !am.isSageCandidate(target.getUUID()) && am.hasOtherWitchFactor(target.getUUID(), WitchFactorAuthority.GREED)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.witch_factor_needs_sage_candidate",
                    target.getName()));
            return 0;
        }
        if (value) {
            enforceSingleHolder(ctx, target, am.holdersOfWitchFactorGreed(), am::setWitchFactorGreed,
                    "hahueuh.message.witch_factor_reassigned", "hahueuh.authority.greed");
        }
        am.setWitchFactorGreed(target.getUUID(), value);
        if (value) net.noiilive.hahueuh.DivineProtections.stripForWitchFactor(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.greed_witch_factor_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runGreedVariant(CommandContext<CommandSourceStack> ctx, GreedVariant variant) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        HahUeuh.GREED_COMPAT.ensureStartingScore(target.getUUID());
        defaultGrantWitchFactor(target, am.holdersOfWitchFactorGreed(), am::setWitchFactorGreed, WitchFactorAuthority.GREED);
        am.setGreed(target.getUUID(), true);
        am.setGreedVariant(target.getUUID(), variant);
        if (variant != GreedVariant.LIONSHEART) {
            HahUeuh.LITTLE_KING.releaseAllImplants(target.getUUID());
        }
        syncAuthorities(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.greed_variant_set",
                target.getName(), Component.translatable(variant.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return 1;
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

    private static int runSageCandidate(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager().setSageCandidate(target.getUUID(), value);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.sage_candidate_set",
                target.getName(), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runAllyRequest(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer requester = ctx.getSource().getPlayerOrException();
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(ctx, "player");
        for (GameProfile profile : profiles) {
            HahUeuh.PLAYER_ALLIES.requestAlly(requester, profile);
        }
        return profiles.size();
    }

    private static int runAllyResponse(CommandContext<CommandSourceStack> ctx, boolean accept) throws CommandSyntaxException {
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

    private static int runRevive(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

        boolean keepInventory = target.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
        DimensionTransition transition = target.findRespawnPositionAndUseSpawnBlock(keepInventory, DimensionTransition.DO_NOTHING);

        target.setGameMode(GameType.SURVIVAL);
        target.teleportTo(transition.newLevel(), transition.pos().x, transition.pos().y, transition.pos().z,
                Set.of(), transition.yRot(), transition.xRot());
        target.setHealth(target.getMaxHealth());

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.revived", target.getName())
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runGetRace(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerRace race = target.getData(ModAttachments.PLAYER_RACE.get());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.race_get",
                target.getName(), Component.translatable(race.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }

    private static int runSetRace(CommandContext<CommandSourceStack> ctx, PlayerRace race) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerRace previousRace = target.getData(ModAttachments.PLAYER_RACE.get());
        target.setData(ModAttachments.PLAYER_RACE.get(), race);
        if (previousRace != race) {
            PlayerLifespan.reroll(target, race);
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.race_set",
                target.getName(), Component.translatable(race.translationKey)
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runGetGate(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStatus gate = net.noiilive.hahueuh.MagicGate.statusOf(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_get",
                target.getName(), Component.translatable(gate.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }

    private static int runSetGate(CommandContext<CommandSourceStack> ctx, GateStatus gate) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStatus previousGate = target.getData(ModAttachments.PLAYER_GATE_STATUS.get());
        target.setData(ModAttachments.PLAYER_GATE_STATUS.get(), gate);
        if (gate == GateStatus.DEFECTIVE && previousGate != GateStatus.DEFECTIVE) {
            GateDefectiveState.reroll(target);
        }
        if (gate == GateStatus.DEFECTIVE) GateDefectiveState.ensureRolled(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_set",
                target.getName(), Component.translatable(gate.translationKey)
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runGetGateDefective(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateDefectiveState.ensureRolled(target);
        GateDefectiveVariant variant = GateDefectiveVariant.byOrdinal(
                target.getData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get()));
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_defective_get",
                target.getName(), Component.translatable(variant.translationKey)
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return 1;
    }

    private static int runSetGateDefective(CommandContext<CommandSourceStack> ctx, GateDefectiveVariant variant) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        target.setData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get(), variant.ordinal());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_defective_set",
                target.getName(), Component.translatable(variant.translationKey)
        ).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runGetGateOutput(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStrain.ensureRolled(target);
        int output = target.getData(ModAttachments.PLAYER_GATE_OUTPUT.get());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_output_get",
                target.getName(), output
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return output;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> buildSpiritCommand() {
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> add =
                Commands.literal("add");
        com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> remove =
                Commands.literal("remove");
        remove.then(Commands.literal("all").executes(RezeroCommand::runSpiritRemoveAll));

        for (MagicSchool school : MagicSchool.ELEMENTS) {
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

        return Commands.literal("spirit")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("get")
                                .requires(source -> source.hasPermission(2))
                                .executes(RezeroCommand::runSpiritGet))
                        .then(Commands.literal("affinity")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.literal("get").executes(RezeroCommand::runSpiritAffinity))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                                .executes(RezeroCommand::runSetSpiritAffinity))))
                        .then(Commands.literal("recall")
                                .executes(RezeroCommand::runSpiritRecall))
                        .then(Commands.literal("unanchor")
                                .executes(RezeroCommand::runSpiritUnanchorList)
                                .then(Commands.literal("all").executes(RezeroCommand::runSpiritUnanchorAll))
                                .then(Commands.argument("name", StringArgumentType.greedyString())
                                        .suggests(RezeroCommand::suggestAnchoredSpirits)
                                        .executes(RezeroCommand::runSpiritUnanchor)))
                        .then(add.requires(source -> source.hasPermission(2)))
                        .then(remove.requires(source -> source.hasPermission(2))));
    }

    private static int runSpiritRecall(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int recalled = net.noiilive.hahueuh.SpiritRecall.recall(target, true);
        Component message = recalled > 0
                ? Component.translatable("hahueuh.command.spirit_recalled", recalled, target.getName())
                : Component.translatable("hahueuh.command.spirit_recall_none", target.getName());
        ctx.getSource().sendSuccess(() -> message.copy().withStyle(ChatFormatting.GREEN), true);
        return recalled;
    }

    private static int runSetCooldownsEnabled(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        net.noiilive.hahueuh.PlayerExemptions.setCooldownsEnabled(target, value);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                value ? "hahueuh.command.cooldowns_on" : "hahueuh.command.cooldowns_off",
                target.getName()).withStyle(ChatFormatting.GREEN), true);
        return value ? 1 : 0;
    }

    private static int runResetCooldowns(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        net.noiilive.hahueuh.AbilityCooldownResync.clearAllFor(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.cooldowns_reset",
                target.getName()).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runSetManaCostEnabled(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        net.noiilive.hahueuh.PlayerExemptions.setManaCostEnabled(target, value);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                value ? "hahueuh.command.manacost_on" : "hahueuh.command.manacost_off",
                target.getName()).withStyle(ChatFormatting.GREEN), true);
        return value ? 1 : 0;
    }

    private static int runSetSpiritAffinity(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int max = ConfigSpirit.SPIRIT_AFFINITY_MAX.getAsInt();
        int requested = IntegerArgumentType.getInteger(ctx, "value");
        int value = Math.max(0, Math.min(requested, max));
        net.noiilive.hahueuh.SpiritAffinity.set(target, value);
        if (value != requested) {
            ctx.getSource().sendSuccess(() -> Component.translatable(
                    "hahueuh.command.value_clamped", requested, value), false);
        }
        return runSpiritAffinity(ctx);
    }

    private static int runSpiritAffinity(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int value = net.noiilive.hahueuh.SpiritAffinity.get(target);
        int max = ConfigSpirit.SPIRIT_AFFINITY_MAX.getAsInt();
        int percent = (int) Math.round(value * 100.0 / Math.max(1, max));
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "hahueuh.command.spirit_affinity", value, max, percent), false);
        return value;
    }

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
        target.setData(ModAttachments.PLAYER_NAMED_SPIRITS.get(), 0);
        int total = removed;
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirits_removed", total), true);
        return total;
    }

    private static boolean mayUnanchor(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        if (ctx.getSource().hasPermission(2)) return true;
        if (ctx.getSource().getEntity() == target) return true;
        ctx.getSource().sendFailure(Component.translatable("hahueuh.command.unanchor_not_self"));
        return false;
    }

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
        }
        return builder.buildFuture();
    }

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

    private static int runSpiritUnanchor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        if (!mayUnanchor(ctx, target)) return 0;
        String wanted = StringArgumentType.getString(ctx, "name");
        for (SpiritRecord record : SpiritRoster.anchored(SpiritData.roster(target))) {
            if (record.displayName().getString().equalsIgnoreCase(wanted)) {
                SpiritData.update(target, record.withAnchored(false));
                net.noiilive.hahueuh.SpiritAnchor.clearBound(target, record.id());
                ctx.getSource().sendSuccess(() -> Component.translatable(
                        "hahueuh.command.spirit_unanchored", record.displayName()), true);
                return 1;
            }
        }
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
        java.util.List<Component> spirits = net.noiilive.hahueuh.SpiritRoster.describe(
                net.noiilive.hahueuh.SpiritData.roster(target),
                target.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get()));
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
        SpiritRecord record = SpiritRecord.create(school, rank, java.util.UUID.randomUUID())
                .withGeneratedName(net.noiilive.hahueuh.SpiritNames.generate(rank, target.getRandom()))
                .withLevel(net.noiilive.hahueuh.SpiritLevels.rollStartingLevel(rank, target.getRandom()), 0);
        java.util.List<SpiritRecord> roster = new java.util.ArrayList<>(SpiritData.roster(target));
        roster.add(record);
        SpiritData.setRoster(target, roster);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_added",
                Component.translatable("hahueuh.command.spirit_entry", record.displayName(),
                        SpiritContracts.elementalName(school, rank)), target.getName())
                .withStyle(ChatFormatting.AQUA), true);
        return 1;
    }

    private static int runSpiritRemove(CommandContext<CommandSourceStack> ctx,
                                       MagicSchool school, SpiritRank rank) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        java.util.List<SpiritRecord> roster = new java.util.ArrayList<>(SpiritData.roster(target));
        SpiritRecord match = null;
        for (SpiritRecord record : roster) {
            if (record.school() != school || record.rank() != rank) continue;
            if (match == null || (match.anchored() && !record.anchored())) match = record;
        }
        if (match == null) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.spirit_missing",
                    target.getName()));
            return 0;
        }
        SpiritRecord removed = match;
        roster.remove(removed);
        net.noiilive.hahueuh.SpiritAnchor.clearBound(target, removed.id());
        SpiritData.setRoster(target, roster);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_removed",
                Component.translatable("hahueuh.command.spirit_entry", removed.displayName(),
                        SpiritContracts.elementalName(school, rank)), target.getName())
                .withStyle(ChatFormatting.GRAY), true);
        return 1;
    }

    private static int runSpiritAddNamed(CommandContext<CommandSourceStack> ctx,
                                         NamedSpirit spirit) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int mask = target.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get());
        if (ConfigMain.SINGLE_NAMED_SPIRIT_HOLDER.get()) {
            SpiritArts.transferNamed(ctx.getSource().getServer(), spirit, target);
        }
        target.setData(ModAttachments.PLAYER_NAMED_SPIRITS.get(),
                SpiritContracts.withNamed(mask, spirit, true));
        SpiritSummons.onNamedContracted(target, spirit);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_added",
                Component.translatable(spirit.translationKey), target.getName())
                .withStyle(ChatFormatting.AQUA), true);
        return 1;
    }

    private static int runSpiritRemoveNamed(CommandContext<CommandSourceStack> ctx,
                                            NamedSpirit spirit) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int mask = target.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get());
        if (!SpiritContracts.hasNamed(mask, spirit)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.spirit_missing",
                    target.getName()));
            return 0;
        }
        target.setData(ModAttachments.PLAYER_NAMED_SPIRITS.get(),
                SpiritContracts.withNamed(mask, spirit, false));
        net.noiilive.hahueuh.SpiritRevocations.get(ctx.getSource().getServer()).clearOwner(spirit, target.getUUID());
        SpiritSummons.onNamedReleased(ctx.getSource().getServer(), target.getUUID(), spirit);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.spirit_removed",
                Component.translatable(spirit.translationKey), target.getName())
                .withStyle(ChatFormatting.GRAY), true);
        return 1;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> dataCommand() {
        return Commands.literal("data")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("preset")
                                .then(Commands.literal("subaru").executes(RezeroCommand::runPresetSubaru))
                                .then(Commands.literal("reinhard").executes(RezeroCommand::runPresetReinhard)))
                        .then(Commands.literal("reset").executes(RezeroCommand::runDataReset)));
    }

    private static void wipePlayerData(ServerPlayer target) {
        target.removeData(ModAttachments.PLAYER_RACE.get());
        target.removeData(ModAttachments.PLAYER_AGE.get());
        target.removeData(ModAttachments.PLAYER_AGE_LAST_DAY.get());
        target.removeData(ModAttachments.PLAYER_LIFESPAN.get());
        target.removeData(ModAttachments.PLAYER_REPUTATION.get());
        target.removeData(ModAttachments.PLAYER_GATE_STATUS.get());
        target.removeData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get());
        target.removeData(ModAttachments.PLAYER_GATE_OUTPUT.get());
        target.removeData(ModAttachments.PLAYER_GATE_EFFICIENCY.get());
        target.removeData(ModAttachments.PLAYER_GATE_STRAIN.get());
        target.removeData(ModAttachments.PLAYER_MANA_CURRENT.get());
        target.removeData(ModAttachments.PLAYER_OD_CURRENT.get());
        target.removeData(ModAttachments.PLAYER_OD_DEPLETED.get());
        target.removeData(ModAttachments.PLAYER_SPELL_HEAT.get());
        target.removeData(ModAttachments.PLAYER_HEAT_DECAY_BASE.get());
        target.removeData(ModAttachments.PLAYER_HEAT_DECAY_START.get());
        target.removeData(ModAttachments.PLAYER_STRAIN_DECAY_BASE.get());
        target.removeData(ModAttachments.PLAYER_STRAIN_DECAY_START.get());
        target.removeData(ModAttachments.PLAYER_STORED_SPELL.get());
        target.removeData(ModAttachments.PLAYER_MAGIC_ROLLED.get());
        target.removeData(ModAttachments.PLAYER_MAGIC_SCHOOLS.get());
        target.removeData(ModAttachments.PLAYER_DIVINE_PROTECTIONS.get());
        target.removeData(ModAttachments.PLAYER_STATS.get());
        target.removeData(ModAttachments.PLAYER_TEMP_STATS.get());
        target.removeData(ModAttachments.PLAYER_SPIRIT_CONTRACTS.get());
        target.removeData(ModAttachments.PLAYER_SPIRIT_ROSTER.get());
        target.removeData(ModAttachments.PLAYER_TEMP_SPIRITS.get());
        target.removeData(ModAttachments.PLAYER_SPIRIT_AFFINITY.get());
        target.removeData(ModAttachments.PLAYER_SPIRIT_ABILITY_LOCKS.get());
        target.removeData(ModAttachments.PLAYER_NAMED_SPIRITS.get());
        target.removeData(ModAttachments.PLAYER_COOLDOWNS_ENABLED.get());
        target.removeData(ModAttachments.PLAYER_MANA_COST_ENABLED.get());
        target.removeData(ModAttachments.PLAYER_SEALED.get());
        target.removeData(ModAttachments.PLAYER_EMM_ACTIVE.get());
        target.removeData(ModAttachments.PLAYER_HAS_TRAPPED_ENTITIES.get());
        target.removeData(ModAttachments.ENTITY_WOUNDS.get());
    }

    private static int runDataReset(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        MinecraftServer server = ctx.getSource().getServer();
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        java.util.UUID uuid = target.getUUID();

        for (net.minecraft.resources.ResourceLocation id : net.noiilive.hahueuh.DivineProtections.held(target)) {
            net.noiilive.hahueuh.DivineProtections.DivineProtection protection =
                    net.noiilive.hahueuh.DivineProtections.get(id);
            if (protection != null && protection.unique()) {
                net.noiilive.hahueuh.DivineProtectionOwners.get(server).clearOwner(id, uuid);
            }
        }

        am.setReturnByDeath(uuid, false);
        am.setDomain(uuid, false);
        am.setSloth(uuid, false);
        am.setWitchFactorSloth(uuid, false);
        am.setGreed(uuid, false);
        am.setWitchFactorGreed(uuid, false);
        am.setSageCandidate(uuid, false);
        HahUeuh.SLOTH_COMPAT.setScore(uuid, 0);
        HahUeuh.GREED_COMPAT.setScore(uuid, 0);
        syncAuthorities(target);

        net.noiilive.hahueuh.ProtectionTimers.get(server).clearFor(uuid);
        wipePlayerData(target);

        net.noiilive.hahueuh.PlayerLifespan.ensureRolled(target);
        net.noiilive.hahueuh.StartingMagic.ensureRolled(target);
        GateDefectiveState.ensureRolled(target);
        GateStrain.ensureRolled(target);
        PlayerStats.ensureRolled(target);
        net.noiilive.hahueuh.DivineProtections.ensureRolled(target);
        net.noiilive.hahueuh.SpiritAffinity.get(target);
        BookOfLifeStats.setOdToMax(target);

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.data_reset",
                target.getName()).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static void clearForPreset(ServerPlayer target, MinecraftServer server) {
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();
        java.util.UUID uuid = target.getUUID();

        for (net.minecraft.resources.ResourceLocation id : net.noiilive.hahueuh.DivineProtections.held(target)) {
            net.noiilive.hahueuh.DivineProtections.DivineProtection protection =
                    net.noiilive.hahueuh.DivineProtections.get(id);
            if (protection != null && protection.unique()) {
                net.noiilive.hahueuh.DivineProtectionOwners.get(server).clearOwner(id, uuid);
            }
        }

        am.setReturnByDeath(uuid, false);
        am.setDomain(uuid, false);
        am.setSloth(uuid, false);
        am.setWitchFactorSloth(uuid, false);
        am.setGreed(uuid, false);
        am.setWitchFactorGreed(uuid, false);
        am.setSageCandidate(uuid, false);
        HahUeuh.SLOTH_COMPAT.setScore(uuid, 0);
        HahUeuh.GREED_COMPAT.setScore(uuid, 0);

        net.noiilive.hahueuh.ProtectionTimers.get(server).clearFor(uuid);
        wipePlayerData(target);

        net.noiilive.hahueuh.PlayerLifespan.ensureRolled(target);
        net.noiilive.hahueuh.StartingMagic.ensureRolled(target);
        GateDefectiveState.ensureRolled(target);
        GateStrain.ensureRolled(target);
        PlayerStats.ensureRolled(target);
        net.noiilive.hahueuh.DivineProtections.set(target, java.util.List.of());
        net.noiilive.hahueuh.SpiritAffinity.get(target);
        syncAuthorities(target);
    }

    private static void presetStat(ServerPlayer target, PlayerStat stat, int capacity, int proficiency) {
        PlayerStats.setCapacity(target, stat, capacity);
        PlayerStats.setProficiency(target, stat, proficiency);
    }

    private static void presetGive(ServerPlayer target, net.minecraft.world.item.ItemStack stack) {
        if (!target.getInventory().add(stack)) target.drop(stack, false);
    }

    private static final net.minecraft.resources.ResourceLocation[] REINHARD_PROTECTIONS = {
            net.noiilive.hahueuh.OdLagna.PROTECTION_ID,
            net.noiilive.hahueuh.SwordSaint.PROTECTION_ID,
            net.noiilive.hahueuh.Phoenix.PROTECTION_ID,
            net.noiilive.hahueuh.Judgement.PROTECTION_ID,
            net.noiilive.hahueuh.ArrowEvasion.PROTECTION_ID,
            net.noiilive.hahueuh.ArrowStriking.PROTECTION_ID,
            net.noiilive.hahueuh.AntiMalignance.PROTECTION_ID,
            net.noiilive.hahueuh.SwiftRunning.PROTECTION_ID,
            net.noiilive.hahueuh.RidingAnimals.PROTECTION_ID,
            net.noiilive.hahueuh.Initiative.PROTECTION_ID,
            net.noiilive.hahueuh.FirstSight.PROTECTION_ID,
            net.noiilive.hahueuh.SecondComing.PROTECTION_ID,
            net.noiilive.hahueuh.StatMastery.UNARMED_COMBAT_ID,
            net.noiilive.hahueuh.StatMastery.WEAPON_GOD_ID,
            net.noiilive.hahueuh.Lakes.PROTECTION_ID,
            net.noiilive.hahueuh.Clouds.PROTECTION_ID,
            net.noiilive.hahueuh.LightningCloud.PROTECTION_ID,
            net.noiilive.hahueuh.BlessedFood.FLAVOR_KING_ID,
            net.noiilive.hahueuh.BlessedFood.ROASTED_FOOD_ID,
            net.noiilive.hahueuh.Training.PROTECTION_ID,
            net.noiilive.hahueuh.Instruction.PROTECTION_ID,
            net.noiilive.hahueuh.Detoxification.PROTECTION_ID,
            net.noiilive.hahueuh.SheddingBlood.PROTECTION_ID,
            net.noiilive.hahueuh.Vegetation.PROTECTION_ID,
            net.noiilive.hahueuh.AirDashing.PROTECTION_ID,
            net.noiilive.hahueuh.Fireplay.PROTECTION_ID,
            net.noiilive.hahueuh.Telepathy.PROTECTION_ID,
    };

    private static int runPresetReinhard(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        clearForPreset(target, ctx.getSource().getServer());

        for (MagicSchool school : MagicSchool.ELEMENTS) school.grant(target, false);

        target.setData(ModAttachments.PLAYER_GATE_STATUS.get(), GateStatus.DEFECTIVE);
        target.setData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get(),
                net.noiilive.hahueuh.network.GateDefectiveVariant.NO_RELEASE.ordinal());
        target.setData(ModAttachments.PLAYER_GATE_OUTPUT.get(), 1);
        target.setData(ModAttachments.PLAYER_GATE_EFFICIENCY.get(), 1);
        net.noiilive.hahueuh.SpiritAffinity.set(target, 1);

        target.setData(ModAttachments.PLAYER_RACE.get(), PlayerRace.HUMAN);
        target.setData(ModAttachments.PLAYER_LIFESPAN.get(), 200);
        target.setData(ModAttachments.PLAYER_AGE.get(), 19);
        BookOfLifeStats.clampToMax(target);
        BookOfLifeStats.setOdToMax(target);
        BookOfLifeAging.checkOldAge(target);

        presetStat(target, PlayerStat.TENACITY, 10, 10);
        presetStat(target, PlayerStat.FORTITUDE, 10, 10);
        presetStat(target, PlayerStat.STRENGTH, 10, 10);
        presetStat(target, PlayerStat.REFLEXES, 10, 10);
        presetStat(target, PlayerStat.MAGIC, 1, 1);
        presetStat(target, PlayerStat.COMBAT, 10, 10);

        for (net.minecraft.resources.ResourceLocation id : REINHARD_PROTECTIONS) {
            net.noiilive.hahueuh.DivineProtections.grant(target, id);
        }

        presetGive(target, new net.minecraft.world.item.ItemStack(
                net.noiilive.hahueuh.ModItems.DRAGON_SWORD_REID.get()));

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.preset_applied",
                "Reinhard", target.getName()).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int runPresetSubaru(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerAuthorityManager am = HahUeuh.SNAPSHOT_MANAGER.getAuthorityManager();

        clearForPreset(target, ctx.getSource().getServer());

        enforceSingleHolder(ctx, target, am.holdersOfReturnByDeath(), am::setReturnByDeath,
                "hahueuh.message.authority_reassigned", "hahueuh.authority.return_by_death");
        am.setReturnByDeath(target.getUUID(), true);

        HahUeuh.SLOTH_COMPAT.ensureStartingScore(target.getUUID());
        defaultGrantWitchFactor(target, am.holdersOfWitchFactorSloth(), am::setWitchFactorSloth,
                WitchFactorAuthority.SLOTH);
        am.setSloth(target.getUUID(), true);
        am.setSlothVariant(target.getUUID(), SlothVariant.INVISIBLE_PROVIDENCE);
        HahUeuh.SLOTH_COMPAT.setScore(target.getUUID(), 90);

        HahUeuh.GREED_COMPAT.ensureStartingScore(target.getUUID());
        defaultGrantWitchFactor(target, am.holdersOfWitchFactorGreed(), am::setWitchFactorGreed,
                WitchFactorAuthority.GREED);
        am.setGreed(target.getUUID(), true);
        am.setGreedVariant(target.getUUID(), GreedVariant.CORLEONIS);
        HahUeuh.GREED_COMPAT.setScore(target.getUUID(), 95);

        am.setSageCandidate(target.getUUID(), true);
        syncAuthorities(target);

        MagicSchool.YIN.grant(target, true);

        int namedMask = target.getData(ModAttachments.PLAYER_NAMED_SPIRITS.get());
        if (ConfigMain.SINGLE_NAMED_SPIRIT_HOLDER.get()) {
            SpiritArts.transferNamed(ctx.getSource().getServer(), NamedSpirit.BEATRICE, target);
        }
        target.setData(ModAttachments.PLAYER_NAMED_SPIRITS.get(),
                SpiritContracts.withNamed(namedMask, NamedSpirit.BEATRICE, true));
        SpiritSummons.onNamedContracted(target, NamedSpirit.BEATRICE);

        target.setData(ModAttachments.PLAYER_GATE_STATUS.get(), GateStatus.OPEN);
        target.setData(ModAttachments.PLAYER_GATE_DEFECTIVE_VARIANT.get(), -1);
        target.setData(ModAttachments.PLAYER_GATE_OUTPUT.get(),
                Math.min(3, ConfigMagic.GATE_OUTPUT_MAX.getAsInt()));
        target.setData(ModAttachments.PLAYER_GATE_EFFICIENCY.get(),
                Math.min(1, ConfigMagic.GATE_EFFICIENCY_MAX.getAsInt()));
        net.noiilive.hahueuh.SpiritAffinity.set(target, 9);

        target.setData(ModAttachments.PLAYER_RACE.get(), PlayerRace.HUMAN);
        target.setData(ModAttachments.PLAYER_LIFESPAN.get(), 112);
        target.setData(ModAttachments.PLAYER_AGE.get(), 17);
        BookOfLifeStats.clampToMax(target);
        BookOfLifeStats.setOdToMax(target);
        BookOfLifeAging.checkOldAge(target);

        presetStat(target, PlayerStat.TENACITY, 10, 4);
        presetStat(target, PlayerStat.FORTITUDE, 3, 2);
        presetStat(target, PlayerStat.STRENGTH, 2, 1);
        presetStat(target, PlayerStat.REFLEXES, 3, 1);
        presetStat(target, PlayerStat.MAGIC, 3, 2);
        presetStat(target, PlayerStat.COMBAT, 2, 1);

        presetGive(target, new net.minecraft.world.item.ItemStack(net.noiilive.hahueuh.ModItems.SUBARU_JACKET.get()));
        presetGive(target, new net.minecraft.world.item.ItemStack(net.noiilive.hahueuh.ModItems.SUBARU_PANTS.get()));
        presetGive(target, new net.minecraft.world.item.ItemStack(net.noiilive.hahueuh.ModItems.SUBARU_SHOES.get()));
        presetGive(target, new net.minecraft.world.item.ItemStack(net.noiilive.hahueuh.ModItems.GUILTYWHIP.get()));

        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.preset_applied",
                "Subaru", target.getName()).withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> protectionCommand() {
        return Commands.literal("protection")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.entity())
                        .suggests(CommandTargets.SUGGEST_LOOKED_AT)
                        .then(Commands.literal("get").executes(RezeroCommand::runProtectionGet))
                        .then(Commands.literal("reroll").executes(RezeroCommand::runProtectionReroll))
                        .then(Commands.literal("add")
                                .then(Commands.argument("protection", StringArgumentType.greedyString())
                                        .suggests(RezeroCommand::suggestProtections)
                                        .executes(RezeroCommand::runProtectionAdd)))
                        .then(Commands.literal("remove")
                                .then(Commands.literal("all").executes(RezeroCommand::runProtectionRemoveAll))
                                .then(Commands.argument("protection", StringArgumentType.greedyString())
                                        .suggests(RezeroCommand::suggestHeldProtections)
                                        .executes(RezeroCommand::runProtectionRemove))));
    }

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestHeldProtections(
            CommandContext<CommandSourceStack> ctx, com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase(java.util.Locale.ROOT);
        try {
            net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
            for (net.minecraft.resources.ResourceLocation id : net.noiilive.hahueuh.DivineProtections.heldBy(target)) {
                String key = id.toString();
                if (key.toLowerCase(java.util.Locale.ROOT).startsWith(remaining)) builder.suggest(key);
            }
        } catch (CommandSyntaxException ignored) {
        }
        return builder.buildFuture();
    }

    private static int runProtectionRemoveAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        java.util.List<net.minecraft.resources.ResourceLocation> held =
                net.noiilive.hahueuh.DivineProtections.heldBy(target);
        if (held.isEmpty()) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.protection_none", target.getName()));
            return 0;
        }
        net.noiilive.hahueuh.DivineProtections.clearAll(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.protection_removed_all",
                held.size(), target.getName()).withStyle(ChatFormatting.YELLOW), true);
        return held.size();
    }

    private static int runProtectionRemove(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        String raw = StringArgumentType.getString(ctx, "protection").trim();
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(
                raw.contains(":") ? raw : net.noiilive.hahueuh.HahUeuh.MODID + ":" + raw);
        var protection = id == null ? null : net.noiilive.hahueuh.DivineProtections.get(id);
        if (protection == null) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.protection_unknown", raw));
            return 0;
        }
        Component name = net.noiilive.hahueuh.DivineProtections.displayNameFor(target, id);
        if (!net.noiilive.hahueuh.DivineProtections.revokeFrom(target, id)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.protection_not_held",
                    target.getName(), name));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.protection_removed",
                name, target.getName()).withStyle(ChatFormatting.YELLOW), true);
        return 1;
    }

    private static int runProtectionGet(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        java.util.List<net.minecraft.resources.ResourceLocation> held =
                net.noiilive.hahueuh.DivineProtections.heldBy(target);
        if (held.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.translatable(
                    "hahueuh.command.protection_none", target.getName()).withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "hahueuh.command.protection_get", target.getName(), held.size()).withStyle(ChatFormatting.AQUA), false);
        for (net.minecraft.resources.ResourceLocation id : held) {
            var protection = net.noiilive.hahueuh.DivineProtections.get(id);
            var rarity = net.noiilive.hahueuh.DivineProtections.rarityOf(id);
            Component name = net.noiilive.hahueuh.DivineProtections.displayNameFor(target, id);
            ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.protection_entry",
                    name, rarity == null ? Component.literal("-") : Component.translatable(rarity.translationKey))
                    .withStyle(rarity == null ? ChatFormatting.GRAY : rarity.colour), false);
        }
        return held.size();
    }

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestProtections(
            CommandContext<CommandSourceStack> ctx, com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase(java.util.Locale.ROOT);
        for (var protection : net.noiilive.hahueuh.DivineProtections.all()) {
            String id = protection.id().toString();
            if (id.toLowerCase(java.util.Locale.ROOT).startsWith(remaining)
                    || protection.id().getPath().toLowerCase(java.util.Locale.ROOT).startsWith(remaining)) {
                builder.suggest(id);
            }
        }
        return builder.buildFuture();
    }

    private static int runProtectionAdd(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        String raw = StringArgumentType.getString(ctx, "protection").trim();
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(
                raw.contains(":") ? raw : net.noiilive.hahueuh.HahUeuh.MODID + ":" + raw);
        var protection = id == null ? null : net.noiilive.hahueuh.DivineProtections.get(id);
        if (protection == null) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.protection_unknown", raw));
            return 0;
        }
        if (net.noiilive.hahueuh.DivineProtections.owns(target, id)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.protection_already",
                    target.getName(), protection.displayName()));
            return 0;
        }
        if (target instanceof net.minecraft.world.entity.player.Player barred
                && net.noiilive.hahueuh.DivineProtections.barredByWitchFactor(barred)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.protection_barred",
                    target.getName(), protection.displayName()));
            return 0;
        }
        if (!net.noiilive.hahueuh.DivineProtections.grantTo(target, id)) {
            ctx.getSource().sendFailure(Component.translatable("hahueuh.command.protection_grant_failed",
                    target.getName(), protection.displayName()));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.protection_added",
                protection.displayName(), target.getName()).withStyle(ChatFormatting.GREEN), true);
        if (target instanceof ServerPlayer notified) {
            notified.displayClientMessage(Component.translatable("hahueuh.message.divine_protection_granted",
                    protection.displayName()).withStyle(ChatFormatting.GRAY), false);
        }
        return 1;
    }

    private static int runProtectionReroll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        net.noiilive.hahueuh.DivineProtections.reroll(target);
        int count = net.noiilive.hahueuh.DivineProtections.held(target).size();
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "hahueuh.command.protection_rerolled", target.getName(), count).withStyle(ChatFormatting.GREEN), true);
        return count;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> magicCommand() {
        var playerArg = Commands.argument("player", EntityArgument.entity()).suggests(CommandTargets.SUGGEST_LOOKED_AT);
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            playerArg.then(Commands.literal(school.id)
                    .then(Commands.literal("acquired")
                            .then(Commands.argument("value", BoolArgumentType.bool())
                                    .executes(ctx -> runMagicAcquired(ctx, school)))));
        }
        playerArg.then(Commands.literal("reroll").executes(RezeroCommand::runMagicReroll));
        return Commands.literal("magic").requires(source -> source.hasPermission(2)).then(playerArg);
    }

    private static int runMagicReroll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        net.noiilive.hahueuh.StartingMagic.reroll(target);
        java.util.List<Component> schools = new java.util.ArrayList<>();
        for (MagicSchool school : MagicSchool.ELEMENTS) {
            if (school.acquiredNatively(target)) schools.add(Component.translatable(school.translationKey));
        }
        Component list = schools.isEmpty()
                ? Component.translatable("hahueuh.command.magic_reroll_none")
                : net.minecraft.network.chat.ComponentUtils.formatList(schools, Component.literal(", "));
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.magic_rerolled",
                target.getName(), list).withStyle(ChatFormatting.GREEN), true);
        return schools.size();
    }

    private static int runMagicAcquired(CommandContext<CommandSourceStack> ctx, MagicSchool school)
            throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        boolean value = BoolArgumentType.getBool(ctx, "value");
        net.noiilive.hahueuh.EntityMagic.grantSchool(target, school, value);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.magic_acquired_set",
                target.getName(), Component.translatable(school.translationKey), String.valueOf(value)
        ).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return 1;
    }

    private static int runSetGateOutput(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        final int amount = net.noiilive.hahueuh.EntityMagic.setGateOutput(target,
                IntegerArgumentType.getInteger(ctx, "amount"));
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_output_set",
                target.getName(), amount
        ).withStyle(ChatFormatting.GREEN), true);
        return amount;
    }

    private static int runGetGateEfficiency(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        GateStrain.ensureRolled(target);
        int efficiency = target.getData(ModAttachments.PLAYER_GATE_EFFICIENCY.get());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_efficiency_get",
                target.getName(), efficiency
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return efficiency;
    }

    private static int runSetGateEfficiency(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        final int amount = net.noiilive.hahueuh.EntityMagic.setGateEfficiency(target,
                IntegerArgumentType.getInteger(ctx, "amount"));
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_efficiency_set",
                target.getName(), amount
        ).withStyle(ChatFormatting.GREEN), true);
        return amount;
    }

    private static int runGetGateStrain(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int strain = target.getData(ModAttachments.PLAYER_GATE_STRAIN.get());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_strain_get",
                target.getName(), strain
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return strain;
    }

    private static int runSetGateStrain(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        GateStrain.setStrain(target, amount);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.gate_strain_set",
                target.getName(), amount
        ).withStyle(ChatFormatting.GREEN), true);
        return amount;
    }

    private static int runGetAge(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int age = target.getData(ModAttachments.PLAYER_AGE.get());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.age_get",
                target.getName(), age
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return age;
    }

    private static int runSetAge(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        target.setData(ModAttachments.PLAYER_AGE.get(), amount);
        BookOfLifeAging.checkOldAge(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.age_set",
                target.getName(), amount
        ).withStyle(ChatFormatting.GREEN), true);
        return amount;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> buildStatsNode() {
        com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, ?> playerNode =
                Commands.argument("player", EntityArgument.entity()).suggests(CommandTargets.SUGGEST_LOOKED_AT);

        for (PlayerStat stat : PlayerStat.ORDERED) {
            playerNode = playerNode.then(statNode(stat.id, stat));
        }
        playerNode = playerNode.then(statNode("all", null));

        return Commands.literal("stats")
                .requires(source -> source.hasPermission(2))
                .then(playerNode);
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> statNode(
            String id, PlayerStat stat) {
        return Commands.literal(id)
                .then(Commands.literal("get")
                        .executes(ctx -> runGetStat(ctx, stat)))
                .then(Commands.literal("max")
                        .executes(ctx -> runMaxStat(ctx, stat)))
                .then(Commands.literal("set")
                        .then(Commands.literal("max")
                                .executes(ctx -> runSetStatLevel(ctx, stat, true)))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                .executes(ctx -> runSetStatLevel(ctx, stat, false))))
                .then(Commands.literal("proficiency")
                        .then(Commands.literal("get")
                                .executes(ctx -> runGetStatRoll(ctx, stat, true)))
                        .then(Commands.literal("set")
                                .then(Commands.literal("max")
                                        .executes(ctx -> runSetStatRoll(ctx, stat, true, true)))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(ctx -> runSetStatRoll(ctx, stat, true, false)))))
                .then(Commands.literal("capacity")
                        .then(Commands.literal("get")
                                .executes(ctx -> runGetStatRoll(ctx, stat, false)))
                        .then(Commands.literal("set")
                                .then(Commands.literal("max")
                                        .executes(ctx -> runSetStatRoll(ctx, stat, false, true)))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(ctx -> runSetStatRoll(ctx, stat, false, false)))));
    }

    private static int runMaxStat(CommandContext<CommandSourceStack> ctx, PlayerStat stat)
            throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        net.noiilive.hahueuh.EntityStats.ensureRolled(target);
        int last = 0;
        for (PlayerStat each : statsFor(stat)) {
            net.noiilive.hahueuh.EntityStats.setProficiency(target, each, ConfigPlayer.STAT_PROFICIENCY_MAX.getAsInt());
            net.noiilive.hahueuh.EntityStats.setCapacity(target, each, ConfigPlayer.STAT_CAPACITY_MAX.getAsInt());
            net.noiilive.hahueuh.EntityStats.setLevel(target, each,
                    StatBonuses.levelCap(net.noiilive.hahueuh.EntityStats.get(target, each)));
            StatEntry entry = net.noiilive.hahueuh.EntityStats.get(target, each);
            last = entry.level();
            ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.stat_maxed",
                    target.getName(), Component.translatable(each.translationKey),
                    entry.level(), entry.proficiency(), entry.capacity()
            ).withStyle(ChatFormatting.GOLD), true);
        }
        return last;
    }

    private static java.util.List<PlayerStat> statsFor(PlayerStat stat) {
        return stat == null ? java.util.List.of(PlayerStat.ORDERED) : java.util.List.of(stat);
    }

    private static int runGetStat(CommandContext<CommandSourceStack> ctx, PlayerStat stat)
            throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        net.noiilive.hahueuh.EntityStats.ensureRolled(target);
        int perLevel = ConfigPlayer.STAT_PROGRESS_PER_LEVEL.getAsInt();
        int last = 0;
        for (PlayerStat each : statsFor(stat)) {
            StatEntry entry = net.noiilive.hahueuh.EntityStats.get(target, each);
            last = entry.level();
            ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.stat_get",
                    target.getName(), Component.translatable(each.translationKey),
                    entry.level(), StatBonuses.levelCap(entry), entry.progress(), perLevel,
                    entry.proficiency(), entry.capacity()
            ).withStyle(ChatFormatting.AQUA), false);
        }
        return last;
    }

    private static int runSetStatLevel(CommandContext<CommandSourceStack> ctx, PlayerStat stat, boolean max)
            throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        net.noiilive.hahueuh.EntityStats.ensureRolled(target);
        int last = 0;
        for (PlayerStat each : statsFor(stat)) {
            int amount = max
                    ? StatBonuses.levelCap(net.noiilive.hahueuh.EntityStats.get(target, each))
                    : IntegerArgumentType.getInteger(ctx, "amount");
            net.noiilive.hahueuh.EntityStats.setLevel(target, each, amount);
            StatEntry entry = net.noiilive.hahueuh.EntityStats.get(target, each);
            last = entry.level();
            ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.stat_level_set",
                    target.getName(), Component.translatable(each.translationKey),
                    entry.level(), StatBonuses.levelCap(entry)
            ).withStyle(ChatFormatting.GREEN), true);
        }
        return last;
    }

    private static int runGetStatRoll(CommandContext<CommandSourceStack> ctx, PlayerStat stat, boolean proficiency)
            throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        net.noiilive.hahueuh.EntityStats.ensureRolled(target);
        int last = 0;
        for (PlayerStat each : statsFor(stat)) {
            StatEntry entry = net.noiilive.hahueuh.EntityStats.get(target, each);
            int value = proficiency ? entry.proficiency() : entry.capacity();
            last = value;
            ctx.getSource().sendSuccess(() -> Component.translatable(
                    proficiency ? "hahueuh.command.stat_proficiency_get" : "hahueuh.command.stat_capacity_get",
                    target.getName(), Component.translatable(each.translationKey), value
            ).withStyle(ChatFormatting.AQUA), false);
        }
        return last;
    }

    private static int runSetStatRoll(CommandContext<CommandSourceStack> ctx, PlayerStat stat,
                                      boolean proficiency, boolean max) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        net.noiilive.hahueuh.EntityStats.ensureRolled(target);
        int amount = max
                ? (proficiency ? ConfigPlayer.STAT_PROFICIENCY_MAX.getAsInt() : ConfigPlayer.STAT_CAPACITY_MAX.getAsInt())
                : IntegerArgumentType.getInteger(ctx, "amount");
        int last = 0;
        for (PlayerStat each : statsFor(stat)) {
            int value = proficiency
                    ? net.noiilive.hahueuh.EntityStats.setProficiency(target, each, amount)
                    : net.noiilive.hahueuh.EntityStats.setCapacity(target, each, amount);
            StatEntry entry = net.noiilive.hahueuh.EntityStats.get(target, each);
            last = value;
            ctx.getSource().sendSuccess(() -> Component.translatable(
                    proficiency ? "hahueuh.command.stat_proficiency_set" : "hahueuh.command.stat_capacity_set",
                    target.getName(), Component.translatable(each.translationKey), value,
                    entry.level(), StatBonuses.levelCap(entry)
            ).withStyle(ChatFormatting.GREEN), true);
        }
        return last;
    }

    private static int runGetLifespan(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        PlayerLifespan.ensureRolled(target);
        int lifespan = target.getData(ModAttachments.PLAYER_LIFESPAN.get());
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.lifespan_get",
                target.getName(), lifespan
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return lifespan;
    }

    private static int runSetLifespan(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        target.setData(ModAttachments.PLAYER_LIFESPAN.get(), amount);
        BookOfLifeStats.clampToMax(target);
        BookOfLifeStats.setOdToMax(target);
        BookOfLifeAging.checkOldAge(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.lifespan_set",
                target.getName(), amount
        ).withStyle(ChatFormatting.GREEN), true);
        return amount;
    }

    private static int runGetOd(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int od = target.getData(ModAttachments.PLAYER_OD_CURRENT.get());
        int max = BookOfLifeStats.maxOd(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.od_get",
                target.getName(), od, max
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return od;
    }

    private static int runSetOd(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        int max = BookOfLifeStats.maxOd(target);
        int clamped = Math.min(amount, max);
        target.setData(ModAttachments.PLAYER_OD_CURRENT.get(), clamped);
        HahUeuh.CRIPPLED_STATE.checkRecovery(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.od_set",
                target.getName(), clamped, max
        ).withStyle(ChatFormatting.GREEN), true);
        return clamped;
    }

    private static int runSetMana(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        net.minecraft.world.entity.LivingEntity target = CommandTargets.living(ctx, "player");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        int current = net.noiilive.hahueuh.EntityMagic.setMana(target, amount);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.mana_set",
                target.getName(), current, net.noiilive.hahueuh.EntityMagic.maxMana(target)
        ).withStyle(ChatFormatting.GREEN), true);
        return current;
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

    private static int runGetChunkMana(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        int mana = ChunkManaData.available(chunk);
        int cap = ConfigMagic.CHUNK_AMBIENT_MANA_CAP.getAsInt();
        ChunkPos pos = chunk.getPos();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_mana_get",
                pos.x, pos.z, mana, cap
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return mana;
    }

    private static int runSetChunkMana(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        ChunkManaData.set(chunk, amount);
        ChunkPos pos = chunk.getPos();
        int now = ChunkManaData.available(chunk);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_mana_set",
                pos.x, pos.z, now
        ).withStyle(ChatFormatting.GREEN), true);
        return now;
    }

    private static int runGetChunkMiasma(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        int miasma = ChunkMiasmaData.get(chunk);
        int cap = ConfigMagic.MIASMA_CAP.getAsInt();
        ChunkPos pos = chunk.getPos();
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_miasma_get",
                pos.x, pos.z, miasma, cap
        ).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return miasma;
    }

    private static int runSetChunkMiasma(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        LevelChunk chunk = player.serverLevel().getChunkAt(player.blockPosition());
        ChunkMiasmaData.set(chunk, amount);
        ChunkPos pos = chunk.getPos();
        int now = ChunkMiasmaData.get(chunk);
        ctx.getSource().sendSuccess(() -> Component.translatable("hahueuh.command.chunk_miasma_set",
                pos.x, pos.z, now
        ).withStyle(ChatFormatting.GREEN), true);
        return now;
    }
}
