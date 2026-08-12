package net.noiilive.hahueuh;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public enum PuckSiphon {
    PLAYER("player"),
    NONE("none"),
    ENVIRONMENT("environment");

    public final String id;
    public final String translationKey;

    PuckSiphon(String id) {
        this.id = id;
        this.translationKey = "hahueuh.message.puck_siphon." + id;
    }

    public PuckSiphon next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public static PuckSiphon byId(String id) {
        for (PuckSiphon mode : values()) {
            if (mode.id.equalsIgnoreCase(id)) return mode;
        }
        return PLAYER;
    }

    public static PuckSiphon of(Player player) {
        ItemStack anchor = PuckAnchor.findAnchor(player);
        return anchor == null ? PLAYER : SpiritAnchor.readSiphon(anchor);
    }

    public static PuckSiphon cycle(ServerPlayer player) {
        ItemStack anchor = PuckAnchor.findAnchor(player);
        if (anchor == null) return null;
        PuckSiphon mode = SpiritAnchor.readSiphon(anchor).next();
        SpiritAnchor.writeSiphon(anchor, mode);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(mode.translationKey)
                .withStyle(mode == NONE ? net.minecraft.ChatFormatting.GRAY : net.minecraft.ChatFormatting.AQUA), true);
        return mode;
    }

    public static void tick(ServerPlayer player, ItemStack anchor, SpiritAnchorData data) {
        PuckSiphon mode = SpiritAnchor.readSiphon(anchor);
        if (mode == NONE) return;

        int ceiling = data.overchargeCeiling();
        int have = Math.min(data.mana(), ceiling);
        if (have >= ceiling) return;

        double perSecond = data.capacity() * ConfigMagic.MANA_CHARGE_PERCENT_PER_SECOND.get() / 100.0;
        if (mode == PLAYER) {
            perSecond *= ConfigSpirit.SPIRIT_SIPHON_PERCENT.get() / 100.0;
            int gain = (int) Math.max(1, Math.round(perSecond));
            net.noiilive.hahueuh.capability.PlayerData owned =
                    net.noiilive.hahueuh.capability.PlayerData.get(player);
            int available = owned.getManaCurrent();
            gain = Math.min(gain, Math.min(available, ceiling - have));
            if (gain <= 0) return;
            owned.setManaCurrent(available - gain);
            net.noiilive.hahueuh.capability.PlayerDataEvents.sync(player);
            SpiritAnchor.write(anchor, data.withMana(have + gain));
            return;
        }

        perSecond *= ConfigSpirit.PUCK_ENVIRONMENT_SIPHON_PERCENT.get() / 100.0;
        int gain = (int) Math.max(1, Math.round(perSecond));
        gain = Math.min(gain, ceiling - have);
        if (gain <= 0) return;

        net.minecraft.world.entity.Entity focus = PuckAnchor.findSummoned(player);
        if (focus == null) focus = player;
        if (!(focus.level() instanceof ServerLevel level)) return;
        BlockPos centre = focus.blockPosition();
        if (level.getBiome(centre).value().getBaseTemperature() <= 0.15f) return;

        SpiritAnchor.write(anchor, data.withMana(have + gain));
        freeze(level, centre);
    }

    private static void freeze(ServerLevel level, BlockPos centre) {
        int radius = ConfigSpirit.PUCK_FREEZE_RADIUS.get();
        if (radius <= 0) return;
        boolean destructive = level.getGameRules().getBoolean(ModGameRules.REZERO_BLOCK_DESTRUCTION);
        int attempts = ConfigSpirit.PUCK_FREEZE_ATTEMPTS.get();

        for (int i = 0; i < attempts; i++) {
            BlockPos pos = centre.offset(
                    level.random.nextInt(radius * 2 + 1) - radius,
                    level.random.nextInt(radius * 2 + 1) - radius,
                    level.random.nextInt(radius * 2 + 1) - radius);
            if (freezeAt(level, pos, destructive)) {
                level.sendParticles(ParticleTypes.SNOWFLAKE,
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        4, 0.3, 0.3, 0.3, 0.01);
            }
        }
    }

    private static boolean freezeAt(ServerLevel level, BlockPos pos, boolean destructive) {
        BlockState state = level.getBlockState(pos);

        if (state.getFluidState().getType() == Fluids.WATER && state.getFluidState().isSource()) {
            level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
            return true;
        }
        if (state.isAir() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(),
                net.minecraft.core.Direction.UP)) {
            if (level.random.nextInt(3) == 0) {
                level.setBlockAndUpdate(pos, Blocks.SNOW.defaultBlockState());
                return true;
            }
            return false;
        }
        if (!destructive || state.isAir()) return false;
        if (!matchesFreezable(state)) return false;
        level.setBlockAndUpdate(pos, iceVariant(level));
        return true;
    }

    private static BlockState iceVariant(ServerLevel level) {
        return switch (level.random.nextInt(3)) {
            case 0 -> Blocks.SNOW_BLOCK.defaultBlockState();
            case 1 -> Blocks.PACKED_ICE.defaultBlockState();
            default -> Blocks.BLUE_ICE.defaultBlockState();
        };
    }

    private static boolean matchesFreezable(BlockState state) {
        for (String listed : ConfigSpirit.PUCK_FREEZABLE_BLOCKS.get()) {
            ResourceLocation id = ResourceLocation.tryParse(listed);
            if (id == null) continue;
            if (state.is(TagKey.create(Registries.BLOCK, id))) return true;
            if (blockOf(id) == state.getBlock()) return true;
        }
        return false;
    }

    private static Block blockOf(ResourceLocation id) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(id);
    }
}
