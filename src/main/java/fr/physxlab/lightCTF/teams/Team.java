package fr.physxlab.lightCTF.teams;

import java.util.*;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public class Team {

    private final TeamColor color;
    private final Set<UUID> players = new HashSet<>();
    private final List<Location> spawnLocs = new ArrayList<>();
    private int score = 0;

    public Team(TeamColor color) {
        this.color = color;
    }

    public void addPlayer(Player player) {
        players.add(player.getUniqueId());
    }

    public void removePlayer(Player player) {
        players.remove(player.getUniqueId());
    }

    public boolean contains(Player player) {
        return players.contains(player.getUniqueId());
    }

    public int size() {
        return players.size();
    }

    public TeamColor getColor() {
        return color;
    }

    public Set<UUID> getPlayers() {
        return players;
    }

    public int getScore() {
        return score;
    }

    public int addPoint() {
        return ++score;
    }

    public void resetScore() {
        score = 0;
    }

    public List<Location> getSpawnLocs() {
        return spawnLocs;
    }
}