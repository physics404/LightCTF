package fr.physxlab.lightCTF.kits;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;

import java.util.List;

/** Un kit lu depuis le config.yml. */
public record Kit(String id, String name, Material icon, List<String> description,
                  List<ItemStack> items, List<ItemStack> armor, List<PotionEffect> effects) {

    /** Vide l'inventaire du joueur et lui donne le kit. */
    public void apply(Player player) {
        PlayerInventory inv = player.getInventory();
        inv.clear();
        player.getActivePotionEffects().forEach(e -> player.removePotionEffect(e.getType()));

        for (ItemStack item : items) {
            inv.addItem(item.clone());
        }
        for (ItemStack piece : armor) {
            EquipmentSlot slot = piece.getType().getEquipmentSlot();
            inv.setItem(slot, piece.clone());
        }
        effects.forEach(player::addPotionEffect);
    }
}
