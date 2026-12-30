package com.timetraveler;

import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;

/** Останавливает время во всём мире на 8 секунд, игроки продолжают двигаться. */
public class HeartOfTimeItem extends Item {
    private static int ticksLeft = 0;

    public HeartOfTimeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        MinecraftServer server = level.getServer();
        if (!level.isClientSide && server != null) {
            server.tickRateManager().setFrozen(true);
            ticksLeft = 160;
            player.getCooldowns().addCooldown(this, 1200);
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE,
                    SoundSource.PLAYERS, 1.0F, 0.5F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void serverTick(TickEvent.ServerTickEvent.Post event) {
        if (ticksLeft > 0 && --ticksLeft == 0) {
            event.getServer().tickRateManager().setFrozen(false);
        }
    }
}
