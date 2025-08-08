package com.github.javanti.lunaGrant.util;

import lombok.NonNull;
import org.bukkit.command.CommandSender;

import java.util.List;

public final class SimpleUtil {
    private SimpleUtil() {}

    public static long parseCooldown(@NonNull String input) {
        if (input.isBlank()) {
            throw new RuntimeException("Cooldown cannot be empty");
        }

        if (!isValidCooldownFormat(input)) {
            throw new IllegalArgumentException("Invalid cooldown format");
        }

        long l = Long.parseLong(input.replaceAll("[^0-9]", ""));
        if (input.endsWith("s")) return l;
        else if (input.endsWith("m")) return l * 60;
        else if (input.endsWith("h")) return l * 60 * 60;
        else if (input.endsWith("d")) return l * 24 * 60 * 60;
        else if (input.endsWith("w")) return l * 7 * 24 * 60 * 60;
        else if (input.endsWith("month")) return l * 30 * 24 * 60 * 60;
        else return l;
    }

    public static String parseTime(long input, @NonNull String format) {
        int placeholders = format.split("%s").length - 1;
        if(placeholders == 6){
            return String.format(format, input / 2592000, (input % 2592000) / 604800, (input % 604800) / 86400, (input % 86400) / 3600, (input % 3600) / 60, input % 60);
        }
        if(placeholders == 5){
            return String.format(format, input / 604800, (input % 604800) / 86400, (input % 86400) / 3600, (input % 3600) / 60, input % 60);
        }
        if(placeholders == 4){
            return String.format(format, input / 86400, (input % 86400) / 3600, (input % 3600) / 60, input % 60);
        }
        if(placeholders == 3){
            return String.format(format, input / 3600, (input % 3600) / 60, input % 60);
        }
        if(placeholders == 2){
            return String.format(format, input / 60, input % 60);
        }
        if(placeholders == 1){
            return String.format(format, input);
        }
        return "Invalid format";
    }


    public static boolean isValidCooldownFormat(@NonNull String input) {
        if (input.isBlank()) return false;

        String numberPart = input.replaceAll("[^0-9]", "");
        String unitPart = input.replaceAll("[0-9]", "");

        return !numberPart.isEmpty() && isValidUnit(unitPart) && input.equals(numberPart + unitPart);
    }

    private static boolean isValidUnit(String unit) {
        return unit.equals("s") || unit.equals("m") || unit.equals("h") ||
                unit.equals("d") || unit.equals("w") || unit.equals("month");
    }

    public static void sendMessage(@NonNull CommandSender sender, @NonNull List<String> message) {
        ColorUtilities.toColorText(message).forEach(sender::sendMessage);
    }
}
