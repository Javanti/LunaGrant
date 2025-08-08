package com.github.javanti.lunaGrant.util;

import lombok.NonNull;

import java.util.HashMap;
import java.util.Locale;

import static java.lang.System.currentTimeMillis;

public final class Cooldown {
    private final HashMap<String, Long> cooldownMap;

    public Cooldown(){
         cooldownMap = new HashMap<>();
    }


    public void setCooldown(@NonNull String key, long second) {
        cooldownMap.put(key.toLowerCase(Locale.ENGLISH), currentTimeMillis() + second * 1000L);
    }

    public boolean isNotHasCooldown(@NonNull String key) {
        return cooldownMap.getOrDefault(key.toLowerCase(Locale.ENGLISH), 0L) <= currentTimeMillis();
    }

    public long getCooldown(@NonNull String key) {
        return (cooldownMap.getOrDefault(key.toLowerCase(Locale.ENGLISH), -1L) - currentTimeMillis()) / 1000L;
    }

    public void reset(@NonNull String key) {
        cooldownMap.remove(key.toLowerCase(Locale.ENGLISH));
    }
}
