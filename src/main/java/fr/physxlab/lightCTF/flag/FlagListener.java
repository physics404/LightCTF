package fr.physxlab.lightCTF.flag;

import fr.physxlab.lightCTF.game.GameManager;
import fr.physxlab.lightCTF.game.state.GameState;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

public class FlagListener implements Listener {

    private final GameManager gameManager;
    private final FlagManager flagManager;

    public FlagListener(GameManager gameManager, FlagManager flagManager) {
        this.gameManager = gameManager;
        this.flagManager = flagManager;
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        if (gameManager.getState() != GameState.INGAME) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getClickedBlock() == null) return;

        if (flagManager.handleClick(event.getPlayer(), event.getClickedBlock())) {
            event.getPlayer().spawnParticle(Particle.ASH, event.getClickedBlock().getLocation(), 30);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        flagManager.handleCarrierLost(event.getPlayer(), event.getPlayer().getLocation());
        event.getDrops().clear();
    }

    // LOWEST : avant que PlayerListener retire le joueur de son équipe
    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        flagManager.handleCarrierLost(event.getPlayer(), event.getPlayer().getLocation());
    }

    /** Empêche de casser un drapeau. */
    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (flagManager.getFlagAt(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }
}
