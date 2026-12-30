package com.timetraveler;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** /timetraveler go - меню эпох; /timetraveler reset - начать историю заново. */
public final class ResetCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var go = Commands.literal("go");
        for (Era era : Era.values()) {
            go.then(Commands.literal(era.id).executes(context -> {
                TimeTravel.goToPast(context.getSource().getPlayerOrException(), era);
                return 1;
            }));
        }
        dispatcher.register(Commands.literal("timetraveler")
                .then(go)
                .then(Commands.literal("reset")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            HistoryData history = HistoryData.get(context.getSource().getServer());
                            history.fate = HistoryData.Fate.UNTOUCHED;
                            history.pastBuilt = false;
                            history.presentBuilt = false;
                            history.prehistoricBuilt = false;
                            history.seedPlanted = false;
                            history.treeBuilt = false;
                            history.modernBuilt = false;
                            history.futureBuilt = false;
                            history.setDirty();
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("message.timetraveler.reset"), true);
                            return 1;
                        })));
    }
}
