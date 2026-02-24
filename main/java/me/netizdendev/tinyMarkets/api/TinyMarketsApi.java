package me.netizdendev.tinyMarkets.api;

import me.netizdendev.tinyMarkets.model.Shop;
import org.bukkit.Location;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * Public, implementation-agnostic API for TinyMarkets.
 *
 * <p>Access via {@link TinyMarketsProvider#get()}.</p>
 */
public interface TinyMarketsApi {

    Collection<Shop> getAllShops();

    Optional<Shop> getShopById(long shopId);

    Optional<Shop> getShopAt(Location location);

    Collection<Shop> getShopsByOwner(UUID ownerUuid);

    int getShopCount(UUID ownerUuid);

    boolean isShop(Location location);

    String getVersion();
}
