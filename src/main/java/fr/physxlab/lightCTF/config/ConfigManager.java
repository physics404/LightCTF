package fr.physxlab.lightCTF.config;

import fr.physxlab.lightCTF.teams.Team;
import fr.physxlab.lightCTF.teams.TeamColor;
import fr.physxlab.lightCTF.teams.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumMap;
import java.util.Map;

public class ConfigManager {

    private final JavaPlugin plugin;
    private final Map<TeamColor, Location> flagSpawns = new EnumMap<>(TeamColor.class);
    private final Map<TeamColor, Location> npcSpawns = new EnumMap<>(TeamColor.class);
    private Location lobbySpawn;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        // Copie le config.yml par défaut dans plugins/LightCTF/ s'il n'existe pas encore
        plugin.saveDefaultConfig();
    }

    /**
     * Lit le config.yml et remplit les spawns des équipes.
     */
    public void load(TeamManager teamManager) {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        String worldName = config.getString("world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().severe("Monde introuvable : " + worldName);
            return;
        }

        flagSpawns.clear();
        npcSpawns.clear();
        for (TeamColor color : TeamColor.values()) {
            String path = "teams." + color.name().toLowerCase();
            Team team = teamManager.getTeam(color);

            team.getSpawnLocs().clear();
            for (String raw : config.getStringList(path + ".players-spawn")) {
                Location loc = parseLocation(world, raw);
                if (loc != null) team.getSpawnLocs().add(loc);
            }
            if (team.getSpawnLocs().isEmpty()) {
                plugin.getLogger().warning("Aucun spawn joueur pour l'équipe " + color);
            }

            Location flag = parseLocation(world, config.getString(path + ".flag-spawn"));
            if (flag != null) {
                flagSpawns.put(color, flag);
            } else {
                plugin.getLogger().warning("Pas de flag-spawn valide pour l'équipe " + color);
            }

            Location npc = parseLocation(world, config.getString(path + ".npc-spawn"));
            if (npc != null) {
                npcSpawns.put(color, npc);
            } else {
                plugin.getLogger().warning("Pas de npc-spawn valide pour l'équipe " + color + " : pas de PNJ de kit");
            }
        }

        lobbySpawn = parseLocation(world, config.getString("lobby-spawn"));
        if (lobbySpawn == null) {
            plugin.getLogger().warning("Pas de lobby-spawn valide : spawn du monde utilisé");
            lobbySpawn = world.getSpawnLocation();
        }

    }

    public int getScoreToWin() {
        return plugin.getConfig().getInt("score-to-win", 3);
    }

    public Location getLobbySpawn() {
        return lobbySpawn;
    }

    /** Secondes entre la fin de la partie et le retour au lobby. */
    public int getEndDelay() {
        return Math.max(0, plugin.getConfig().getInt("end-delay", 10));
    }

    /** Position du PNJ de kit de chaque équipe (absente si non configurée). */
    public Map<TeamColor, Location> getNpcSpawns() {
        return npcSpawns;
    }

    public Location getFlagSpawn(TeamColor color) {
        return flagSpawns.get(color);
    }

    /**
     * Transforme "x, y, z" ou "x, y, z, yaw, pitch" en Location. Renvoie null si invalide.
     */
    private Location parseLocation(World world, String raw) {
        if (raw == null) return null;
        String[] parts = raw.split(",");
        if (parts.length != 3 && parts.length != 5) {
            plugin.getLogger().warning("Coordonnées invalides : \"" + raw + "\"");
            return null;
        }
        try {
            double x = Double.parseDouble(parts[0].trim());
            double y = Double.parseDouble(parts[1].trim());
            double z = Double.parseDouble(parts[2].trim());
            float yaw = parts.length == 5 ? Float.parseFloat(parts[3].trim()) : 0f;
            float pitch = parts.length == 5 ? Float.parseFloat(parts[4].trim()) : 0f;
            return new Location(world, x, y, z, yaw, pitch);
        } catch (NumberFormatException e) {
            plugin.getLogger().warning("Coordonnées invalides : \"" + raw + "\"");
            return null;
        }
    }
}
