package net.noiilive.hahueuh.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class CommandTargets {

    public static final double LOOK_RANGE = 32.0;

    private static final SimpleCommandExceptionType NOT_LIVING =
            new SimpleCommandExceptionType(Component.translatable("hahueuh.command.target_not_living"));

    private CommandTargets() {}

    public static LivingEntity living(CommandContext<CommandSourceStack> ctx, String name)
            throws CommandSyntaxException {
        Entity entity = EntityArgument.getEntity(ctx, name);
        if (entity instanceof LivingEntity living) return living;
        throw NOT_LIVING.create();
    }

    public static ServerPlayer player(CommandContext<CommandSourceStack> ctx, String name)
            throws CommandSyntaxException {
        return EntityArgument.getPlayer(ctx, name);
    }

    public static LivingEntity lookedAt(CommandSourceStack source) {
        Entity viewer = source.getEntity();
        if (viewer == null) return null;
        Vec3 eye = viewer.getEyePosition();
        Vec3 reach = eye.add(viewer.getLookAngle().scale(LOOK_RANGE));
        AABB box = viewer.getBoundingBox().expandTowards(viewer.getLookAngle().scale(LOOK_RANGE)).inflate(1.0);
        EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                viewer, eye, reach, box, e -> e != viewer && e.isAlive() && e instanceof LivingEntity,
                LOOK_RANGE * LOOK_RANGE);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    public static final SuggestionProvider<CommandSourceStack> SUGGEST_LOOKED_AT = (ctx, builder) -> suggest(ctx, builder);

    private static CompletableFuture<Suggestions> suggest(CommandContext<CommandSourceStack> ctx,
                                                          SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        LivingEntity looked = lookedAt(ctx.getSource());
        if (looked != null) {
            String uuid = looked.getUUID().toString();
            if (uuid.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                builder.suggest(uuid, looked.getName());
            }
        }
        for (String name : ctx.getSource().getOnlinePlayerNames()) {
            if (name.toLowerCase(Locale.ROOT).startsWith(remaining)) builder.suggest(name);
        }
        return builder.buildFuture();
    }
}
