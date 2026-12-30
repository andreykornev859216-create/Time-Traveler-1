package com.timetraveler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public final class TimeTravel {
    public static final ResourceKey<Level> MEDIEVAL = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(TimeTraveler.MODID, "medieval"));

    private static final String ORIGIN = "timetraveler_origin";

    public static void use(ServerPlayer player) {
        if (player.level().dimension() == MEDIEVAL) {
            goHome(player);
        } else if (player.level().dimension() == Level.OVERWORLD) {
            goToPast(player);
        } else {
            player.displayClientMessage(Component.translatable("message.timetraveler.wrong_world"), false);
        }
    }

    private static void goToPast(ServerPlayer player) {
        ServerLevel past = player.server.getLevel(MEDIEVAL);
        if (past == null) {
            player.displayClientMessage(Component.translatable("message.timetraveler.no_dimension"), false);
            return;
        }
        CompoundTag origin = new CompoundTag();
        origin.putInt("x", player.blockPosition().getX());
        origin.putInt("y", player.blockPosition().getY());
        origin.putInt("z", player.blockPosition().getZ());
        player.getPersistentData().put(ORIGIN, origin);

        HistoryData history = HistoryData.get(player.server);
        if (!history.pastBuilt) {
            VillageBuilder.buildPast(past);
            history.pastBuilt = true;
            history.setDirty();
        }
        BlockPos arrival = VillageBuilder.surface(past, VillageBuilder.ARRIVAL_X, VillageBuilder.ARRIVAL_Z);
        teleport(player, past, arrival);
        player.displayClientMessage(Component.translatable("message.timetraveler.arrived_past"), false);
    }

    private static void goHome(ServerPlayer player) {
        ServerLevel home = player.server.overworld();
        BlockPos target;
        if (player.getPersistentData().contains(ORIGIN)) {
            CompoundTag origin = player.getPersistentData().getCompound(ORIGIN);
            target = new BlockPos(origin.getInt("x"), origin.getInt("y"), origin.getInt("z"));
        } else {
            target = home.getSharedSpawnPos();
        }

        HistoryData history = HistoryData.get(player.server);
        boolean decided = history.fate == HistoryData.Fate.SAVED || history.fate == HistoryData.Fate.DESTROYED;
        if (decided && !history.presentBuilt) {
            VillageBuilder.buildPresent(home, history.fate);
            history.presentBuilt = true;
            history.setDirty();
        }
        teleport(player, home, target);
        player.displayClientMessage(Component.translatable(
                decided ? "message.timetraveler.history_changed" : "message.timetraveler.arrived_home",
                VillageBuilder.CENTER_X, VillageBuilder.CENTER_Z), false);
    }

    private static void teleport(ServerPlayer player, ServerLevel level, BlockPos pos) {
        player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), player.getXRot());
        level.playSound(null, pos, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.4F, 1.4F);
    }
}
