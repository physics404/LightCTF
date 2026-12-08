package fr.physxlab.lightCTF.kits;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.logging.Logger;

/** Charge les kits du config.yml et retient le kit choisi par chaque joueur. */
public class KitManager {

    private final Logger logger;
    private final Map<String, Kit> kits = new LinkedHashMap<>(); // garde l'ordre du config
    private final Map<UUID, Kit> chosen = new HashMap<>();

    public KitManager(Logger logger) {
        this.logger = logger;
    }

    /** Lit la section "kits" du config.yml. */
    public void load(ConfigurationSection section) {
        kits.clear();
        if (section == null) {
            logger.warning("Aucune section 'kits' dans le config.yml");
            return;
        }
        for (String id : section.getKeys(false)) {
            ConfigurationSection k = section.getConfigurationSection(id);
            if (k == null) continue;

            Material icon = Material.matchMaterial(k.getString("icon", "CHEST"));
            if (icon == null) {
                logger.warning("Kit " + id + " : icône invalide, CHEST utilisé");
                icon = Material.CHEST;
            }
            kits.put(id, new Kit(
                    id,
                    k.getString("name", id),
                    icon,
                    k.getStringList("description"),
                    parseItems(id, k.getStringList("items")),
                    parseItems(id, k.getStringList("armor")),
                    parseEffects(id, k.getStringList("effects"))
            ));
        }
        logger.info(kits.size() + " kit(s) chargé(s) : " + String.join(", ", kits.keySet()));
    }

    /** Résultat d'un choix de kit dans le menu. */
    public enum ChoiceResult { FIRST, CHANGED, SAME }

    /**
     * Le joueur choisit un kit.
     * Premier choix de la partie : il le reçoit tout de suite.
     * Changement ensuite : le nouveau kit est donné à la prochaine réapparition
     * (évite de se re-remplir l'inventaire en changeant de kit en boucle).
     */
    public ChoiceResult choose(Player player, Kit kit) {
        Kit previous = chosen.put(player.getUniqueId(), kit);
        if (previous == null) {
            kit.apply(player);
            return ChoiceResult.FIRST;
        }
        return previous == kit ? ChoiceResult.SAME : ChoiceResult.CHANGED;
    }

    /** Redonne son kit au joueur (après une mort). */
    public void reapply(Player player) {
        Kit kit = chosen.get(player.getUniqueId());
        if (kit != null) kit.apply(player);
    }

    /** À appeler au début de chaque partie. */
    public void reset() {
        chosen.clear();
    }

    public Collection<Kit> getKits() {
        return kits.values();
    }

    public Kit getKit(String id) {
        return kits.get(id);
    }

    private List<ItemStack> parseItems(String kitId, List<String> raws) {
        List<ItemStack> items = new ArrayList<>();
        for (String raw : raws) {
            String[] parts = raw.trim().split("\\s+");
            Material mat = Material.matchMaterial(parts[0]);
            if (mat == null || !mat.isItem()) {
                logger.warning("Kit " + kitId + " : objet inconnu \"" + raw + "\"");
                continue;
            }
            int amount = parts.length > 1 ? parseInt(parts[1], 1) : 1;
            items.add(new ItemStack(mat, amount));
        }
        return items;
    }

    private List<PotionEffect> parseEffects(String kitId, List<String> raws) {
        List<PotionEffect> effects = new ArrayList<>();
        for (String raw : raws) {
            String[] parts = raw.trim().split("\\s+");
            PotionEffectType type = Registry.EFFECT.get(NamespacedKey.minecraft(parts[0].toLowerCase()));
            if (type == null) {
                logger.warning("Kit " + kitId + " : effet inconnu \"" + raw + "\"");
                continue;
            }
            int level = parts.length > 1 ? parseInt(parts[1], 1) : 1;
            effects.add(new PotionEffect(type, PotionEffect.INFINITE_DURATION, level - 1, false, false));
        }
        return effects;
    }

    private int parseInt(String s, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(s));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
