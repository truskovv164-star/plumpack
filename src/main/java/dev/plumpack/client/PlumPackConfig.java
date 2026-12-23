package dev.plumpack.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Persists PlumPack module and visual settings between game launches. */
public final class PlumPackConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("plumpack.properties");

    private PlumPackConfig() {}

    public static void load() {
        Properties p = new Properties();
        if (Files.isRegularFile(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                p.load(reader);
            } catch (IOException e) {
                PlumPackClient.LOGGER.warn("Could not read PlumPack config", e);
            }
        }

        PlumPackFeatures.optimizer = Boolean.parseBoolean(p.getProperty("optimizer", "false"));
        PlumPackFeatures.fpsBoost = Boolean.parseBoolean(p.getProperty("fpsBoost", "false"));
        PlumPackFeatures.targetEsp = Boolean.parseBoolean(p.getProperty("targetEsp", "true"));
        PlumPackFeatures.coordinates = Boolean.parseBoolean(p.getProperty("coordinates", "true"));
        PlumPackFeatures.fpsHud = Boolean.parseBoolean(p.getProperty("fpsHud", "true"));
        PlumPackFeatures.purpleSky = Boolean.parseBoolean(p.getProperty("purpleSky", "false"));
        PlumPackFeatures.hitboxes = Boolean.parseBoolean(p.getProperty("hitboxes", "false"));
        PlumPackFeatures.targetEspColor = readInt(p, "targetEspColor", 0xB36BFF);
        PlumPackFeatures.hitboxColor = readInt(p, "hitboxColor", 0x35D9FF);
        PlumPackFeatures.hitboxFillAlpha = Math.max(0.0F, Math.min(1.0F, readFloat(p, "hitboxFillAlpha", 0.18F)));
        PlumPackFeatures.aspectRatio = Math.max(1.12, Math.min(1.87, readDouble(p, "aspectRatio", 1.78)));
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("optimizer", Boolean.toString(PlumPackFeatures.optimizer));
        p.setProperty("fpsBoost", Boolean.toString(PlumPackFeatures.fpsBoost));
        p.setProperty("targetEsp", Boolean.toString(PlumPackFeatures.targetEsp));
        p.setProperty("coordinates", Boolean.toString(PlumPackFeatures.coordinates));
        p.setProperty("fpsHud", Boolean.toString(PlumPackFeatures.fpsHud));
        p.setProperty("purpleSky", Boolean.toString(PlumPackFeatures.purpleSky));
        p.setProperty("hitboxes", Boolean.toString(PlumPackFeatures.hitboxes));
        p.setProperty("targetEspColor", Integer.toHexString(PlumPackFeatures.targetEspColor));
        p.setProperty("hitboxColor", Integer.toHexString(PlumPackFeatures.hitboxColor));
        p.setProperty("hitboxFillAlpha", Float.toString(PlumPackFeatures.hitboxFillAlpha));
        p.setProperty("aspectRatio", Double.toString(PlumPackFeatures.aspectRatio));

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                p.store(writer, "PlumPack client settings");
            }
        } catch (IOException e) {
            PlumPackClient.LOGGER.warn("Could not save PlumPack config", e);
        }
    }

    private static int readInt(Properties p, String key, int fallback) {
        try {
            return Integer.parseUnsignedInt(p.getProperty(key, Integer.toHexString(fallback)), 16);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static float readFloat(Properties p, String key, float fallback) {
        try { return Float.parseFloat(p.getProperty(key, Float.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static double readDouble(Properties p, String key, double fallback) {
        try { return Double.parseDouble(p.getProperty(key, Double.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }
}
