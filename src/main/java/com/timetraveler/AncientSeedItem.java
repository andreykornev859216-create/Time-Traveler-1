package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Посади в доисторической эпохе, и в настоящем там же вырастет древо-гигант. */
public class AncientSeedItem extends Item {
    public AncientSeedItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().above();
        if (level.dimension() != Era.PREHISTORIC.dimension || context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            HistoryData history = HistoryData.get(server.getServer());
            if (history.seedPlanted || !level.getBlockState(pos).isAir()
                    || !Blocks.OAK_SAPLING.defaultBlockState().canSurvive(level, pos)) {
                return InteractionResult.FAIL;
            }
            level.setBlockAndUpdate(pos, Blocks.OAK_SAPLING.defaultBlockState());
            history.seedPlanted = true;
            history.treeX = pos.getX();
            history.treeZ = pos.getZ();
            history.setDirty();
            context.getItemInHand().shrink(1);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                        Component.translatable("message.timetraveler.planted"), false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
