package fr.physxlab.lightCTF.kits;

import fr.physxlab.lightCTF.game.GameManager;
import fr.physxlab.lightCTF.game.state.GameState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;

public class KitListener implements Listener {

    private final Plugin plugin;
    private final GameManager gameManager;
    private final KitManager kitManager;

    public KitListener(Plugin plugin, GameManager gameManager, KitManager kitManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.kitManager = kitManager;
    }

    /** Clic dans le menu des kits. */
    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof KitMenu menu)) return;
        e.setCancelled(true); // on ne peut rien prendre dans le menu
        if (e.getClickedInventory() != e.getInventory()) return;
        if (!(e.getWhoClicked() instanceof Player player)) return;

        Kit kit = menu.getKitAt(e.getSlot());
        if (kit == null) return;
        player.closeInventory();

        String name = kit.name().replace('&', '§');
        switch (kitManager.choose(player, kit)) {
            case FIRST -> player.sendMessage("§aTu as choisi le kit §r" + name + "§a !");
            case CHANGED -> player.sendMessage("§aTu auras le kit §r" + name + "§a à ta prochaine réapparition.");
            case SAME -> player.sendMessage("§eTu as déjà le kit §r" + name + "§e.");
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof KitMenu) e.setCancelled(true);
    }

    /** Le joueur récupère son kit à chaque réapparition. */
    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        if (gameManager.getState() != GameState.INGAME) return;
        Player player = e.getPlayer();
        // 1 tick plus tard : les effets ajoutés pendant l'event sont perdus
        Bukkit.getScheduler().runTask(plugin, () -> kitManager.reapply(player));
    }
}
