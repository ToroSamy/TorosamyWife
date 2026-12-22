package net.torosamy.torosamyWife.utils;

import net.torosamy.torosamyCore.commands.CommandManager;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.commands.AdminCommands;
import net.torosamy.torosamyWife.commands.PlayerCommands;

public class CommandUtil {
    private static final CommandManager commandManager = new CommandManager(TorosamyWife.getInstance());

    public static final AdminCommands ADMIN_COMMAND = new AdminCommands();
    public static final PlayerCommands PLAYER_COMMANDS = new PlayerCommands();
    
    public static void registerCommand() {
        commandManager.annotationParser.parse(PLAYER_COMMANDS);
        commandManager.annotationParser.parse(ADMIN_COMMAND);
    }
}
