package fr.physxlab.lightCTF.npc;

import fr.physxlab.lightCTF.teams.TeamColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Les PNJ qui donnent les kits : un par équipe. */
public class Npc {

    private final List<Villager> villagers = new ArrayList<>();

    /** Fait apparaître un PNJ par équipe (en retirant les anciens). */
    public void spawn(Map<TeamColor, Location> locations) {
        remove();
        locations.forEach((color, loc) -> villagers.add(loc.getWorld().spawn(loc, Villager.class, v -> {
            v.setAI(false);
            v.setInvulnerable(true);
            v.setSilent(true);
            v.setPersistent(false); // pas sauvegardé avec le monde
            v.customName(LegacyComponentSerializer.legacySection()
                    .deserialize("Kits " + color.display()));
            v.setCustomNameVisible(true);
        })));
    }

    public void remove() {
        villagers.forEach(Villager::remove);
        villagers.clear();
    }

    public boolean is(Entity entity) {
        return villagers.contains(entity);
    }
}
