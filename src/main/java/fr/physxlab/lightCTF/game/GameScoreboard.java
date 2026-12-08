package fr.physxlab.lightCTF.game;

import fr.physxlab.lightCTF.teams.Team;
import fr.physxlab.lightCTF.teams.TeamManager;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

import java.util.List;

/**
 * Sidebar entièrement configurable depuis la section "scoreboard" du config.yml.
 * Chaque ligne du config = une ligne de la sidebar, avec des placeholders.
 */
public class GameScoreboard {

    private static final int MAX_LINES = 15; // limite de Minecraft
    private static final LegacyComponentSerializer AMP = LegacyComponentSerializer.legacyAmpersand();

    private final TeamManager teamManager;
    private final GameManager gameManager;
    private final int scoreToWin;

    private final Scoreboard board;
    private final Objective objective;
    private final List<String> lines;
    private final ConfigurationSection states;

    public GameScoreboard(TeamManager teamManager, GameManager gameManager, int scoreToWin,
                          ConfigurationSection config) {
        this.teamManager = teamManager;
        this.gameManager = gameManager;
        this.scoreToWin = scoreToWin;

        String title = "&6&lCTF";
        List<String> rawLines = List.of("&cRED: &f{score_red}", "&9BLUE: &f{score_blue}");
        if (config != null) {
            title = config.getString("title", title);
            if (config.isList("lines")) rawLines = config.getStringList("lines");
        }
        this.lines = rawLines.subList(0, Math.min(rawLines.size(), MAX_LINES));
        this.states = config != null ? config.getConfigurationSection("states") : null;

        this.board = Bukkit.getScoreboardManager().getNewScoreboard();
        this.objective = board.registerNewObjective("ctf", Criteria.DUMMY, color(replace(title)));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        objective.numberFormat(NumberFormat.blank());
        teamManager.bindScoreboard(board);
        update();
    }

    /** Affiche le scoreboard à ce joueur. */
    public void show(Player player) {
        player.setScoreboard(board);
    }

    /** Recalcule toutes les lignes. */
    public void update() {
        for (int i = 0; i < lines.size(); i++) {
            // une entrée fixe par ligne ; le texte affiché passe par customName
            Score score = objective.getScore("line" + i);
            score.setScore(lines.size() - i); // la 1re ligne du config tout en haut
            score.customName(color(replace(lines.get(i))));
        }
    }

    /**
     * Placeholders :
     *  {score_<équipe>}   points de l'équipe, ex: {score_red}
     *  {players_<équipe>} joueurs dans l'équipe, ex: {players_blue}
     *  {score_to_win}     points pour gagner
     *  {players}          joueurs connectés
     *  {state}            état de la partie (textes dans scoreboard.states)
     */
    private String replace(String line) {
        for (Team team : teamManager.getTeams()) {
            String id = team.getColor().name().toLowerCase();
            line = line.replace("{score_" + id + "}", String.valueOf(team.getScore()))
                       .replace("{players_" + id + "}", String.valueOf(team.size()));
        }
        String state = gameManager.getState().name();
        if (states != null) state = states.getString(state, state);

        return line.replace("{score_to_win}", String.valueOf(scoreToWin))
                   .replace("{players}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                   .replace("{state}", state);
    }

    private static Component color(String s) {
        return AMP.deserialize(s);
    }
}
