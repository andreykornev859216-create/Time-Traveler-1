package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PrehistoricBuilder {
    /** Поляна прибытия, папоротники, сундук с семенем и два хищника. */
    public static void build(ServerLevel level) {
        BlockPos center = VillageBuilder.surface(level, 0, 0);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                set(level, center.offset(x, -1, z), Blocks.MOSS_BLOCK.defaultBlockState());
                for (int y = 0; y <= 8; y++) {
                    set(level, center.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
                boolean edge = Math.abs(x) >= 3 || Math.abs(z) >= 3;
                if (edge && Math.floorMod(x * 7 + z * 13, 3) == 0) {
                    DoublePlantBlock.placeAt(level, Blocks.LARGE_FERN.defaultBlockState(),
                            center.offset(x, 0, z), Block.UPDATE_ALL);
                }
            }
        }
        set(level, center.offset(-2, 0, 0),
                TimeTraveler.TIME_MACHINE.get().defaultBlockState().setValue(TimeMachineBlock.STAGE, 2));
        BlockPos chestPos = center.offset(2, 0, 0);
        set(level, chestPos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(TimeTraveler.ANCIENT_SEED.get()));
        }
        // Первобытное племя у костра
        BlockPos camp = VillageBuilder.surface(level, 14, 14);
        set(level, camp, Blocks.CAMPFIRE.defaultBlockState());
        for (int i = -1; i <= 1; i += 2) {
            for (BlockPos spot : new BlockPos[]{camp.offset(i * 2, 0, 0), camp.offset(0, 0, i * 2)}) {
                var member = EntityType.VILLAGER.spawn(level, spot, MobSpawnType.EVENT);
                if (member != null) {
                    member.setCustomName(Component.translatable("entity.timetraveler.tribesman"));
                    member.setPersistenceRequired();
                }
            }
        }
        for (int i = -1; i <= 1; i += 2) {
            var rex = TimeTraveler.TYRANNOSAUR.get().spawn(level,
                    VillageBuilder.surface(level, i * 40, i * 24), MobSpawnType.EVENT);
            if (rex != null) {
                rex.setPersistenceRequired();
            }
            var bronto = TimeTraveler.BRONTOSAURUS.get().spawn(level,
                    VillageBuilder.surface(level, i * 18, -i * 18), MobSpawnType.EVENT);
            if (bronto != null) {
                bronto.setPersistenceRequired();
            }
        }
    }

    public static void buildGiantTree(ServerLevel level, int x, int z) {
        BlockPos base = VillageBuilder.surface(level, x, z);
        BlockPos crown = base.above(22);
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -6; dy <= 8; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    if (dx * dx + dy * dy * 2 + dz * dz <= 100) {
                        BlockPos pos = crown.offset(dx, dy, dz);
                        if (level.getBlockState(pos).isAir()) {
                            set(level, pos, leaves);
                        }
                    }
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = -3; dy < 23; dy++) {
                    set(level, base.offset(dx, dy, dz), Blocks.OAK_LOG.defaultBlockState());
                }
            }
        }
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_ALL);
    }
}
