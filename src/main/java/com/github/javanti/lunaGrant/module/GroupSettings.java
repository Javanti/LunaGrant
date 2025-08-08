package com.github.javanti.lunaGrant.module;

import lombok.NonNull;

import java.util.Objects;

public record GroupSettings(@NonNull String parentGroupName, @NonNull String name, @NonNull String giveCommandFormat, @NonNull String broadcastMessage, int maxCount, long cooldown,@NonNull String displayName) {

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GroupSettings that = (GroupSettings) o;
        return maxCount == that.maxCount && cooldown == that.cooldown && Objects.equals(name, that.name) && Objects.equals(parentGroupName, that.parentGroupName) && Objects.equals(giveCommandFormat, that.giveCommandFormat);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parentGroupName, name, giveCommandFormat, maxCount, cooldown);
    }

    public String getFullName(){
        return parentGroupName +"."+name;    }
}
