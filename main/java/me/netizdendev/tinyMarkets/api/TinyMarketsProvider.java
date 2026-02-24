package me.netizdendev.tinyMarkets.api;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.Optional;

/**
 * Entry point for consumers.
 *
 * <p>TinyMarkets registers {@link TinyMarketsApi} as a Bukkit service when enabled.</p>
 */
public final class TinyMarketsProvider {

    private TinyMarketsProvider() {}

    public static Optional<TinyMarketsApi> get() {
        RegisteredServiceProvider<TinyMarketsApi> rsp =
                Bukkit.getServicesManager().getRegistration(TinyMarketsApi.class);
        return rsp == null ? Optional.empty() : Optional.ofNullable(rsp.getProvider());
    }

    public static boolean isAvailable() {
        return get().isPresent();
    }
}
