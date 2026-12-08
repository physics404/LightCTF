package fr.physxlab.lightCTF.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class WorldListener implements Listener {

    @EventHandler
    public void onBreakListener(BlockBreakEvent event) {
        event.setCancelled(true);
    }
}
