package net.nekoyuni.SimpleEnemyMod.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Team;
import net.nekoyuni.SimpleEnemyMod.config.common.FactionsConfig;
import net.nekoyuni.SimpleEnemyMod.stance.Stance;
import net.nekoyuni.SimpleEnemyMod.stance.StanceManager;

public final class SemStanceCommand {

    private SemStanceCommand() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        LiteralArgumentBuilder<CommandSourceStack> me = Commands.literal("me");
        LiteralArgumentBuilder<CommandSourceStack> team = Commands.literal("team");
        LiteralArgumentBuilder<CommandSourceStack> solo = Commands.literal("solo");
        LiteralArgumentBuilder<CommandSourceStack> teamOf = Commands.literal("teamof")
                .requires(source -> source.hasPermission(2));
        var teamName = Commands.argument("teamName", StringArgumentType.word());

        for (String name : new String[]{"hostile", "neutral", "clear"}) {
            Stance value = name.equals("clear") ? null : Stance.valueOf(name.toUpperCase(java.util.Locale.ROOT));
            me.then(Commands.literal(name).executes(c -> setMe(c, value)));
            team.then(Commands.literal(name).executes(c -> setOwnTeam(c, value)));
            solo.then(Commands.literal(name).executes(c -> setSolo(c, value)));
            teamName.then(Commands.literal(name)
                    .executes(c -> setTeam(c, StringArgumentType.getString(c, "teamName"), value)));
        }

        return Commands.literal("stance")
                .then(Commands.literal("unaffiliated")
                        .then(me)
                        .then(team)
                        .then(teamOf.then(teamName)))
                .then(solo)
                .then(Commands.literal("show").executes(SemStanceCommand::show));
    }

    private static boolean disabled(CommandContext<CommandSourceStack> c) {
        if (FactionsConfig.STANCE_COMMANDS_ENABLED.get()) {
            return false;
        }
        c.getSource().sendFailure(Component.literal("[SEM] Stance commands are disabled."));
        return true;
    }

    private static int done(CommandContext<CommandSourceStack> c, String what, Stance value) {
        c.getSource().sendSuccess(() -> Component.literal(
                "[SEM] " + what + " = " + (value == null ? "cleared" : value.name())), false);
        return 1;
    }

    private static int setMe(CommandContext<CommandSourceStack> c, Stance value) throws CommandSyntaxException {
        if (disabled(c)) return 0;
        ServerPlayer player = c.getSource().getPlayerOrException();
        StanceManager.setPlayerUnaffiliated(player.server, player.getUUID(), value);
        return done(c, "unaffiliated (me)", value);
    }

    private static int setSolo(CommandContext<CommandSourceStack> c, Stance value) throws CommandSyntaxException {
        if (disabled(c)) return 0;
        ServerPlayer player = c.getSource().getPlayerOrException();
        StanceManager.setSolo(player.server, player.getUUID(), value);
        return done(c, "solo (me)", value);
    }

    private static int setOwnTeam(CommandContext<CommandSourceStack> c, Stance value) throws CommandSyntaxException {
        if (disabled(c)) return 0;
        ServerPlayer player = c.getSource().getPlayerOrException();
        Team team = player.getTeam();
        if (team == null) {
            c.getSource().sendFailure(Component.literal("[SEM] You are not in a team."));
            return 0;
        }
        return setTeam(c, team.getName(), value);
    }

    private static int setTeam(CommandContext<CommandSourceStack> c, String teamName, Stance value) {
        if (disabled(c)) return 0;
        if (c.getSource().getServer().getScoreboard().getPlayerTeam(teamName) == null) {
            c.getSource().sendFailure(Component.literal("[SEM] No such team: " + teamName));
            return 0;
        }
        StanceManager.setTeamUnaffiliated(c.getSource().getServer(), teamName, value);
        return done(c, "unaffiliated (team " + teamName + ")", value);
    }

    private static int show(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        if (disabled(c)) return 0;
        ServerPlayer player = c.getSource().getPlayerOrException();
        Team team = player.getTeam();
        String text = team == null
                ? "[SEM] No team. solo = " + StanceManager.getSolo(player.server, player.getUUID())
                : "[SEM] Team " + team.getName() + ". unaffiliated = "
                        + StanceManager.getUnaffiliated(player.server, player.getUUID(), team.getName());
        c.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
