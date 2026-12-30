package com.timetraveler;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** /timetraveler reset - начать историю заново (для проверки мода). */
public final class ResetCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("timetraveler")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reset").executes(context -> {
                    HistoryData history = HistoryData.get(context.getSource().getServer());
                    history.fate = HistoryData.Fate.UNTOUCHED;
                    history.pastBuilt = false;
                    history.presentBuilt = false;
                    history.setDirty();
                    context.getSource().sendSuccess(
                            () -> Component.translatable("message.timetraveler.reset"), true);
                    return 1;
                })));
    }
}
