package com.breadmotion.client.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small, dependency-free configuration stored in config/breadmotion.properties. */
public final class BreadMotionConfig {
    private static final System.Logger LOGGER = System.getLogger("BreadMotion/Config");
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("breadmotion.properties");

    public static volatile boolean enabled = true;
    public static volatile boolean walkingMotion = true;
    public static volatile boolean idleMotion = true;
    public static volatile boolean itemPoses = true;
    public static volatile boolean useMotion = true;
    public static volatile float intensity = 1.0F;

    private BreadMotionConfig() {
    }

    public static void load() {
        Properties properties = new Properties();
        if (Files.exists(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                properties.load(reader);
            } catch (IOException exception) {
                LOGGER.log(System.Logger.Level.WARNING,
                        "Could not read Bread Motion config; defaults will be used.", exception);
            }
        }

        enabled = readBoolean(properties, "enabled", true);
        walkingMotion = readBoolean(properties, "walkingMotion", true);
        idleMotion = readBoolean(properties, "idleMotion", true);
        itemPoses = readBoolean(properties, "itemPoses", true);
        useMotion = readBoolean(properties, "useMotion", true);
        intensity = clamp(readFloat(properties, "intensity", 1.0F), 0.0F, 1.5F);

        if (!Files.exists(FILE)) {
            saveDefaults();
        }
    }

    private static boolean readBoolean(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        return value == null ? fallback : Boolean.parseBoolean(value.trim());
    }

    private static float readFloat(Properties properties, String key, float fallback) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Float.parseFloat(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static void saveDefaults() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("walkingMotion", Boolean.toString(walkingMotion));
        properties.setProperty("idleMotion", Boolean.toString(idleMotion));
        properties.setProperty("itemPoses", Boolean.toString(itemPoses));
        properties.setProperty("useMotion", Boolean.toString(useMotion));
        properties.setProperty("intensity", Float.toString(intensity));

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "Bread Motion settings. Restart Minecraft after editing.");
            }
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING,
                    "Could not create Bread Motion config file.", exception);
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
