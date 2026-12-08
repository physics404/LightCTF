package fr.physxlab.lightCTF.teams;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

public enum TeamColor {
    RED("§c", NamedTextColor.RED, Material.RED_WOOL),
    BLUE("§9", NamedTextColor.BLUE, Material.BLUE_WOOL);

    private final String chatColor;
    private final NamedTextColor textColor;
    private final Material flagBlock;

    TeamColor(String chatColor, NamedTextColor textColor, Material flagBlock) {
        this.chatColor = chatColor;
        this.textColor = textColor;
        this.flagBlock = flagBlock;
    }

    /** Nom coloré pour le chat, ex: "§cRED" */
    public String display() {
        return chatColor + name() + "§r";
    }

    public NamedTextColor getTextColor() {
        return textColor;
    }

    public @Nullable Material getFlagBlock() {
        return flagBlock;
    }
}
