package me.netizdendev.tinyMarkets.model;

/**
 * Defines how a shop processes transactions.
 *
 * VAULT - Traditional currency-based trading via Vault economy
 * ITEM - Item-for-item trading (barter system)
 * HYBRID - Players can choose either vault or item trading
 */
public enum TradeMode {
    VAULT("vault"),
    ITEM("item"),
    HYBRID("hybrid");

    private final String configKey;

    TradeMode(String configKey) {
        this.configKey = configKey;
    }

    public String configKey() {
        return configKey;
    }

    /**
     * Parses a TradeMode from a config string.
     * Defaults to VAULT if not recognized.
     */
    public static TradeMode fromString(String s) {
        if (s == null || s.isBlank()) return VAULT;
        return switch (s.toLowerCase().trim()) {
            case "item" -> ITEM;
            case "hybrid" -> HYBRID;
            default -> VAULT;
        };
    }

    /**
     * Checks if this mode supports item-based trading.
     */
    public boolean supportsItemTrading() {
        return this == ITEM || this == HYBRID;
    }

    /**
     * Checks if this mode supports vault-based trading.
     */
    public boolean supportsVaultTrading() {
        return this == VAULT || this == HYBRID;
    }
}

