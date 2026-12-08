package fr.physxlab.lightCTF.npc;

import fr.physxlab.lightCTF.kits.KitManager;
import fr.physxlab.lightCTF.kits.KitMenu;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class NpcListener implements Listener {

    private final Npc npc;
    private final KitManager kitManager;

    public NpcListener(Npc npc, KitManager kitManager) {
        this.npc = npc;
        this.kitManager = kitManager;
    }

    @EventHandler
    public void onNpcClick(PlayerInteractEntityEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return; // l'event part une fois par main
        if (!npc.is(e.getRightClicked())) return;
        e.setCancelled(true); // pas d'écran de commerce
        e.getPlayer().openInventory(new KitMenu(kitManager).getInventory());
    }
}
