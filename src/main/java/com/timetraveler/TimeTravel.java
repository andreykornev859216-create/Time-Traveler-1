package com.timetraveler;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public final class TimeTravel {
    private static final String ORIGIN = "timetraveler_origin";
    private static final String LAST_ERA = "timetraveler_last_era";

    /** Из настоящего открывает меню эпох, из прошлого возвращает домой. */
    public static void use(ServerPlayer player) {
        if (Era.isPast(player.level().dimension())) {
            goHome(player);
        } else if (player.level().dimension() == Level.OVERWORLD) {
            openMenu(player);
        } else {
            say(player, "message.timetraveler.wrong_world");
        }
    }

    private static void openMenu(ServerPlayer player) {
        say(player, "message.timetraveler.menu");
        String last = player.getPersistentData().getString(LAST_ERA);
        for (Era era : Era.values()) {
            String command = "/timetraveler go " + era.id;
            Component line = Component.literal("  [ ")
                    .append(Component.translatable("era.timetraveler." + era.id))
                    .append(era.id.equals(last) ? " ★ ]" : " ]")
                    .withStyle(style -> style.withColor(ChatFormatting.AQUA)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
            player.displayClientMessage(line, false);
        }
    }

    /** Вызывается командой из меню: рядом должна стоять работающая машина. */
    public static void goToPast(ServerPlayer player, Era era) {
        if (player.level().dimension() != Level.OVERWORLD || !machineNearby(player)) {
            say(player, "message.timetraveler.no_machine");
            return;
        }
        ServerLevel past = player.server.getLevel(era.dimension);
        if (past == null) {
            say(player, "message.timetraveler.no_dimension");
            return;
        }
        CompoundTag origin = new CompoundTag();
        origin.putInt("x", player.blockPosition().getX());
        origin.putInt("y", player.blockPosition().getY());
        origin.putInt("z", player.blockPosition().getZ());
        player.getPersistentData().put(ORIGIN, origin);
        player.getPersistentData().putString(LAST_ERA, era.id);

        HistoryData history = HistoryData.get(player.server);
        BlockPos arrival;
        if (era == Era.MEDIEVAL) {
            if (!history.pastBuilt) {
                VillageBuilder.buildPast(past);
                history.pastBuilt = true;
                history.setDirty();
            }
            arrival = VillageBuilder.surface(past, VillageBuilder.ARRIVAL_X, VillageBuilder.ARRIVAL_Z);
        } else if (era == Era.MODERN || era == Era.FUTURE) {
            boolean future = era == Era.FUTURE;
            if (!(future ? history.futureBuilt : history.modernBuilt)) {
                CityBuilder.build(past, future);
                if (future) {
                    history.futureBuilt = true;
                } else {
                    history.modernBuilt = true;
                }
                history.setDirty();
            }
            arrival = VillageBuilder.surface(past, 0, 0);
        } else {
            if (!history.prehistoricBuilt) {
                PrehistoricBuilder.build(past);
                history.prehistoricBuilt = true;
                history.setDirty();
            }
            arrival = VillageBuilder.surface(past, 0, 0);
        }
        teleport(player, past, arrival);
        say(player, "message.timetraveler.arrived_" + era.id);
    }

    private static boolean machineNearby(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -3, -6), center.offset(6, 3, 6))) {
            var state = player.level().getBlockState(pos);
            if (state.is(TimeTraveler.TIME_MACHINE.get()) && state.getValue(TimeMachineBlock.STAGE) == 2) {
                return true;
            }
        }
        return false;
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
        applyHistory(player, home);
        teleport(player, home, target);
        say(player, "message.timetraveler.arrived_home");
    }

    /** Переносит последствия прошлого в настоящее. */
    private static void applyHistory(ServerPlayer player, ServerLevel home) {
        HistoryData history = HistoryData.get(player.server);
        boolean decided = history.fate == HistoryData.Fate.SAVED || history.fate == HistoryData.Fate.DESTROYED;
        if (decided && !history.presentBuilt) {
            VillageBuilder.buildPresent(home, history.fate);
            changeBiome(home, VillageBuilder.CENTER_X, VillageBuilder.CENTER_Z,
                    history.fate == HistoryData.Fate.SAVED ? "meadow" : "swamp");
            history.presentBuilt = true;
            history.setDirty();
            player.displayClientMessage(Component.translatable("message.timetraveler.history_changed",
                    VillageBuilder.CENTER_X, VillageBuilder.CENTER_Z), false);
        }
        if (history.seedPlanted && !history.treeBuilt) {
            PrehistoricBuilder.buildGiantTree(home, history.treeX, history.treeZ);
            changeBiome(home, history.treeX, history.treeZ, "flower_forest");
            history.treeBuilt = true;
            history.setDirty();
            player.displayClientMessage(Component.translatable("message.timetraveler.history_changed",
                    history.treeX, history.treeZ), false);
        }
    }

    /** Меняет биом вокруг точки истории командой /fillbiome. */
    private static void changeBiome(ServerLevel level, int x, int z, String biome) {
        int y = VillageBuilder.surface(level, x, z).getY();
        for (int cx = (x - 20) >> 4; cx <= (x + 19) >> 4; cx++) {
            for (int cz = (z - 20) >> 4; cz <= (z + 19) >> 4; cz++) {
                level.getChunk(cx, cz);
            }
        }
        String command = "fillbiome " + (x - 20) + " " + (y - 4) + " " + (z - 20) + " "
                + (x + 19) + " " + (y + 11) + " " + (z + 19) + " minecraft:" + biome;
        level.getServer().getCommands().performPrefixedCommand(
                level.getServer().createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
    }

    private static void teleport(ServerPlayer player, ServerLevel level, BlockPos pos) {
        player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), player.getXRot());
        level.playSound(null, pos, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.4F, 1.4F);
    }

    private static void say(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable(key), false);
    }
}
