package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** 0 - каркас, 1 - установлено ядро, 2 - установлен реактор, машина работает. */
public class TimeMachineBlock extends Block {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 2);

    public TimeMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        int stage = state.getValue(STAGE);
        Item needed = stage == 0 ? TimeTraveler.TIME_CORE.get()
                : stage == 1 ? TimeTraveler.TEMPORAL_REACTOR.get() : null;
        if (needed == null || !stack.is(needed)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(STAGE, stage + 1));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            int stage = state.getValue(STAGE);
            if (stage == 2) {
                TimeTravel.use(serverPlayer);
            } else {
                player.displayClientMessage(Component.translatable("message.timetraveler.need_" + stage), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
