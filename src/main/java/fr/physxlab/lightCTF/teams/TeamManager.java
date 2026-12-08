package fr.physxlab.lightCTF.teams;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;

public class TeamManager {

    // Une équipe par couleur, créées une seule fois
    private final Map<TeamColor, Team> teams = new EnumMap<>(TeamColor.class);

    // Scoreboard affiché aux joueurs : ses équipes colorent le pseudo (tête + tab)
    private Scoreboard board;

    public TeamManager() {
        for (TeamColor color : TeamColor.values()) {
            teams.put(color, new Team(color));
        }
    }

    /**
     * Met le joueur dans l'équipe choisie (et le retire de l'ancienne).
     */
    public void addPlayerToTeam(Player player, TeamColor color) {
        removePlayer(player);
        teams.get(color).addPlayer(player);
        // pseudo coloré dans le chat
        player.displayName(Component.text(player.getName(), color.getTextColor()));
        if (board != null) board.getTeam(color.name()).addEntry(player.getName());
    }

    /**
     * Crée une équipe Minecraft colorée par TeamColor sur ce scoreboard,
     * pour colorer le pseudo au-dessus de la tête et dans la tab list.
     */
    public void bindScoreboard(Scoreboard board) {
        this.board = board;
        for (TeamColor color : TeamColor.values()) {
            org.bukkit.scoreboard.Team t = board.getTeam(color.name());
            if (t == null) t = board.registerNewTeam(color.name());
            t.color(color.getTextColor());
        }
    }

    /**
     * Met le joueur dans l'équipe qui a le moins de monde.
     */
    public Team autoAssign(Player player) {
        Team smallest = teams.values().stream()
                .min(Comparator.comparingInt(Team::size))
                .orElseThrow();
        addPlayerToTeam(player, smallest.getColor());
        return smallest;
    }

    public void removePlayer(Player player) {
        teams.values().forEach(t -> t.removePlayer(player));
        player.displayName(null);
        if (board != null) {
            org.bukkit.scoreboard.Team t = board.getEntryTeam(player.getName());
            if (t != null) t.removeEntry(player.getName());
        }
    }

    /**
     * Renvoie l'équipe du joueur, ou null s'il n'en a pas.
     */
    public Team getTeam(Player player) {
        for (Team team : teams.values()) {
            if (team.contains(player)) return team;
        }
        return null;
    }

    public Team getTeam(TeamColor color) {
        return teams.get(color);
    }

    public Collection<Team> getTeams() {
        return teams.values();
    }
}
