package fr.physxlab.lightCTF;

import fr.physxlab.lightCTF.commands.CTFCommands;
import fr.physxlab.lightCTF.config.ConfigManager;
import fr.physxlab.lightCTF.flag.FlagListener;
import fr.physxlab.lightCTF.flag.FlagManager;
import fr.physxlab.lightCTF.game.GameManager;
import fr.physxlab.lightCTF.game.GameScoreboard;
import fr.physxlab.lightCTF.kits.KitListener;
import fr.physxlab.lightCTF.kits.KitManager;
import fr.physxlab.lightCTF.listeners.PlayerListener;
import fr.physxlab.lightCTF.listeners.WorldListener;
import fr.physxlab.lightCTF.npc.Npc;
import fr.physxlab.lightCTF.npc.NpcListener;
import fr.physxlab.lightCTF.teams.TeamManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class LightCTF extends JavaPlugin {

    private ConfigManager configManager;
    private TeamManager teamManager;
    private GameManager gameManager;
    private FlagManager flagManager;
    private GameScoreboard scoreboard;
    private Npc npc;
    private KitManager kitManager;

    @Override
    public void onEnable() {
        teamManager = new TeamManager();
        npc = new Npc();

        configManager = new ConfigManager(this);
        configManager.load(teamManager);
        kitManager = new KitManager(getLogger());
        kitManager.load(getConfig().getConfigurationSection("kits"));

        gameManager = new GameManager(this, teamManager, configManager, npc, kitManager);
        scoreboard = new GameScoreboard(teamManager, gameManager, configManager.getScoreToWin(),
                getConfig().getConfigurationSection("scoreboard"));
        flagManager = new FlagManager(gameManager, teamManager, configManager, scoreboard);

        getServer().getOnlinePlayers().forEach(scoreboard::show);
        getServer().getScheduler().runTaskTimer(this, scoreboard::update, 20L, 20L);

        getServer().getPluginManager().registerEvents(new PlayerListener(gameManager, scoreboard, teamManager), this);
        getServer().getPluginManager().registerEvents(new FlagListener(gameManager, flagManager), this);
        getServer().getPluginManager().registerEvents(new NpcListener(npc, kitManager), this);
        getServer().getPluginManager().registerEvents(new KitListener(this, gameManager, kitManager), this);
        getServer().getPluginManager().registerEvents(new WorldListener(), this);
        getCommand("ctf").setExecutor(new CTFCommands(gameManager, flagManager));

        getLogger().info("LightCTF started");
    }

    @Override
    public void onDisable() {
        if (flagManager != null) flagManager.clear();
        if (npc != null) npc.remove();
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public TeamManager getTeamManager() {
        return teamManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public FlagManager getFlagManager() {
        return flagManager;
    }
}
