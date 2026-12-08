package fr.physxlab.lightCTF.commands;

import fr.physxlab.lightCTF.flag.FlagManager;
import fr.physxlab.lightCTF.game.GameManager;
import fr.physxlab.lightCTF.game.state.GameState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class CTFCommands implements CommandExecutor {

    private final GameManager gameManager;
    private final FlagManager flagManager;

    public CTFCommands(GameManager gameManager, FlagManager flagManager) {
        this.gameManager = gameManager;
        this.flagManager = flagManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (gameManager.getState() != GameState.WAITING) {
                sender.sendMessage("§cLa partie est déjà lancée.");
                return true;
            }
            gameManager.startGame();
            flagManager.spawnFlags();
            sender.sendMessage("§aPartie lancée !");
            return true;
        }
        return false;
    }
}
