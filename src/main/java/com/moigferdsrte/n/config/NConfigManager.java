package com.moigferdsrte.n.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.moigferdsrte.n.N;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.loader.api.FabricLoader;

public final class NConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("nr.json");
    private static final AtomicReference<NConfig> CURRENT = new AtomicReference<>(NConfig.defaults());

    private NConfigManager() {
    }

    public static NConfig get() {
        return CURRENT.get();
    }

    public static synchronized void initialize() {
        if (!Files.exists(CONFIG_PATH)) {
            save(NConfig.defaults());
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            NConfig loaded = new NConfig(
                getBoolean(root, "directionalFallLimitEnabled", NConfig.DEFAULT_DIRECTIONAL_FALL_LIMIT_ENABLED),
                getInt(root, "directionalFallLimitSeconds", NConfig.DEFAULT_DIRECTIONAL_FALL_LIMIT_SECONDS)
            );
            CURRENT.set(loaded);
        } catch (Exception exception) {
            N.LOGGER.error("Failed to load {}, using defaults", CONFIG_PATH, exception);
            save(NConfig.defaults());
        }
    }

    public static synchronized void save(final NConfig config) {
        NConfig normalized = new NConfig(
            config.directionalFallLimitEnabled(),
            config.directionalFallLimitSeconds()
        );
        CURRENT.set(normalized);

        Path temporaryPath = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".tmp");
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(temporaryPath, StandardCharsets.UTF_8)) {
                GSON.toJson(toJson(normalized), writer);
            }

            try {
                Files.move(
                    temporaryPath,
                    CONFIG_PATH,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            N.LOGGER.error("Failed to save {}", CONFIG_PATH, exception);
        } finally {
            try {
                Files.deleteIfExists(temporaryPath);
            } catch (IOException exception) {
                N.LOGGER.warn("Failed to remove temporary config file {}", temporaryPath, exception);
            }
        }
    }

    private static JsonObject toJson(final NConfig config) {
        JsonObject root = new JsonObject();
        root.addProperty("directionalFallLimitEnabled", config.directionalFallLimitEnabled());
        root.addProperty("directionalFallLimitSeconds", config.directionalFallLimitSeconds());
        return root;
    }

    private static boolean getBoolean(final JsonObject root, final String key, final boolean defaultValue) {
        return root.has(key) ? root.get(key).getAsBoolean() : defaultValue;
    }

    private static int getInt(final JsonObject root, final String key, final int defaultValue) {
        return root.has(key) ? root.get(key).getAsInt() : defaultValue;
    }
}
