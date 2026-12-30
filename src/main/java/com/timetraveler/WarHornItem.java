package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Начинает сражение за королевство: рыцари против захватчиков. */
public class WarHornItem extends Item {
    public WarHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.dimension() != Era.MEDIEVAL.dimension) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server) {
            BlockPos base = player.blockPosition();
            for (int i = -4; i <= 4; i += 2) {
                EntityType.IRON_GOLEM.spawn(server, VillageBuilder.surface(server,
                        base.getX() + i, base.getZ() + 4), MobSpawnType.EVENT);
            }
            for (int i = -7; i <= 7; i += 2) {
                var enemy = EntityType.VINDICATOR.spawn(server, VillageBuilder.surface(server,
                        base.getX() + i, base.getZ() + 20), MobSpawnType.EVENT);
                if (enemy != null) {
                    enemy.setTarget(player);
                }
            }
            player.getCooldowns().addCooldown(this, 2400);
            level.playSound(null, base, SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 8.0F, 1.0F);
            player.displayClientMessage(Component.translatable("message.timetraveler.battle"), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
