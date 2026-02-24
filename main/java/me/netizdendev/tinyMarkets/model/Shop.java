package me.netizdendev.tinyMarkets.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public final class Shop {
    private final long id;
    private UUID ownerUuid;
    private String ownerName;

    private String world;
    private int x, y, z;
    private BlockFace face;

    private ShopMode mode;
    private boolean active;
    private boolean alertEnabled;
    private boolean previewEnabled = true; // Whether the floating item preview is shown
    private boolean notifyOnSale = false; // Whether to notify owner when someone buys from this shop
    private transient boolean beingEdited = false; // Whether the owner is currently editing this shop (not persisted)

    private ItemKey itemKey;
    private ItemStack itemTemplate;
    private double price;

    // Item trading mode fields
    private TradeMode tradeMode = TradeMode.VAULT; // How this shop processes transactions
    private PriceType priceType = PriceType.VAULT; // What currency/resource is used for pricing
    private ItemKey paymentItemKey; // The item type accepted as payment (for ITEM/HYBRID mode)
    private ItemStack paymentItemTemplate; // Full template of payment item (for NBT matching)
    private int paymentAmount; // How many payment items per unit of sold item
    private int salesStock; // Storage for received payment items from trades (only for ITEM mode)
    private int expStock; // Storage for received XP from trades (only for EXP price type)
    private int playerPointsStock; // Storage for received PlayerPoints from trades (only for PLAYER_POINTS price type)

    private int stock;
    private int stockCapacity;

    private double moneyMade;
    private long itemsSold;
    private long purchases;

    private long createdAt;
    private long lastRestocked;

    // Hologram display settings
    private boolean hologramEnabled = false;
    private HologramMode hologramMode = HologramMode.ITEM_TYPE;
    private String hologramCustomText = "";

    public Shop(long id) {
        this.id = id;
    }

    public long id() { return id; }

    public UUID ownerUuid() { return ownerUuid; }
    public void ownerUuid(UUID v) { ownerUuid = v; }
    public String ownerName() { return ownerName; }
    public void ownerName(String v) { ownerName = v; }

    public String world() { return world; }
    public void world(String v) { world = v; }
    public int x() { return x; }
    public int y() { return y; }
    public int z() { return z; }
    public void xyz(int x, int y, int z) { this.x=x; this.y=y; this.z=z; }

    public BlockFace face() { return face; }
    public void face(BlockFace v) { face = v; }

    public ShopMode mode() { return mode; }
    public void mode(ShopMode v) { mode = v; }

    public boolean active() { return active; }
    public void active(boolean v) { active = v; }

    public boolean alertEnabled() { return alertEnabled; }
    public void alertEnabled(boolean v) { alertEnabled = v; }

    public boolean previewEnabled() { return previewEnabled; }
    public void previewEnabled(boolean v) { previewEnabled = v; }

    public boolean notifyOnSale() { return notifyOnSale; }
    public void notifyOnSale(boolean v) { notifyOnSale = v; }

    public boolean beingEdited() { return beingEdited; }
    public void beingEdited(boolean v) { beingEdited = v; }

    public ItemKey itemKey() { return itemKey; }
    public void itemKey(ItemKey v) { itemKey = v; }

    /**
     * Full template ItemStack for previews and packet-based shop displays.
     * Amount is ignored (a copy is used with the requested amount).
     */
    public ItemStack itemTemplate() { return itemTemplate; }
    public void itemTemplate(ItemStack v) { itemTemplate = v; }

    public double price() { return price; }
    public void price(double v) { price = v; }

    // Item trading mode getters/setters
    public TradeMode tradeMode() { return tradeMode; }
    public void tradeMode(TradeMode v) {
        tradeMode = v != null ? v : TradeMode.VAULT;
        // Set default price type if not compatible
        if (priceType == null || !isPriceTypeValidForCurrentMode()) {
            priceType = PriceType.defaultFor(tradeMode);
        }
    }

    public PriceType priceType() { return priceType != null ? priceType : PriceType.VAULT; }
    public void priceType(PriceType v) { priceType = v != null ? v : PriceType.VAULT; }

    /**
     * Checks if the current price type is valid for the current trade mode.
     */
    public boolean isPriceTypeValidForCurrentMode() {
        if (priceType == null) return true;
        if (usesItemTrading()) {
            return priceType.isValidForItemMode();
        } else {
            return priceType.isValidForVaultMode();
        }
    }

    public ItemKey paymentItemKey() { return paymentItemKey; }
    public void paymentItemKey(ItemKey v) { paymentItemKey = v; }

    public ItemStack paymentItemTemplate() { return paymentItemTemplate; }
    public void paymentItemTemplate(ItemStack v) { paymentItemTemplate = v; }

    public int paymentAmount() { return paymentAmount; }
    public void paymentAmount(int v) { paymentAmount = Math.max(0, v); }

    /**
     * Gets the sales stock (payment items received from trades, for ITEM mode).
     */
    public int salesStock() { return salesStock; }

    /**
     * Sets the sales stock (payment items received from trades).
     */
    public void salesStock(int v) { salesStock = Math.max(0, v); }

    /**
     * Gets the XP stock (XP received from trades, for EXP price type).
     */
    public int expStock() { return expStock; }

    /**
     * Sets the XP stock (XP received from trades).
     */
    public void expStock(int v) { expStock = Math.max(0, v); }

    /**
     * Gets the PlayerPoints stock (points received from trades, for PLAYER_POINTS price type).
     */
    public int playerPointsStock() { return playerPointsStock; }

    /**
     * Sets the PlayerPoints stock (points received from trades).
     */
    public void playerPointsStock(int v) { playerPointsStock = Math.max(0, v); }

    /**
     * Checks if this shop has any pending sales stock (items, XP, or PlayerPoints).
     * This affects whether the shop can be deleted or have its price type changed.
     */
    public boolean hasPendingSalesStock() {
        return salesStock > 0 || expStock > 0 || playerPointsStock > 0;
    }

    /**
     * Gets the total "sales stock" value for display purposes.
     * Returns the relevant stock based on price type.
     */
    public int getRelevantSalesStock() {
        return switch (priceType()) {
            case ITEM -> salesStock;
            case EXP -> expStock;
            case PLAYER_POINTS -> playerPointsStock;
            default -> 0; // VAULT doesn't store - money goes directly to player
        };
    }

    /**
     * Checks if this shop uses item-based trading.
     */
    public boolean usesItemTrading() {
        return tradeMode == TradeMode.ITEM || (tradeMode == TradeMode.HYBRID && paymentItemKey != null);
    }

    /**
     * Checks if this shop uses vault-based trading.
     */
    public boolean usesVaultTrading() {
        return tradeMode == TradeMode.VAULT || (tradeMode == TradeMode.HYBRID && paymentItemKey == null);
    }

    /**
     * Gets a display string for the price (either currency, items, exp, or playerpoints).
     */
    public String priceDisplay() {
        PriceType pt = priceType();

        if (pt == PriceType.EXP) {
            return (int) price + " XP";
        } else if (pt == PriceType.PLAYER_POINTS) {
            return (int) price + " Points";
        } else if (usesItemTrading() && paymentItemKey != null && pt == PriceType.ITEM) {
            String itemName = paymentItemKey.nameMiniMessage();
            if (itemName == null || itemName.isBlank()) {
                itemName = paymentItemKey.material().name().toLowerCase().replace('_', ' ');
            }
            return paymentAmount + "x " + itemName;
        } else {
            return String.format("%.2f$", price);
        }
    }

    public int stock() { return stock; }

    /**
     * Sets the stock amount. Will be clamped to 0 <= stock <= stockCapacity.
     */
    public void stock(int v) {
        stock = Math.max(0, Math.min(v, stockCapacity > 0 ? stockCapacity : Integer.MAX_VALUE));
    }

    /**
     * Sets stock without clamping (use only when loading from database or when capacity hasn't been set yet).
     */
    public void stockUnclamped(int v) {
        stock = Math.max(0, v);
    }

    public int stockCapacity() { return stockCapacity; }
    public void stockCapacity(int v) { stockCapacity = Math.max(1, v); }

    /**
     * Returns how much more stock can be added.
     */
    public int remainingCapacity() {
        return Math.max(0, stockCapacity - stock);
    }

    /**
     * Checks if the shop is at full capacity.
     */
    public boolean isFull() {
        return stock >= stockCapacity;
    }

    public double moneyMade() { return moneyMade; }
    public void moneyMade(double v) { moneyMade = v; }

    public long itemsSold() { return itemsSold; }
    public void itemsSold(long v) { itemsSold = v; }

    public long purchases() { return purchases; }
    public void purchases(long v) { purchases = v; }

    public long createdAt() { return createdAt; }
    public void createdAt(long v) { createdAt = v; }

    public long lastRestocked() { return lastRestocked; }
    public void lastRestocked(long v) { lastRestocked = v; }

    // Hologram settings
    public boolean hologramEnabled() { return hologramEnabled; }
    public void hologramEnabled(boolean v) { hologramEnabled = v; }

    public HologramMode hologramMode() { return hologramMode != null ? hologramMode : HologramMode.ITEM_TYPE; }
    public void hologramMode(HologramMode v) { hologramMode = v != null ? v : HologramMode.ITEM_TYPE; }

    public String hologramCustomText() { return hologramCustomText != null ? hologramCustomText : ""; }
    public void hologramCustomText(String v) { hologramCustomText = v != null ? v : ""; }

    /**
     * Cycles to the next hologram mode.
     */
    public void cycleHologramMode() {
        HologramMode[] modes = HologramMode.values();
        int nextIdx = (hologramMode().ordinal() + 1) % modes.length;
        hologramMode(modes[nextIdx]);
    }

    public Location location() {
        var w = Bukkit.getWorld(world);
        return w == null ? null : new Location(w, x, y, z);
    }

    public String locKey() {
        return world + ":" + x + ":" + y + ":" + z;
    }
}
