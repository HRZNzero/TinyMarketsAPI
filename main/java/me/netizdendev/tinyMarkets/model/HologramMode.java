package me.netizdendev.tinyMarkets.model;

/**
 * Hologram display modes for shops.
 */
public enum HologramMode {
    /**
     * Shows the item type (material name).
     */
    ITEM_TYPE("Item Type", "tinymarkets.displayhologram"),

    /**
     * Shows the item's custom name (if any).
     */
    ITEM_NAME("Item Name", "tinymarkets.displayhologram"),

    /**
     * Shows the remaining stock.
     */
    STOCK("Stock", "tinymarkets.displayhologram"),

    /**
     * Shows custom text set by the player.
     */
    CUSTOM("Custom Text", "tinymarkets.displayhologram.customtext");

    private final String displayName;
    private final String permission;

    HologramMode(String displayName, String permission) {
        this.displayName = displayName;
        this.permission = permission;
    }

    public String displayName() {
        return displayName;
    }

    public String permission() {
        return permission;
    }

    /**
     * Gets the next mode in the cycle.
     */
    public HologramMode next() {
        HologramMode[] modes = values();
        return modes[(ordinal() + 1) % modes.length];
    }

    /**
     * Gets the next mode that the player has permission for.
     */
    public HologramMode nextWithPermission(org.bukkit.entity.Player player) {
        HologramMode current = this;
        for (int i = 0; i < values().length; i++) {
            current = current.next();
            if (player.hasPermission(current.permission())) {
                return current;
            }
        }
        return this; // No other mode available, stay on current
    }

    /**
     * Parses a hologram mode from string.
     */
    public static HologramMode fromString(String s) {
        if (s == null || s.isBlank()) return ITEM_TYPE;
        try {
            return valueOf(s.toUpperCase());
        } catch (Exception e) {
            return ITEM_TYPE;
        }
    }
}

