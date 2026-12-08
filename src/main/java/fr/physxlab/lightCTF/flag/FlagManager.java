package fr.physxlab.lightCTF.flag;

import fr.physxlab.lightCTF.config.ConfigManager;
import fr.physxlab.lightCTF.game.GameManager;
import fr.physxlab.lightCTF.game.GameScoreboard;
import fr.physxlab.lightCTF.teams.Team;
import fr.physxlab.lightCTF.teams.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class FlagManager {

    private final GameManager gameManager;
    private final TeamManager teamManager;
    private final ConfigManager configManager;
    private final GameScoreboard scoreboard;

    private final List<Flag> flags = new ArrayList<>();

    public FlagManager(GameManager gameManager, TeamManager teamManager, ConfigManager configManager,
                       GameScoreboard scoreboard) {
        this.gameManager = gameManager;
        this.teamManager = teamManager;
        this.configManager = configManager;
        this.scoreboard = scoreboard;
    }

    /** Pose un drapeau par équipe, à l'emplacement du config.yml. */
    public void spawnFlags() {
        clear();
        for (Team team : teamManager.getTeams()) {
            team.resetScore();
            Location base = configManager.getFlagSpawn(team.getColor());
            if (base == null) continue;
            Flag flag = new Flag(team, base);
            flag.returnToBase();
            flags.add(flag);
        }
        scoreboard.update();
    }

    /** Retire tous les drapeaux du monde. */
    public void clear() {
        flags.forEach(Flag::remove);
        flags.clear();
    }

    /**
     * Un joueur fait clic droit sur un bloc.
     * @return true si le bloc était un drapeau (pour annuler l'event)
     */
    public boolean handleClick(Player player, Block block) {
        Flag clicked = getFlagAt(block);
        if (clicked == null) return false;

        Team team = teamManager.getTeam(player);
        if (team == null) return true;

        boolean ownFlag = clicked.getOwner() == team;

        if (!ownFlag) {
            // drapeau adverse -> on le prend (base ou par terre)
            if (getFlagCarriedBy(player) != null) return true; // un seul à la fois
            clicked.pickUp(player);
            broadcast(team.getColor().display() + " §e" + player.getName()
                    + " a pris le drapeau " + clicked.getOwner().getColor().display() + "§e !");
            return true;
        }

        if (clicked.getState() == FlagState.DROPPED) {
            // notre drapeau par terre -> on le ramène
            clicked.returnToBase();
            broadcast("§e" + player.getName() + " a ramené le drapeau " + team.getColor().display() + "§e à sa base.");
            return true;
        }

        // notre drapeau à la base + on porte celui de l'ennemi -> capture
        Flag carried = getFlagCarriedBy(player);
        if (carried != null) {
            player.setGlowing(false);
            carried.returnToBase();
            int score = team.addPoint();
            scoreboard.update();
            broadcast(team.getColor().display() + " §a" + player.getName()
                    + " a capturé le drapeau ! §7(" + score + "/" + configManager.getScoreToWin() + ")");

            if (score >= configManager.getScoreToWin()) {
                clear();
                gameManager.endGame(team);
            }
        }
        return true;
    }

    /** Le porteur meurt ou se déconnecte : il lâche le drapeau. */
    public void handleCarrierLost(Player player, Location where) {
        Flag carried = getFlagCarriedBy(player);
        if (carried == null) return;
        carried.drop(player, where);
        broadcast("§e" + player.getName() + " a lâché le drapeau "
                + carried.getOwner().getColor().display() + "§e !");
    }

    public Flag getFlagAt(Block block) {
        for (Flag flag : flags) {
            if (flag.isAt(block)) return flag;
        }
        return null;
    }

    public Flag getFlagCarriedBy(Player player) {
        for (Flag flag : flags) {
            if (player.getUniqueId().equals(flag.getCarrier())) return flag;
        }
        return null;
    }

    private void broadcast(String message) {
        Bukkit.getOnlinePlayers().forEach(p -> p.sendMessage(message));
    }
}
