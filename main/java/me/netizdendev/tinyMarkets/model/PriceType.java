package me.netizdendev.tinyMarkets.model;

/**
 * Defines the currency/resource type used for pricing in a shop.
 *
 * For item-trade mode shops (TradeMode.ITEM):
 *   - ITEM: Trade items for other items (barter)
 *   - EXP: Trade items for experience points
 *
 * For vault-based shops (TradeMode.VAULT):
 *   - VAULT: Standard economy currency via Vault
 *   - EXP: Experience points
 *   - PLAYER_POINTS: PlayerPoints plugin currency
 */
public enum PriceType {
    VAULT("vault", "💰", "Economy"),
    ITEM("item", "📦", "Items"),
    EXP("exp", "✨", "Experience"),
    PLAYER_POINTS("playerpoints", "⭐", "PlayerPoints");

    private final String configKey;
    private final String icon;
    private final String displayName;

    PriceType(String configKey, String icon, String displayName) {
        this.configKey = configKey;
        this.icon = icon;
        this.displayName = displayName;
    }

    public String configKey() {
        return configKey;
    }

    public String icon() {
        return icon;
    }

    public String displayName() {
        return displayName;
    }

    /**
     * Parses a PriceType from a config string.
     * Defaults to VAULT if not recognized.
     */
    public static PriceType fromString(String s) {
        if (s == null || s.isBlank()) return VAULT;
        return switch (s.toLowerCase().trim()) {
            case "item" -> ITEM;
            case "exp", "xp", "experience" -> EXP;
            case "playerpoints", "points", "pp" -> PLAYER_POINTS;
            default -> VAULT;
        };
    }

    /**
     * Checks if this price type is valid for item-trade mode.
     */
    public boolean isValidForItemMode() {
        return this == ITEM || this == EXP;
    }

    /**
     * Checks if this price type is valid for vault mode.
     */
    public boolean isValidForVaultMode() {
        return this == VAULT || this == EXP || this == PLAYER_POINTS;
    }

    /**
     * Gets the default price type for the given trade mode.
     */
    public static PriceType defaultFor(TradeMode tradeMode) {
        return tradeMode == TradeMode.ITEM ? ITEM : VAULT;
    }
}

