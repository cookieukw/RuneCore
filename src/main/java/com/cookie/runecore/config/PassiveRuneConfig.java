package com.cookie.runecore.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * RuneCore configuration stored in the plugin data directory.
 * <p>
 * The file is created with defaults on first load. {@code maxPassiveRunes} limits how many
 * distinct RuneCore passive runes apply at once; AbilitySlots passives take priority over
 * passives carried in the RuneBag.
 */
public final class PassiveRuneConfig {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "runecore-config.json";
    public static final int DEFAULT_MAX_PASSIVE_RUNES = 8;
    /** A practical ceiling for the config; the RuneBag itself holds 50 slots. */
    public static final int MAX_PASSIVE_RUNES_LIMIT = 50;

    private static Path configFile;
    private static Data current = new Data();

    private PassiveRuneConfig() {}

    public static synchronized void load(Path dataDirectory) {
        if (dataDirectory == null) {
            LOG.warning("[RuneCore] Plugin data directory unavailable; using default passive rune limit.");
            current = new Data();
            return;
        }

        configFile = dataDirectory.resolve(FILE_NAME);
        try {
            Files.createDirectories(dataDirectory);
            if (!Files.exists(configFile)) {
                current = new Data();
                save();
                LOG.info("[RuneCore] Created config file: " + configFile);
                return;
            }

            String json = Files.readString(configFile, StandardCharsets.UTF_8);
            Data loaded = GSON.fromJson(json, Data.class);
            if (loaded == null) loaded = new Data();
            loaded.maxPassiveRunes = sanitize(loaded.maxPassiveRunes);
            current = loaded;
            LOG.info("[RuneCore] Loaded config: " + configFile + " (maxPassiveRunes=" + current.maxPassiveRunes + ")");
        } catch (Exception e) {
            current = new Data();
            LOG.warning("[RuneCore] Failed to read " + FILE_NAME + ", keeping defaults: " + e);
        }
    }

    public static int getMaxPassiveRunes() {
        return current.maxPassiveRunes;
    }

    public static Path getConfigFile() {
        return configFile;
    }

    public static int sanitize(int raw) {
        if (raw < 0) return 0;
        return Math.min(raw, MAX_PASSIVE_RUNES_LIMIT);
    }

    private static void save() {
        if (configFile == null) return;
        try {
            Files.writeString(configFile, GSON.toJson(current), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.warning("[RuneCore] Failed to write " + FILE_NAME + ": " + e);
        }
    }

    private static final class Data {
        int maxPassiveRunes = DEFAULT_MAX_PASSIVE_RUNES;
    }
}
