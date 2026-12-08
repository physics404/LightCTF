package fr.physxlab.lightCTF.flag;

import fr.physxlab.lightCTF.teams.Team;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.UUID;

public class Flag {

    private final Team owner;
    private final Location base;

    private FlagState state = FlagState.AT_BASE;
    private UUID carrier;       // joueur qui porte le drapeau (si CARRIED)
    private Location dropLoc;   // où il est tombé (si DROPPED)

    public Flag(Team owner, Location base) {
        this.owner = owner;
        this.base = base;
    }

    /** Pose le drapeau à sa base. */
    public void returnToBase() {
        removeBlock();
        state = FlagState.AT_BASE;
        carrier = null;
        dropLoc = null;
        placeBlock(base);

    }

    /** Un joueur ramasse le drapeau. */
    public void pickUp(Player player) {
        removeBlock();
        state = FlagState.CARRIED;
        carrier = player.getUniqueId();
        dropLoc = null;
        player.setGlowing(true);
        player.isGlowing();
    }

    /** Le porteur lâche le drapeau à cet endroit. */
    public void drop(Player player, Location where) {
        player.setGlowing(false);
        Block block = where.getBlock();
        while (!block.isEmpty() && block.getY() < block.getWorld().getMaxHeight() - 1) {
            block = block.getRelative(0, 1, 0);
        }

        if (block.getY() < block.getWorld().getMaxHeight() - 1) {
            returnToBase();
        }

        state = FlagState.DROPPED;
        carrier = null;
        dropLoc = block.getLocation();
        placeBlock(dropLoc);
    }

    /** Retire le bloc du monde (fin de partie). */
    public void remove() {
        removeBlock();
    }

    /** Position actuelle du bloc drapeau, ou null s'il est porté. */
    public Location getCurrentLoc() {
        return switch (state) {
            case AT_BASE -> base;
            case DROPPED -> dropLoc;
            case CARRIED -> null;
        };
    }

    public boolean isAt(Block block) {
        Location loc = getCurrentLoc();
        return loc != null && loc.getBlock().equals(block);
    }

    private void placeBlock(Location loc) {
        loc.getBlock().setType(owner.getColor().getFlagBlock());
    }

    private void removeBlock() {
        Location loc = getCurrentLoc();
        if (loc != null) loc.getBlock().setType(Material.AIR);
    }

    public Team getOwner()      { return owner; }
    public FlagState getState() { return state; }
    public UUID getCarrier()    { return carrier; }
}
