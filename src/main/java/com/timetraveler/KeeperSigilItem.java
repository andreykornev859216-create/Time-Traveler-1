package com.timetraveler;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Призывает Хранителя времени. */
public class KeeperSigilItem extends Item {
    public KeeperSigilItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            if (level.getDifficulty() == Difficulty.PEACEFUL) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(
                            Component.translatable("message.timetraveler.peaceful"), false);
                }
                return InteractionResult.FAIL;
            }
            var keeper = TimeTraveler.TIME_KEEPER.get()
                    .spawn(level, context.getClickedPos().above(), MobSpawnType.MOB_SUMMONED);
            if (keeper == null) {
                return InteractionResult.FAIL;
            }
            keeper.setPersistenceRequired();
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
