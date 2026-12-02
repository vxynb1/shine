package dev.shineclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.shineclient.ShineClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ShineConfig config;

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("shineclient.json");
    }

    public static void load() {
        Path path = getConfigPath();
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                ShineConfig parsed = GSON.fromJson(json, ShineConfig.class);
                if (parsed != null) {
                    config = parsed;
                    config.ensureDefaultOutfits();
                    return;
                }
            } catch (IOException | RuntimeException e) {
                ShineClient.LOGGER.warn("Failed to read shineclient.json, recreating default config", e);
            }
        }
        config = new ShineConfig();
        config.ensureDefaultOutfits();
        save();
    }

    public static void save() {
        if (config == null) {
            config = new ShineConfig();
        }
        config.ensureDefaultOutfits();
        Path path = getConfigPath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (IOException e) {
            ShineClient.LOGGER.error("Failed to save shineclient.json", e);
        }
    }

    public static ShineConfig getConfig() {
        if (config == null) {
            load();
        }
        return config;
    }
}
