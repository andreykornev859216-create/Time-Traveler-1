package com.timetraveler;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.level.Level;

/** Мирный травоядный динозавр. */
public class BrontosaurusEntity extends Cow {
    public BrontosaurusEntity(EntityType<? extends BrontosaurusEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public Cow getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }
}
