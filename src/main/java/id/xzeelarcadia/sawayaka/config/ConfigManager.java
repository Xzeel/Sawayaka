/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Sawayaka. GPL 3.0 Licensed.
 * Inspired by Subtle Effects by MincraftEinstein.
 * Inspired by Aurae! by Team Chorus.
 */

package id.xzeelarcadia.sawayaka.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("Sawayaka");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private SawayakaConfig config = new SawayakaConfig();

    public ConfigManager(Path file) {
        this.file = file;
    }

    public SawayakaConfig config() {
        return config;
    }

    public boolean load() {
        if (Files.notExists(file)) {
            config = new SawayakaConfig();
            save();
            return true;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            SawayakaConfig loaded = GSON.fromJson(reader, SawayakaConfig.class);
            config = loaded == null ? new SawayakaConfig() : loaded;
            config.sanitize();
            return true;
        } catch (IOException | JsonParseException exception) {
            LOGGER.warn("Could not read {}, keeping current settings", file, exception);
            return false;
        }
    }

    public void save() {
        config.sanitize();
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(config), StandardCharsets.UTF_8);
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            LOGGER.warn("Could not save {}", file, exception);
        }
    }
}
