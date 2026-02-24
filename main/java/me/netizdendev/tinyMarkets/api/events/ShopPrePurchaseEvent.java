package me.netizdendev.tinyMarkets.api.events;

import me.netizdendev.tinyMarkets.model.Shop;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called before a player purchases items from a shop.
 * Cancelling this event will prevent the purchase.
 */
public class ShopPrePurchaseEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player buyer;
    private final Shop shop;
    private final int amount;
    private double totalPrice;
    private boolean cancelled;
    private String cancelReason;

    public ShopPrePurchaseEvent(@NotNull Player buyer, @NotNull Shop shop, int amount, double totalPrice) {
        this.buyer = buyer;
        this.shop = shop;
        this.amount = amount;
        this.totalPrice = totalPrice;
    }

    @NotNull public Player getBuyer() { return buyer; }
    @NotNull public Shop getShop() { return shop; }
    public int getAmount() { return amount; }
    public double getTotalPrice() { return totalPrice; }

    public void setTotalPrice(double totalPrice) {
        if (totalPrice < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.totalPrice = totalPrice;
    }

    public double getPricePerItem() { return amount > 0 ? totalPrice / amount : 0; }
    @NotNull public java.util.UUID getShopOwner() { return shop.ownerUuid(); }
    @NotNull public String getShopOwnerName() { return shop.ownerName(); }

    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    @Nullable public String getCancelReason() { return cancelReason; }
    public void setCancelReason(@Nullable String reason) { this.cancelReason = reason; }

    @Override @NotNull public HandlerList getHandlers() { return HANDLERS; }
    @NotNull public static HandlerList getHandlerList() { return HANDLERS; }
}
