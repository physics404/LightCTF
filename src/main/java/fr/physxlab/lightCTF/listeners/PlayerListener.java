package fr.physxlab.lightCTF.listeners;

import fr.physxlab.lightCTF.game.GameManager;
import fr.physxlab.lightCTF.game.state.GameState;
import fr.physxlab.lightCTF.game.GameScoreboard;
import fr.physxlab.lightCTF.teams.Team;
import fr.physxlab.lightCTF.teams.TeamManager;
import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class PlayerListener implements Listener {

    private final GameManager gameManager;
    private final GameScoreboard scoreboard;
    private final TeamManager teamManager;

    public PlayerListener(GameManager gameManager, GameScoreboard scoreboard, TeamManager teamManager) {
        this.gameManager = gameManager;
        this.scoreboard = scoreboard;
        this.teamManager = teamManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        scoreboard.show(event.getPlayer());
        gameManager.handleJoin(event.getPlayer());
        removeAttackCooldown(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        gameManager.handleLeave(event.getPlayer());
    }

    /** Pas de friendly fire : un joueur ne peut pas blesser un coéquipier (mêlée ou projectile). */
    @EventHandler(ignoreCancelled = true)
    public void onTeamDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;

        Entity damager = event.getDamager();
        Player attacker = null;
        if (damager instanceof Player p) {
            attacker = p;
        } else if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            attacker = shooter;
        }
        if (attacker == null || attacker.equals(victim)) return;

        Team team = teamManager.getTeam(victim);
        if (team != null && team.contains(attacker)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (gameManager.getState() != GameState.INGAME) return;
        Team team = teamManager.getTeam(event.getPlayer());
        if (team == null || team.getSpawnLocs().isEmpty()) return;
        event.setRespawnLocation(team.getSpawnLocs().getFirst());
    }

    @EventHandler
    public void onPostRespawn(PlayerPostRespawnEvent event) {
        removeAttackCooldown(event.getPlayer());
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (gameManager.getState() != GameState.INGAME) return;
        if  (event.getDamager() instanceof Player damager) {
            if (gameManager.getState() != GameState.INGAME) event.setCancelled(true);
        }
    }

    /** Une pomme dorée pour le tueur à chaque kill. */
    @EventHandler
    public void onKill(PlayerDeathEvent event) {
        if (gameManager.getState() != GameState.INGAME) return;
        Player killer = event.getPlayer().getKiller();
        if (killer == null || killer.equals(event.getPlayer())) return;

        // inventaire plein : la pomme tombe aux pieds du tueur
        killer.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE))
                .values().forEach(left -> killer.getWorld().dropItem(killer.getLocation(), left));
    }

    /** Pas de délai entre les coups (combat façon 1.8). */
    private void removeAttackCooldown(Player player) {
        AttributeInstance attackSpeed = player.getAttribute(Attribute.ATTACK_SPEED);
        if (attackSpeed != null) attackSpeed.setBaseValue(1024);
    }
}
