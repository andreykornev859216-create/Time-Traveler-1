package com.timetraveler;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** Эпохи прошлого, в которые можно отправиться. */
public enum Era {
    PREHISTORIC("prehistoric"),
    MEDIEVAL("medieval"),
    MODERN("modern"),
    FUTURE("future");

    public final String id;
    public final ResourceKey<Level> dimension;

    Era(String id) {
        this.id = id;
        this.dimension = ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(TimeTraveler.MODID, id));
    }

    public static boolean isPast(ResourceKey<Level> dimension) {
        for (Era era : values()) {
            if (era.dimension == dimension) {
                return true;
            }
        }
        return false;
    }
}
