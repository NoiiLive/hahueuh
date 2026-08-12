package net.noiilive.hahueuh;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;


public class SwordSaintState extends SavedData {

    private static final String FILE = "hahueuh_sword_saint";
    private static final String ISSUED_KEY = "SwordIssued";

    private boolean swordIssued;

    public static SwordSaintState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(SwordSaintState::new, SwordSaintState::load), FILE);
    }

    public static SwordSaintState load(CompoundTag tag, HolderLookup.Provider registries) {
        SwordSaintState data = new SwordSaintState();
        data.swordIssued = tag.getBoolean(ISSUED_KEY);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean(ISSUED_KEY, swordIssued);
        return tag;
    }

    public boolean swordIssued() {
        return swordIssued;
    }

    public void markSwordIssued() {
        if (swordIssued) return;
        swordIssued = true;
        setDirty();
    }

}
