package com.timetraveler;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.level.Level;

public class TyrannosaurEntity extends Ravager {
    public TyrannosaurEntity(EntityType<? extends TyrannosaurEntity> type, Level level) {
        super(type, level);
    }
}
