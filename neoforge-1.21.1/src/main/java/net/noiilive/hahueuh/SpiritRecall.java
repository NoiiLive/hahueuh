package net.noiilive.hahueuh;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SpiritRecall {

    private static final String FILE = "hahueuh_spirit_locations";
    private static final TicketType<ChunkPos> RECALL_TICKET =
            TicketType.create("hahueuh_spirit_recall", Comparator.comparingLong(ChunkPos::toLong), 200);
    private static final int TICKET_RADIUS = 2;
    private static final int PENDING_TIMEOUT_TICKS = 100;
    private static final int AUTO_RECALL_INTERVAL_TICKS = 100;
    private static final int NOTE_INTERVAL_TICKS = 40;
    private static final double RECALL_DISTANCE_SQR = 144.0;

    private static final List<Pending> PENDING = new ArrayList<>();

    private SpiritRecall() {}

    private static final class Pending {
        final UUID spiritUuid;
        final UUID ownerUuid;
        final ResourceKey<Level> dimension;
        final ChunkPos chunk;
        final boolean force;
        int ticksRemaining = PENDING_TIMEOUT_TICKS;

        Pending(UUID spiritUuid, UUID ownerUuid, ResourceKey<Level> dimension, ChunkPos chunk, boolean force) {
            this.spiritUuid = spiritUuid;
            this.ownerUuid = ownerUuid;
            this.dimension = dimension;
            this.chunk = chunk;
            this.force = force;
        }
    }

    public record Entry(UUID spiritUuid, ResourceKey<Level> dimension, double x, double y, double z, boolean sitting) {}

    public static class Locations extends SavedData {

        private final Map<UUID, Map<UUID, Entry>> byOwner = new HashMap<>();

        public static Locations get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(
                    new SavedData.Factory<>(Locations::new, Locations::load), FILE);
        }

        public static Locations load(CompoundTag tag, HolderLookup.Provider registries) {
            Locations data = new Locations();
            ListTag list = tag.getList("Spirits", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                if (!entry.hasUUID("Owner") || !entry.hasUUID("Spirit")) continue;
                ResourceLocation dim = ResourceLocation.tryParse(entry.getString("Dimension"));
                if (dim == null) continue;
                UUID owner = entry.getUUID("Owner");
                data.byOwner.computeIfAbsent(owner, k -> new HashMap<>()).put(entry.getUUID("Spirit"),
                        new Entry(entry.getUUID("Spirit"), ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dim),
                                entry.getDouble("X"), entry.getDouble("Y"), entry.getDouble("Z"),
                                entry.getBoolean("Sitting")));
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            byOwner.forEach((owner, spirits) -> spirits.values().forEach(entry -> {
                CompoundTag entryTag = new CompoundTag();
                entryTag.putUUID("Owner", owner);
                entryTag.putUUID("Spirit", entry.spiritUuid());
                entryTag.putString("Dimension", entry.dimension().location().toString());
                entryTag.putDouble("X", entry.x());
                entryTag.putDouble("Y", entry.y());
                entryTag.putDouble("Z", entry.z());
                entryTag.putBoolean("Sitting", entry.sitting());
                list.add(entryTag);
            }));
            tag.put("Spirits", list);
            return tag;
        }

        List<Entry> entriesFor(UUID owner) {
            Map<UUID, Entry> spirits = byOwner.get(owner);
            return spirits == null ? List.of() : List.copyOf(spirits.values());
        }

        void put(UUID owner, Entry entry) {
            byOwner.computeIfAbsent(owner, k -> new HashMap<>()).put(entry.spiritUuid(), entry);
            setDirty();
        }

        void remove(UUID owner, UUID spirit) {
            Map<UUID, Entry> spirits = byOwner.get(owner);
            if (spirits == null || spirits.remove(spirit) == null) return;
            if (spirits.isEmpty()) byOwner.remove(owner);
            setDirty();
        }
    }

    public static void note(TamableAnimal spirit) {
        if (spirit.level().isClientSide || !spirit.isAlive()) return;
        UUID owner = spirit.getOwnerUUID();
        MinecraftServer server = spirit.level().getServer();
        if (owner == null || server == null) return;
        Locations.get(server).put(owner, new Entry(spirit.getUUID(), spirit.level().dimension(),
                spirit.getX(), spirit.getY(), spirit.getZ(), spirit.isOrderedToSit()));
    }

    public static void noteEvery(TamableAnimal spirit) {
        if (spirit.tickCount % NOTE_INTERVAL_TICKS == 0) note(spirit);
    }

    public static void forget(TamableAnimal spirit) {
        UUID owner = spirit.getOwnerUUID();
        MinecraftServer server = spirit.level().getServer();
        if (owner == null || server == null) return;
        Locations.get(server).remove(owner, spirit.getUUID());
    }

    public static int recall(ServerPlayer owner, boolean force) {
        MinecraftServer server = owner.getServer();
        if (server == null) return 0;
        Locations data = Locations.get(server);
        int moved = 0;
        for (Entry entry : data.entriesFor(owner.getUUID())) {
            if (!force && entry.sitting()) continue;
            Entity loaded = findLoaded(server, entry.spiritUuid());
            if (loaded instanceof TamableAnimal spirit) {
                if (!force && spirit.isOrderedToSit()) continue;
                if (teleportToOwner(spirit, owner, force)) moved++;
                continue;
            }
            if (loaded != null) continue;
            if (hasPending(entry.spiritUuid())) continue;
            ServerLevel level = server.getLevel(entry.dimension());
            if (level == null) continue;
            ChunkPos chunk = new ChunkPos(SectionPos.blockToSectionCoord(Mth.floor(entry.x())),
                    SectionPos.blockToSectionCoord(Mth.floor(entry.z())));
            level.getChunkSource().addRegionTicket(RECALL_TICKET, chunk, TICKET_RADIUS, chunk, true);
            PENDING.add(new Pending(entry.spiritUuid(), owner.getUUID(), entry.dimension(), chunk, force));
            moved++;
        }
        return moved;
    }

    public static void tick(MinecraftServer server) {
        if (!PENDING.isEmpty()) {
            Iterator<Pending> it = PENDING.iterator();
            while (it.hasNext()) {
                Pending pending = it.next();
                ServerPlayer owner = server.getPlayerList().getPlayer(pending.ownerUuid);
                Entity found = findLoaded(server, pending.spiritUuid);
                if (found instanceof TamableAnimal spirit && owner != null) {
                    try {
                        teleportToOwner(spirit, owner, pending.force);
                    } catch (Exception e) {
                        HahUeuh.LOGGER.warn("Failed to recall spirit {} to {}", pending.spiritUuid,
                                owner.getGameProfile().getName(), e);
                    }
                    releaseTicket(server, pending);
                    it.remove();
                } else if (--pending.ticksRemaining <= 0) {
                    releaseTicket(server, pending);
                    Locations.get(server).remove(pending.ownerUuid, pending.spiritUuid);
                    it.remove();
                }
            }
        }

        if (server.getTickCount() % AUTO_RECALL_INTERVAL_TICKS != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            try {
                recall(player, false);
            } catch (Exception e) {
                HahUeuh.LOGGER.warn("Failed automatic spirit recall for {}",
                        player.getGameProfile().getName(), e);
            }
        }
    }

    public static void onServerStopping() {
        PENDING.clear();
    }

    private static boolean hasPending(UUID spiritUuid) {
        for (Pending pending : PENDING) {
            if (pending.spiritUuid.equals(spiritUuid)) return true;
        }
        return false;
    }

    private static void releaseTicket(MinecraftServer server, Pending pending) {
        ServerLevel level = server.getLevel(pending.dimension);
        if (level == null) return;
        level.getChunkSource().removeRegionTicket(RECALL_TICKET, pending.chunk, TICKET_RADIUS, pending.chunk, true);
    }

    private static Entity findLoaded(MinecraftServer server, UUID uuid) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity found = level.getEntity(uuid);
            if (found != null) return found;
        }
        return null;
    }

    public static boolean teleportToOwner(TamableAnimal spirit, ServerPlayer owner, boolean force) {
        if (force && spirit.isOrderedToSit()) {
            spirit.setOrderedToSit(false);
            spirit.setInSittingPose(false);
        }
        ServerLevel target = owner.serverLevel();
        boolean sameLevel = spirit.level() == target;
        if (sameLevel && spirit.distanceToSqr(owner) < RECALL_DISTANCE_SQR) return false;

        for (int attempt = 0; attempt < 10; attempt++) {
            int x = (int) owner.getX() + spirit.getRandom().nextInt(7) - 3;
            int y = (int) owner.getY() + spirit.getRandom().nextInt(3) - 1;
            int z = (int) owner.getZ() + spirit.getRandom().nextInt(7) - 3;
            BlockPos pos = new BlockPos(x, y, z);
            if (!target.getBlockState(pos.below()).isSolidRender(target, pos.below())) continue;
            if (!target.noCollision(spirit, spirit.getBoundingBox()
                    .move(x + 0.5 - spirit.getX(), y - spirit.getY(), z + 0.5 - spirit.getZ()))) continue;
            if (!spirit.teleportTo(target, x + 0.5, y, z + 0.5, Set.of(), spirit.getYRot(), spirit.getXRot())) {
                return false;
            }
            if (sameLevel) {
                spirit.getNavigation().stop();
                note(spirit);
            } else {
                Entity moved = target.getEntity(spirit.getUUID());
                if (moved instanceof TamableAnimal arrived) {
                    arrived.getNavigation().stop();
                    note(arrived);
                }
            }
            return true;
        }
        return false;
    }
}
