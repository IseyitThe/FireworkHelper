package me.seyit.fireworkhelper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FireworkConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("fireworkhelper");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("fireworkhelper.json");

    private static FireworkConfig instance = new FireworkConfig();

    public boolean useOnInventory = false;

    public static FireworkConfig get() {
        return instance;
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        try {
            FireworkConfig loaded = GSON.fromJson(Files.readString(CONFIG_PATH), FireworkConfig.class);
            instance = loaded != null ? loaded : new FireworkConfig();
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Failed to load Firework Helper config, using defaults.", e);
            instance = new FireworkConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException e) {
            LOGGER.warn("Failed to save Firework Helper config.", e);
        }
    }
}
