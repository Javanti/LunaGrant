package com.github.javanti.lunaGrant.module;

import com.github.javanti.lunaGrant.util.ConfigFile;
import com.github.javanti.lunaGrant.util.Cooldown;
import lombok.Getter;
import lombok.NonNull;

import java.util.Objects;

public class PlayerGroup {
    private final @NonNull String playerName;
    @Getter
    private final @NonNull GroupSettings settings;
    private final ConfigFile dataFile;
    @Getter
    private int currentCount;
    private final Cooldown cooldownExecutor;

    public PlayerGroup(@NonNull String playerName, @NonNull GroupSettings settings, @NonNull ConfigFile dataFile, @NonNull Cooldown cooldownExecutor) {
        this.playerName = playerName;
        this.settings = settings;
        this.dataFile = dataFile;
        currentCount = settings.maxCount();
        this.cooldownExecutor = cooldownExecutor;
    }

    public PlayerGroup(@NonNull String playerName, @NonNull GroupSettings settings, Integer count, Long cooldown, @NonNull ConfigFile dataFile, @NonNull Cooldown cooldownExecutor) {
        this(playerName, settings,dataFile,cooldownExecutor);
        if(count != null &&cooldown != null){
            this.currentCount = count;
            if(cooldownExecutor.isNotHasCooldown(playerName+"."+settings.getFullName())) cooldownExecutor.setCooldown(playerName+"."+settings.getFullName(),cooldown);
        }


    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PlayerGroup that = (PlayerGroup) o;
        return Objects.equals(playerName, that.playerName) && Objects.equals(settings, that.settings);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, settings);
    }

    public boolean isActive() {
        // Проверяем активность привилегии по состоянию кд
        return cooldownExecutor.isNotHasCooldown(playerName + "." + settings.getFullName());
    }



    public void distractCount() {
        currentCount = Math.max(0, currentCount - 1);
        dataFile.getConfig().set(playerName + "." + settings.getFullName() + ".count", currentCount);

        // Если счетчик достиг нуля, активируем таймер
        if (currentCount == 0) {
            long cooldownTime = settings.cooldown();  // Получаем время кд из настроек
            cooldownExecutor.setCooldown(playerName + "." + settings.getFullName(), cooldownTime);  // Устанавливаем таймер
            dataFile.getConfig().set(playerName + "." + settings.getFullName() + ".cooldown", cooldownTime);  // Сохраняем в файл
        }

        dataFile.saveConfig();  // Сохраняем изменения в файл
    }


    public long getCooldown(){
        update();
        return cooldownExecutor.getCooldown(playerName+"."+settings.getFullName());


    }

    public void update() {
        if (cooldownExecutor.isNotHasCooldown(playerName + "." + settings.getFullName())) {
            // Если кд нет, сбрасываем счетчик
            currentCount = settings.maxCount();  // Возвращаем в исходное состояние
            dataFile.getConfig().set(playerName + "." + settings.getFullName() + ".count", currentCount);
            dataFile.saveConfig();
            return;
        }
        // Если кд активен, обновляем данные
        long currentCooldown = cooldownExecutor.getCooldown(playerName + "." + settings.getFullName());
        dataFile.getConfig().set(playerName + "." + settings.getFullName() + ".cooldown", currentCooldown);
        dataFile.saveConfig();
    }

    public void saveData(){
        dataFile.getConfig().set(playerName+"."+settings.getFullName()+".cooldown",getCooldown());
        dataFile.getConfig().set(playerName+"."+settings.getFullName()+".count",currentCount);
        dataFile.saveConfig();
    }
}

