
package com.github.javanti.lunaGrant.util;

import lombok.Getter;
import lombok.NonNull;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Objects;

public class PersistLocationData {

    private final Location blockLocation;
    private final NamespacedKey key;
    @Getter
    private final String locationKey;
    @NonNull
    private final JavaPlugin plugin;

    public PersistLocationData(@NonNull Location location, @NonNull JavaPlugin plugin) {
        if (location.getWorld() == null) {
            throw new IllegalArgumentException("Location's world cannot be null.");
        }
        this.plugin = plugin;
        this.blockLocation = location;
        this.locationKey = generateLocationKey(location);
        this.key = new NamespacedKey(plugin, locationKey);
    }

    public <T, Z> void set(@NonNull PersistentDataType<T, Z> dataType, @NonNull Z value) {
        getPersistentDataContainer().set(key, dataType, value);
    }

    public <T, Z> void set(@NonNull String keySuffix, @NonNull PersistentDataType<T, Z> dataType, @NonNull Z value) {
        getPersistentDataContainer().set(getNamespacedKey(keySuffix), dataType, value);
    }

    public <T, Z> Z get(@NonNull PersistentDataType<T, Z> dataType) {
        return getPersistentDataContainer().get(key, dataType);
    }

    public <T, Z> Z get(@NonNull String keySuffix, @NonNull PersistentDataType<T, Z> dataType) {
        return getPersistentDataContainer().get(getNamespacedKey(keySuffix), dataType);
    }

    public <T, Z> void remove(@NonNull PersistentDataType<T, Z> dataType) {
        PersistentDataContainer container = getPersistentDataContainer();
        if (container.has(key, dataType)) {
            container.remove(key);
        }
    }

    public <T, Z> void remove(@NonNull String keySuffix, @NonNull PersistentDataType<T, Z> dataType) {
        PersistentDataContainer container = getPersistentDataContainer();
        NamespacedKey namespacedKey = getNamespacedKey(keySuffix);
        if (container.has(namespacedKey, dataType)) {
            container.remove(namespacedKey);
        }
    }

    public <T, Z> boolean has(@NonNull PersistentDataType<T, Z> dataType) {
        return getPersistentDataContainer().has(key, dataType);
    }

    public <T, Z> boolean has(@NonNull String keySuffix, @NonNull PersistentDataType<T, Z> dataType) {
        return getPersistentDataContainer().has(getNamespacedKey(keySuffix), dataType);
    }

    private NamespacedKey getNamespacedKey(String keySuffix) {
        return new NamespacedKey(plugin,locationKey+"_"+keySuffix);
    }

    private static String sanitizeKey(String key) {
        return key.toLowerCase(Locale.ENGLISH).replaceAll("[^a-zA-Z0-9._/-]", "_");
    }

    public static String generateLocationKey(@NonNull Location blockLocation) {
        return "location_key_" + blockLocation.getBlockX() + "_" +
                blockLocation.getBlockY() + "_" +
                blockLocation.getBlockZ() + "_" +
                sanitizeKey(Objects.requireNonNull(blockLocation.getWorld()).getName());
    }

    public static String generateLocationKey(@NonNull Location blockLocation, @NonNull String suffix) {
        return generateLocationKey(blockLocation) + "_" + sanitizeKey(suffix);
    }

    private PersistentDataContainer getPersistentDataContainer() {
        return blockLocation.getChunk().getPersistentDataContainer();
    }
}
