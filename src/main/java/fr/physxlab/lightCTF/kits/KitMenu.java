package fr.physxlab.lightCTF.kits;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Menu (coffre) qui liste les kits. Une instance par ouverture. */
public class KitMenu implements InventoryHolder {

    private static final LegacyComponentSerializer AMP = LegacyComponentSerializer.legacyAmpersand();

    private final Inventory inventory;
    private final Map<Integer, Kit> slots = new HashMap<>();

    public KitMenu(KitManager kitManager) {
        List<Kit> kits = new ArrayList<>(kitManager.getKits());
        int rows = Math.clamp((kits.size() + 8) / 9, 1, 6);
        inventory = Bukkit.createInventory(this, rows * 9, Component.text("Choisis ton kit"));

        for (int i = 0; i < kits.size() && i < rows * 9; i++) {
            Kit kit = kits.get(i);
            inventory.setItem(i, icon(kit));
            slots.put(i, kit);
        }
    }

    public Kit getKitAt(int slot) {
        return slots.get(slot);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    private static ItemStack icon(Kit kit) {
        ItemStack item = new ItemStack(kit.icon());
        ItemMeta meta = item.getItemMeta();
        meta.displayName(text(kit.name()));
        meta.lore(kit.description().stream().map(KitMenu::text).toList());
        meta.addItemFlags(ItemFlag.values());
        item.setItemMeta(meta);
        return item;
    }

    private static Component text(String s) {
        return AMP.deserialize(s).decoration(TextDecoration.ITALIC, false);
    }
}
