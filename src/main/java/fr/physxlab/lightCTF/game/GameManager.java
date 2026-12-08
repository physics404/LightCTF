package fr.physxlab.lightCTF.game;

import fr.physxlab.lightCTF.config.ConfigManager;
import fr.physxlab.lightCTF.game.state.GameState;
import fr.physxlab.lightCTF.kits.KitManager;
import fr.physxlab.lightCTF.npc.Npc;
import fr.physxlab.lightCTF.teams.Team;
import fr.physxlab.lightCTF.teams.TeamManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class GameManager {

    private final Plugin plugin;
    private final TeamManager teamManager;

    private final ConfigManager configManager;
    private final Npc npc;
    private final KitManager kits;

    private final Set<UUID> players = new HashSet<>();
    private final Set<UUID> deadPlayers = new HashSet<>();

    private GameState state = GameState.WAITING;
    private BukkitTask endTimer;

    public GameManager(Plugin plugin, TeamManager teamManager, ConfigManager configManager, Npc npc, KitManager kits) {
        this.plugin = plugin;
        this.teamManager = teamManager;
        this.configManager = configManager;
        this.npc = npc;
        this.kits = kits;
    }

    public void handleJoin(Player player) {
        switch (state) {
            case WAITING -> {
                sendToLobby(player);
                player.sendMessage("§aEn attente de joueurs");
                players.add(player.getUniqueId());
            }
            case INGAME -> {
                Team team = teamManager.autoAssign(player);
                players.add(player.getUniqueId());
                player.sendMessage("§aVous avez rejoint l'équipe §r" + team.getColor() + " !");
            }
            case ENDING -> {
                // il sera renvoyé au lobby avec les autres à la fin du timer
                player.setGameMode(GameMode.SPECTATOR);
                players.add(player.getUniqueId());
            }
        }
    }

    public void startGame() {
        state = GameState.INGAME;
        kits.reset();
        npc.spawn(configManager.getNpcSpawns());
        for (UUID uuid : players) {
            Player p = Bukkit.getPlayer(uuid);
            if (p == null) continue;
            Team team = teamManager.autoAssign(p);
            p.setGameMode(GameMode.SURVIVAL);
            p.teleport(team.getSpawnLocs().getFirst());
            p.sendMessage("§aTu es dans l'équipe §r" + team.getColor());
        }
    }

    public void endGame(Team winner) {
        state = GameState.ENDING;
        npc.remove();
        for (UUID uuid : players) {
            Player p = Bukkit.getPlayer(uuid);
            if (p == null) continue;
            p.setGlowing(false);
            p.setGameMode(GameMode.SPECTATOR);
            p.sendMessage("§6L'équipe " + winner.getColor().display() + " §6a gagné !");
        }
        startEndTimer();
    }

    /** Compte à rebours avant le retour au lobby. */
    private void startEndTimer() {
        if (endTimer != null) endTimer.cancel();
        int[] remaining = {configManager.getEndDelay()};
        endTimer = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (remaining[0] <= 0) {
                endTimer.cancel();
                endTimer = null;
                returnToLobby();
                return;
            }
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.sendActionBar(Component.text("Retour au lobby dans " + remaining[0] + "s", NamedTextColor.YELLOW));
            }
            remaining[0]--;
        }, 0L, 20L);
    }

    /** Remet tout le monde au lobby, prêt pour une nouvelle partie. */
    public void returnToLobby() {
        state = GameState.WAITING;
        teamManager.getTeams().forEach(Team::resetScore);
        for (Player p : Bukkit.getOnlinePlayers()) {
            teamManager.removePlayer(p);
            players.add(p.getUniqueId());
            sendToLobby(p);
        }
        deadPlayers.clear();
    }

    /** Téléporte le joueur au lobby avec un inventaire vide. */
    private void sendToLobby(Player p) {
        p.setGameMode(GameMode.ADVENTURE);
        p.setGlowing(false);
        p.getInventory().clear();
        p.getActivePotionEffects().forEach(e -> p.removePotionEffect(e.getType()));
        p.setHealth(p.getAttribute(Attribute.MAX_HEALTH).getValue());
        p.setFoodLevel(20);
        Location lobby = configManager.getLobbySpawn();
        if (lobby != null) p.teleport(lobby);
    }

    public void handleLeave(Player player) {
        players.remove(player.getUniqueId());
        teamManager.removePlayer(player);
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public Set<UUID> getPlayersDead() {
        return deadPlayers;
    }

    public Set<UUID> getPlayers() {
        return players;
    }
}
