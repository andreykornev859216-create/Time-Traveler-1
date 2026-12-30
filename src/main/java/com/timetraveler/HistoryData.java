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
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putInt("fate", fate.ordinal());
        tag.putBoolean("pastBuilt", pastBuilt);
        tag.putBoolean("presentBuilt", presentBuilt);
        return tag;
    }
}
