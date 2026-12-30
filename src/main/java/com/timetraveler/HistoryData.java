package com.timetraveler;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Память мира о том, что игроки сделали в прошлом. */
public class HistoryData extends SavedData {
    public enum Fate { UNTOUCHED, RAID, SAVED, DESTROYED }

    public Fate fate = Fate.UNTOUCHED;
    public boolean pastBuilt = false;
    /** Был ли уже перестроен участок в настоящем. */
    public boolean presentBuilt = false;

    /** Доисторическая эпоха. */
    public boolean prehistoricBuilt = false;
    public boolean seedPlanted = false;
    public boolean treeBuilt = false;
    public int treeX = 0;
    public int treeZ = 0;

    public boolean modernBuilt = false;
    public boolean futureBuilt = false;

    public static HistoryData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(HistoryData::new, HistoryData::load, null),
                "timetraveler_history");
    }

    private static HistoryData load(CompoundTag tag, HolderLookup.Provider provider) {
        HistoryData data = new HistoryData();
        int index = tag.getInt("fate");
        data.fate = index >= 0 && index < Fate.values().length ? Fate.values()[index] : Fate.UNTOUCHED;
        data.pastBuilt = tag.getBoolean("pastBuilt");
        data.presentBuilt = tag.getBoolean("presentBuilt");
        data.prehistoricBuilt = tag.getBoolean("prehistoricBuilt");
        data.seedPlanted = tag.getBoolean("seedPlanted");
        data.treeBuilt = tag.getBoolean("treeBuilt");
        data.treeX = tag.getInt("treeX");
        data.treeZ = tag.getInt("treeZ");
        data.modernBuilt = tag.getBoolean("modernBuilt");
        data.futureBuilt = tag.getBoolean("futureBuilt");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putInt("fate", fate.ordinal());
        tag.putBoolean("pastBuilt", pastBuilt);
        tag.putBoolean("presentBuilt", presentBuilt);
        tag.putBoolean("prehistoricBuilt", prehistoricBuilt);
        tag.putBoolean("seedPlanted", seedPlanted);
        tag.putBoolean("treeBuilt", treeBuilt);
        tag.putInt("treeX", treeX);
        tag.putInt("treeZ", treeZ);
        tag.putBoolean("modernBuilt", modernBuilt);
        tag.putBoolean("futureBuilt", futureBuilt);
        return tag;
    }
}
