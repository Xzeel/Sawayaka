/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import id.xzeelarcadia.sawayaka.config.ConfigManager;
import id.xzeelarcadia.sawayaka.config.Language;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.jspecify.annotations.Nullable;
import org.slf4j.LoggerFactory;

public final class Localizer {
    private final ConfigManager configs;
    private final Map<String, String> entries = new HashMap<>();
    private @Nullable Language loaded;

    public Localizer(ConfigManager configs) {
        this.configs = configs;
    }

    public void invalidate() {
        loaded = null;
    }

    public MutableComponent text(String key, Object... arguments) {
        Language language = configs.config().language;
        if (language != loaded) {
            load(language);
        }
        String template = entries.get(key);
        if (template == null) {
            return Component.translatable(key, arguments);
        }
        return Component.literal(arguments.length == 0 ? template : String.format(Locale.ROOT, template, arguments));
    }

    private void load(Language language) {
        entries.clear();
        merge(Language.ENGLISH.code());
        if (language != Language.ENGLISH) {
            merge(language.code());
        }
        loaded = language;
    }

    private void merge(String code) {
        Identifier id = Identifier.fromNamespaceAndPath("sawayaka", "lang/" + code + ".json");
        for (Resource resource : Minecraft.getInstance().getResourceManager().getResourceStack(id)) {
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                json.entrySet().forEach(entry -> entries.put(entry.getKey(), entry.getValue().getAsString()));
            } catch (IOException | JsonParseException | IllegalStateException | UnsupportedOperationException exception) {
                LoggerFactory.getLogger("Sawayaka").warn("Skipping invalid language file {}", id, exception);
            }
        }
    }
}
