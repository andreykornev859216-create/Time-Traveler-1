package com.timetraveler;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Показывает состояние истории. Присев в прошлом, можно вернуться домой. */
public class StrangeClockItem extends Item {
    public StrangeClockItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (player.isShiftKeyDown() && level.dimension() == TimeTravel.MEDIEVAL) {
                TimeTravel.use(serverPlayer);
            } else {
                HistoryData history = HistoryData.get(serverPlayer.server);
                player.displayClientMessage(Component.translatable(
                        "message.timetraveler.fate_" + history.fate.ordinal(),
                        VillageBuilder.CENTER_X, VillageBuilder.CENTER_Z), false);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
