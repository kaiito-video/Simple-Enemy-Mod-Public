package net.nekoyuni.SimpleEnemyMod.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.nekoyuni.SimpleEnemyMod.commands.SemEventCommand;
import net.nekoyuni.SimpleEnemyMod.commands.SemStanceCommand;
import net.nekoyuni.SimpleEnemyMod.commands.SemTestCommand;

public class ModCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {


        LiteralArgumentBuilder<CommandSourceStack> rootCommand = Commands.literal("sem");

        rootCommand.then(SemEventCommand.register().requires(source -> source.hasPermission(2)));
        rootCommand.then(SemTestCommand.register().requires(source -> source.hasPermission(2)));
        rootCommand.then(SemStanceCommand.register());

        dispatcher.register(rootCommand);
    }
}

