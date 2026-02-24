package me.netizdendev.tinyMarkets.model;

public enum ShopMode {
    SELL,
    BUY;

    public static ShopMode fromPriceString(String s) {
        if (s == null) return SELL;
        return s.trim().toUpperCase().startsWith("B") ? BUY : SELL;
    }
}
