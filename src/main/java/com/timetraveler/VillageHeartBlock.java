package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Сердце деревни: защити его или разбей. */
public class VillageHeartBlock extends Block {
    private static final String RAIDER_TAG = "timetraveler_raider";

    public VillageHeartBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.dimension() == Era.MEDIEVAL.dimension) {
            HistoryData history = HistoryData.get(server.getServer());
            switch (history.fate) {
                case UNTOUCHED -> startRaid(server, pos, player, history);
                case RAID -> checkRaid(server, pos, player, history);
                case SAVED -> say(player, "message.timetraveler.already_saved");
                case DESTROYED -> say(player, "message.timetraveler.already_destroyed");
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void startRaid(ServerLevel level, BlockPos pos, Player player, HistoryData history) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            say(player, "message.timetraveler.peaceful");
            return;
        }
        for (int i = 0; i < 5; i++) {
            BlockPos spawnAt = VillageBuilder.surface(level, pos.getX() - 13 + i * 2, pos.getZ());
            var raider = EntityType.PILLAGER.spawn(level, spawnAt, MobSpawnType.EVENT);
            if (raider != null) {
                raider.addTag(RAIDER_TAG);
                raider.setPersistenceRequired();
            }
        }
        history.fate = HistoryData.Fate.RAID;
        history.setDirty();
        say(player, "message.timetraveler.raid_started");
    }

    private void checkRaid(ServerLevel level, BlockPos pos, Player player, HistoryData history) {
        int alive = level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(96),
                mob -> mob.isAlive() && mob.getTags().contains(RAIDER_TAG)).size();
        if (alive > 0) {
            player.displayClientMessage(Component.translatable("message.timetraveler.raiders_left", alive), false);
            return;
        }
        history.fate = HistoryData.Fate.SAVED;
        history.setDirty();
        say(player, "message.timetraveler.saved");
        reward(level, pos);
    }

    /** После победы приходят король с рыцарями и дарят меч. */
    private void reward(ServerLevel level, BlockPos pos) {
        var king = EntityType.VILLAGER.spawn(level, pos.offset(2, 0, 2), MobSpawnType.EVENT);
        if (king != null) {
            king.setCustomName(Component.translatable("entity.timetraveler.king"));
            king.setPersistenceRequired();
        }
        for (int i = -1; i <= 1; i += 2) {
            var knight = EntityType.IRON_GOLEM.spawn(level, pos.offset(i * 3, 0, 2), MobSpawnType.EVENT);
            if (knight != null) {
                knight.setCustomName(Component.translatable("entity.timetraveler.knight"));
            }
        }
        level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5,
                new ItemStack(TimeTraveler.KNIGHT_SWORD.get())));
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && level.dimension() == Era.MEDIEVAL.dimension) {
            HistoryData history = HistoryData.get(server.getServer());
            if (history.fate != HistoryData.Fate.SAVED) {
                history.fate = HistoryData.Fate.DESTROYED;
                history.setDirty();
                say(player, "message.timetraveler.destroyed");
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable(key), false);
    }
}
