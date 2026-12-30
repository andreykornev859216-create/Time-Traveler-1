package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Небольшой город: современный или футуристический. */
public final class CityBuilder {
    public static void build(ServerLevel level, boolean future) {
        BlockPos center = VillageBuilder.surface(level, 0, 0);
        Block road = future ? Blocks.SMOOTH_QUARTZ : Blocks.GRAY_CONCRETE;
        for (int x = -24; x <= 24; x++) {
            for (int z = -24; z <= 24; z++) {
                set(level, center.offset(x, -2, z), Blocks.STONE);
                boolean line = x == 0 || z == 0;
                set(level, center.offset(x, -1, z),
                        line ? (future ? Blocks.SEA_LANTERN : Blocks.YELLOW_CONCRETE) : road);
                for (int y = 0; y <= 32; y++) {
                    set(level, center.offset(x, y, z), Blocks.AIR);
                }
            }
        }
        Block wall = future ? Blocks.QUARTZ_BLOCK : Blocks.BRICKS;
        Block glass = future ? Blocks.CYAN_STAINED_GLASS : Blocks.GLASS;
        int height = future ? 28 : 14;
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                tower(level, center.offset(sx * 14, 0, sz * 14), wall, glass, height);
            }
        }
        level.setBlockAndUpdate(center.offset(-3, 0, 0),
                TimeTraveler.TIME_MACHINE.get().defaultBlockState().setValue(TimeMachineBlock.STAGE, 2));

        for (int i = 0; i < 4; i++) {
            BlockPos pos = center.offset(i < 2 ? 6 : -6, 0, i % 2 == 0 ? 6 : -6);
            if (future) {
                var robot = EntityType.IRON_GOLEM.spawn(level, pos, MobSpawnType.EVENT);
                if (robot != null) {
                    robot.setCustomName(Component.translatable("entity.timetraveler.robot"));
                }
            } else {
                EntityType.VILLAGER.spawn(level, pos, MobSpawnType.EVENT);
            }
        }
        var vehicle = future ? TimeTraveler.FLYING_CAR.get() : TimeTraveler.CAR.get();
        for (int i = 1; i <= 3; i++) {
            vehicle.spawn(level, center.offset(i * 4, 0, 3), MobSpawnType.EVENT);
        }
        if (future) {
            BlockPos chestPos = center.offset(3, 0, 0);
            set(level, chestPos, Blocks.CHEST);
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                chest.setItem(0, new ItemStack(TimeTraveler.LASER_GUN.get()));
            }
        }
    }

    /** Башня 9x9 с этажами через каждые 5 блоков и входом со стороны дороги. */
    private static void tower(ServerLevel level, BlockPos middle, Block wall, Block glass, int height) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                boolean edge = Math.abs(x) == 4 || Math.abs(z) == 4;
                boolean corner = Math.abs(x) == 4 && Math.abs(z) == 4;
                for (int y = 0; y <= height; y++) {
                    boolean floor = y % 5 == 4 || y == height;
                    boolean door = x == 0 && Math.abs(z) == 4 && y < 3;
                    if (door) {
                        continue;
                    }
                    if (floor) {
                        set(level, middle.offset(x, y, z), x == 0 && z == 0 ? Blocks.SEA_LANTERN : wall);
                    } else if (edge) {
                        set(level, middle.offset(x, y, z), corner || y % 5 == 0 ? wall : glass);
                    }
                }
            }
        }
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_ALL);
    }
}
