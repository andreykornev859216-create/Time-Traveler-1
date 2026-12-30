package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Строит одно и то же место в прошлом и в настоящем. */
public final class VillageBuilder {
    public static final int CENTER_X = 200;
    public static final int CENTER_Z = 0;
    public static final int ARRIVAL_X = 176;
    public static final int ARRIVAL_Z = 0;

    public static BlockPos surface(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4); // сначала генерируем чанк
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        // не строим на верхушках деревьев
        while (pos.getY() > level.getMinBuildHeight() + 1
                && (level.getBlockState(pos.below()).is(BlockTags.LOGS)
                || level.getBlockState(pos.below()).is(BlockTags.LEAVES)
                || level.getBlockState(pos.below()).isAir())) {
            pos = pos.below();
        }
        return pos;
    }

    public static void buildPast(ServerLevel level) {
        BlockPos center = surface(level, CENTER_X, CENTER_Z);
        flatten(level, center, 16);
        house(level, center.offset(-10, 0, -10));
        house(level, center.offset(6, 0, -10));
        house(level, center.offset(-10, 0, 6));
        house(level, center.offset(6, 0, 6));
        set(level, center.below(), Blocks.CHISELED_STONE_BRICKS);
        set(level, center, TimeTraveler.VILLAGE_HEART.get());
        for (int i = -1; i <= 1; i += 2) {
            spawn(level, EntityType.VILLAGER, center.offset(i * 3, 0, 0));
            spawn(level, EntityType.VILLAGER, center.offset(0, 0, i * 3));
        }
        castle(level, surface(level, CENTER_X + 40, CENTER_Z));
        // Обратная машина времени в точке прибытия
        BlockPos arrival = surface(level, ARRIVAL_X, ARRIVAL_Z);
        for (int x = -3; x <= 1; x++) {
            for (int z = -2; z <= 2; z++) {
                set(level, arrival.offset(x, -1, z), Blocks.COBBLESTONE); // площадка, если рядом вода
                set(level, arrival.offset(x, 0, z), Blocks.AIR);
                set(level, arrival.offset(x, 1, z), Blocks.AIR);
            }
        }
        level.setBlockAndUpdate(arrival.offset(-2, 0, 0),
                TimeTraveler.TIME_MACHINE.get().defaultBlockState().setValue(TimeMachineBlock.STAGE, 2));
    }

    public static void buildPresent(ServerLevel level, HistoryData.Fate fate) {
        BlockPos center = surface(level, CENTER_X, CENTER_Z);
        flatten(level, center, 16);
        if (fate == HistoryData.Fate.SAVED) {
            kingdom(level, center);
        } else {
            ruins(level, center);
        }
    }

    /** Замок к востоку от деревни, внутри король и боевой рог. */
    private static void castle(ServerLevel level, BlockPos center) {
        flatten(level, center, 12);
        for (int i = -10; i <= 10; i++) {
            for (int y = 0; y < 7; y++) {
                if (Math.abs(i) > 1 || y > 3) {
                    set(level, center.offset(-10, y, i), Blocks.STONE_BRICKS);
                }
                set(level, center.offset(10, y, i), Blocks.STONE_BRICKS);
                set(level, center.offset(i, y, -10), Blocks.STONE_BRICKS);
                set(level, center.offset(i, y, 10), Blocks.STONE_BRICKS);
            }
            if (i % 2 == 0) { // зубцы
                set(level, center.offset(-10, 7, i), Blocks.STONE_BRICKS);
                set(level, center.offset(10, 7, i), Blocks.STONE_BRICKS);
                set(level, center.offset(i, 7, -10), Blocks.STONE_BRICKS);
                set(level, center.offset(i, 7, 10), Blocks.STONE_BRICKS);
            }
        }
        for (int x = -10; x <= 10; x += 20) {
            for (int z = -10; z <= 10; z += 20) {
                for (int y = 0; y < 12; y++) {
                    set(level, center.offset(x, y, z), Blocks.STONE_BRICKS);
                }
                set(level, center.offset(x, 12, z), Blocks.LANTERN);
            }
        }
        set(level, center.offset(7, 0, 0), Blocks.GOLD_BLOCK); // трон
        chest(level, center.offset(7, 0, 3), new ItemStack(TimeTraveler.WAR_HORN.get()));
        var king = EntityType.VILLAGER.spawn(level, center.offset(5, 0, 0), MobSpawnType.EVENT);
        if (king != null) {
            king.setCustomName(net.minecraft.network.chat.Component.translatable("entity.timetraveler.king"));
            king.setPersistenceRequired();
        }
    }

    private static void kingdom(ServerLevel level, BlockPos center) {
        // Крепостные стены с воротами
        for (int i = -15; i <= 15; i++) {
            for (int y = 0; y < 5; y++) {
                if (Math.abs(i) > 2 || y > 3) {
                    set(level, center.offset(-15, y, i), Blocks.STONE_BRICKS);
                }
                set(level, center.offset(15, y, i), Blocks.STONE_BRICKS);
                set(level, center.offset(i, y, -15), Blocks.STONE_BRICKS);
                set(level, center.offset(i, y, 15), Blocks.STONE_BRICKS);
            }
        }
        for (int x = -15; x <= 15; x += 30) {
            for (int z = -15; z <= 15; z += 30) {
                for (int y = 0; y < 9; y++) {
                    set(level, center.offset(x, y, z), Blocks.STONE_BRICKS);
                }
                set(level, center.offset(x, 9, z), Blocks.LANTERN);
            }
        }
        house(level, center.offset(-10, 0, -10));
        house(level, center.offset(6, 0, -10));
        house(level, center.offset(-10, 0, 6));
        house(level, center.offset(6, 0, 6));
        set(level, center, Blocks.GOLD_BLOCK);
        set(level, center.above(), Blocks.LANTERN);
        chest(level, center.offset(2, 0, 0), new ItemStack(Items.DIAMOND, 8), new ItemStack(Items.EMERALD, 16));
        for (int i = -1; i <= 1; i += 2) {
            spawn(level, EntityType.VILLAGER, center.offset(i * 3, 0, 3));
            spawn(level, EntityType.VILLAGER, center.offset(i * 3, 0, -3));
        }
        spawn(level, EntityType.IRON_GOLEM, center.offset(0, 0, 5));
    }

    private static void ruins(ServerLevel level, BlockPos center) {
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                int noise = Math.floorMod(x * 31 + z * 17 + x * z, 11);
                boolean wall = (Math.abs(Math.abs(x) - 8) == 2 && Math.abs(Math.abs(z) - 8) <= 2)
                        || (Math.abs(Math.abs(z) - 8) == 2 && Math.abs(Math.abs(x) - 8) <= 2);
                if (wall) {
                    for (int y = 0; y < noise % 4; y++) {
                        set(level, center.offset(x, y, z), noise > 5 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
                    }
                } else if (noise == 0) {
                    set(level, center.offset(x, -1, z), Blocks.COARSE_DIRT);
                    set(level, center.offset(x, 0, z), Blocks.COBWEB);
                }
            }
        }
        chest(level, center, new ItemStack(Items.IRON_INGOT, 3), new ItemStack(Items.BONE, 5));
    }

    private static void flatten(ServerLevel level, BlockPos center, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -4; y <= -2; y++) {
                    set(level, center.offset(x, y, z), Blocks.DIRT);
                }
                set(level, center.offset(x, -1, z), Blocks.GRASS_BLOCK);
                for (int y = 0; y <= 12; y++) {
                    set(level, center.offset(x, y, z), Blocks.AIR);
                }
            }
        }
    }

    /** Домик 5x5 с дверным проёмом; corner - угол с наименьшими x и z. */
    private static void house(ServerLevel level, BlockPos corner) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                set(level, corner.offset(x, -1, z), Blocks.COBBLESTONE);
                set(level, corner.offset(x, 3, z), Blocks.SPRUCE_PLANKS);
                boolean edge = x == 0 || x == 4 || z == 0 || z == 4;
                boolean door = x == 2 && z == 0;
                for (int y = 0; y < 3; y++) {
                    if (edge && !(door && y < 2)) {
                        set(level, corner.offset(x, y, z), Blocks.OAK_PLANKS);
                    }
                }
            }
        }
        set(level, corner.offset(2, 2, 2), Blocks.GLOWSTONE);
    }

    private static void chest(ServerLevel level, BlockPos pos, ItemStack... items) {
        set(level, pos, Blocks.CHEST);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            for (int i = 0; i < items.length; i++) {
                chest.setItem(i, items[i]);
            }
        }
    }

    private static void spawn(ServerLevel level, EntityType<?> type, BlockPos pos) {
        type.spawn(level, pos, MobSpawnType.EVENT);
    }

    private static void set(ServerLevel level, BlockPos pos, Block block) {
        BlockState state = block.defaultBlockState();
        level.setBlock(pos, state, Block.UPDATE_ALL);
    }
}
