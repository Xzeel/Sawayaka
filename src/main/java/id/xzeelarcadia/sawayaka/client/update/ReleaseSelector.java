/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.client.update;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public final class ReleaseSelector {
    private ReleaseSelector() {
    }

    public static List<Release> parse(String body) {
        List<Release> releases = new ArrayList<>();
        try {
            JsonElement root = JsonParser.parseString(body);
            if (!root.isJsonArray()) {
                return releases;
            }
            for (JsonElement element : root.getAsJsonArray()) {
                if (element.isJsonObject()) {
                    JsonObject object = element.getAsJsonObject();
                    String id = string(object, "id");
                    String version = string(object, "version_number");
                    String channel = string(object, "version_type");
                    if (id != null && version != null && channel != null) {
                        releases.add(new Release(id, version, channel));
                    }
                }
            }
        } catch (JsonParseException exception) {
            return List.of();
        }
        return releases;
    }

    public static @Nullable Release newest(List<Release> releases, String current, Set<String> channels) {
        Release best = null;
        String bestVersion = current;
        for (Release release : releases) {
            if (channels.contains(release.channel()) && compare(release.version(), bestVersion) > 0) {
                best = release;
                bestVersion = release.version();
            }
        }
        return best;
    }

    static int compare(String left, String right) {
        String[] first = split(left);
        String[] second = split(right);
        String[] firstNumbers = first[0].split("\\.");
        String[] secondNumbers = second[0].split("\\.");
        for (int index = 0; index < Math.max(firstNumbers.length, secondNumbers.length); index++) {
            int result = number(firstNumbers, index).compareTo(number(secondNumbers, index));
            if (result != 0) {
                return result;
            }
        }
        if (first[1].isEmpty() || second[1].isEmpty()) {
            return Boolean.compare(first[1].isEmpty(), second[1].isEmpty());
        }
        return first[1].compareTo(second[1]);
    }

    private static String[] split(String version) {
        String core = version.startsWith("v") ? version.substring(1) : version;
        int build = core.indexOf('+');
        if (build >= 0) {
            core = core.substring(0, build);
        }
        int suffix = core.indexOf('-');
        return suffix < 0 ? new String[]{core, ""} : new String[]{core.substring(0, suffix), core.substring(suffix + 1)};
    }

    private static BigInteger number(String[] parts, int index) {
        if (index < parts.length && parts[index].matches("\\d+")) {
            return new BigInteger(parts[index]);
        }
        return BigInteger.ZERO;
    }

    private static @Nullable String string(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }
}
