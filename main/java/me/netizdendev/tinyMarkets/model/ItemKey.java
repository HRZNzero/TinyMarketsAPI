package me.netizdendev.tinyMarkets.model;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public final class ItemKey {
    private final Material material;
    private final String nameMiniMessage; // exact, or empty
    private final String enchantsKey; // sorted: key:level;...

    public ItemKey(Material material, String nameMiniMessage, String enchantsKey) {
        this.material = material;
        this.nameMiniMessage = nameMiniMessage == null ? "" : nameMiniMessage;
        this.enchantsKey = enchantsKey == null ? "" : enchantsKey;
    }

    public Material material() { return material; }
    public String nameMiniMessage() { return nameMiniMessage; }
    public String enchantsKey() { return enchantsKey; }

    public static ItemKey from(ItemStack item, String miniMsgName) {
        if (item == null) throw new IllegalArgumentException("item null");
        ItemMeta meta = item.getItemMeta();
        String mmName = miniMsgName == null ? "" : miniMsgName;
        Map<String, Integer> sorted = new TreeMap<>();
        if (meta != null && meta.hasEnchants()) {
            for (Map.Entry<Enchantment, Integer> e : meta.getEnchants().entrySet()) {
                sorted.put(e.getKey().getKey().toString(), e.getValue());
            }
        }
        StringBuilder sb = new StringBuilder();
        for (var e : sorted.entrySet()) {
            if (!sb.isEmpty()) sb.append(";");
            sb.append(e.getKey()).append(":").append(e.getValue());
        }
        return new ItemKey(item.getType(), mmName, sb.toString());
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemKey k)) return false;
        return material == k.material && Objects.equals(nameMiniMessage, k.nameMiniMessage) && Objects.equals(enchantsKey, k.enchantsKey);
    }
    @Override public int hashCode() {
        return Objects.hash(material, nameMiniMessage, enchantsKey);
    }

    public String compact() {
        return material.name() + "|" + nameMiniMessage + "|" + enchantsKey;
    }
}
