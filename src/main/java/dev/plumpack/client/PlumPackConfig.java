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
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getGameDir().resolve("Plum Pack");
    private static Path FILE = CONFIG_DIR.resolve("default.cfg");
    private static final Path LEGACY_FILE = FabricLoader.getInstance().getConfigDir().resolve("plumpack.properties");

    private PlumPackConfig() {}

    public static void load() {
        Properties p = new Properties();
        PlumBindManager.clearBinds();
        try {
            Files.createDirectories(CONFIG_DIR);
            if (!Files.exists(FILE) && Files.isRegularFile(LEGACY_FILE)) {
                Files.copy(LEGACY_FILE, FILE);
                PlumPackClient.LOGGER.info("Migrated legacy PlumPack settings to {}", FILE);
            }
        } catch (IOException e) {
            PlumPackClient.LOGGER.warn("Could not prepare Plum Pack config folder", e);
        }
        if (Files.isRegularFile(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                p.load(reader);
            } catch (IOException e) {
                PlumPackClient.LOGGER.warn("Could not read PlumPack config", e);
            }
        }

        for (String property : p.stringPropertyNames()) {
            if (property.startsWith("bind.")) PlumBindManager.loadBind(property.substring(5), p.getProperty(property));
        }

        PlumPackFeatures.optimizer = Boolean.parseBoolean(p.getProperty("optimizer", "false"));
        PlumPackFeatures.clientSounds = Boolean.parseBoolean(p.getProperty("clientSounds", "true"));
        PlumPackFeatures.fpsBoost = Boolean.parseBoolean(p.getProperty("fpsBoost", "false"));
        PlumPackFeatures.freelookHoldMode = Boolean.parseBoolean(p.getProperty("freelookHoldMode", "true"));
        PlumPackFeatures.autoSprint = Boolean.parseBoolean(p.getProperty("autoSprint", "false"));
        PlumPackFeatures.targetEsp = Boolean.parseBoolean(p.getProperty("targetEsp", "true"));
        PlumPackFeatures.coordinates = Boolean.parseBoolean(p.getProperty("coordinates", "true"));
        PlumPackFeatures.fpsHud = Boolean.parseBoolean(p.getProperty("fpsHud", "true"));
        PlumPackFeatures.purpleSky = Boolean.parseBoolean(p.getProperty("purpleSky", "false"));
        PlumPackFeatures.hitboxes = Boolean.parseBoolean(p.getProperty("hitboxes", "false"));
        PlumPackFeatures.triggerBot = Boolean.parseBoolean(p.getProperty("triggerBot", "false"));
        PlumPackFeatures.triggerBotDelayMs = Math.max(0, Math.min(1000, readDecimalInt(p, "triggerBotDelayMs", 120)));
        PlumPackFeatures.triggerBotCritOnly = Boolean.parseBoolean(p.getProperty("triggerBotCritOnly", "true"));
        PlumPackFeatures.triggerBotWhileSprinting = Boolean.parseBoolean(p.getProperty("triggerBotWhileSprinting", "true"));
        PlumPackFeatures.triggerBotRange = Math.max(1.0, Math.min(6.0, readDouble(p, "triggerBotRange", 4.0)));
        PlumPackFeatures.xray = Boolean.parseBoolean(p.getProperty("xray", "false"));
        PlumPackFeatures.xrayDiamond = Boolean.parseBoolean(p.getProperty("xrayDiamond", "true"));
        PlumPackFeatures.xrayIron = Boolean.parseBoolean(p.getProperty("xrayIron", "true"));
        PlumPackFeatures.xraySpawner = Boolean.parseBoolean(p.getProperty("xraySpawner", "true"));
        PlumPackFeatures.xrayChest = Boolean.parseBoolean(p.getProperty("xrayChest", "true"));
        PlumPackFeatures.xrayBarrel = Boolean.parseBoolean(p.getProperty("xrayBarrel", "true"));
        PlumPackFeatures.xrayRange = Math.max(4, Math.min(48, readDecimalInt(p, "xrayRange", 24)));

        PlumPackFeatures.arrayList = Boolean.parseBoolean(p.getProperty("arrayList", "true"));
        PlumPackFeatures.arrayListX = readFloat(p, "arrayListX", -1.0F);
        PlumPackFeatures.arrayListY = readFloat(p, "arrayListY", 8.0F);
        PlumPackFeatures.arrayListScale = Math.max(0.5F, Math.min(2.0F, readFloat(p, "arrayListScale", 1.0F)));
        PlumPackFeatures.chinaHat = Boolean.parseBoolean(p.getProperty("chinaHat", "false"));
        PlumPackFeatures.particles = Boolean.parseBoolean(p.getProperty("particles", "false"));
        PlumPackFeatures.blockOverlay = Boolean.parseBoolean(p.getProperty("blockOverlay", "false"));
        PlumPackFeatures.customCrosshair = Boolean.parseBoolean(p.getProperty("customCrosshair", "false"));
        PlumPackFeatures.crosshairPreset = Math.max(0, Math.min(7, readDecimalInt(p, "crosshairPreset", 0)));
        PlumPackFeatures.itemPhysic = Boolean.parseBoolean(p.getProperty("itemPhysic", "false"));
        PlumPackFeatures.hitColor = Boolean.parseBoolean(p.getProperty("hitColor", "false"));
        PlumPackFeatures.hitColorRgb = readInt(p, "hitColorRgb", 0x55FF55);
        PlumPackFeatures.hitColorAlpha = Math.max(0.0F, Math.min(1.0F, readFloat(p, "hitColorAlpha", 0.65F)));
        PlumPackFeatures.hitColorMode = Math.max(0, Math.min(1, readDecimalInt(p, "hitColorMode", Boolean.parseBoolean(p.getProperty("hitColorArmor", "false")) ? 1 : 0)));
        PlumPackFeatures.fullbright = Boolean.parseBoolean(p.getProperty("fullbright", "false"));
        PlumPackFeatures.worldParticle = Boolean.parseBoolean(p.getProperty("worldParticle", "false"));
        PlumPackFeatures.worldParticleStyle = Math.max(0, Math.min(1, readDecimalInt(p, "worldParticleStyle", 0)));
        PlumPackFeatures.worldParticleAmount = Math.max(1, Math.min(12, readDecimalInt(p, "worldParticleAmount", 3)));
        PlumPackFeatures.hitBubble = Boolean.parseBoolean(p.getProperty("hitBubble", "false"));
        PlumPackFeatures.jumpCircles = Boolean.parseBoolean(p.getProperty("jumpCircles", "false"));
        PlumPackFeatures.hitParticles = Boolean.parseBoolean(p.getProperty("hitParticles", "false"));
        PlumPackFeatures.hitParticleStyle = Math.max(0, Math.min(4, readDecimalInt(p, "hitParticleStyle", 0)));
        PlumPackFeatures.targetEspAnimation = Math.max(0, Math.min(4, readDecimalInt(p, "targetEspAnimation", 0)));
        PlumPackFeatures.targetEspColor = readInt(p, "targetEspColor", 0xB36BFF);
        PlumPackFeatures.hitboxColor = readInt(p, "hitboxColor", 0x35D9FF);
        PlumPackFeatures.hitboxOutlineColor = readInt(p, "hitboxOutlineColor", 0xB36BFF);
        PlumPackFeatures.hitboxOutlineWidth = Math.max(0.5F, Math.min(4.0F, readFloat(p, "hitboxOutlineWidth", 1.5F)));
        PlumPackFeatures.hitboxFillAlpha = Math.max(0.0F, Math.min(1.0F, readFloat(p, "hitboxFillAlpha", 0.18F)));
        // The previous slider only stored a value and never affected rendering.
        // Migrate old configs once to the requested 4:3 stretched default.
        int aspectRatioVersion;
        try { aspectRatioVersion = Integer.parseInt(p.getProperty("aspectRatioVersion", "0")); }
        catch (NumberFormatException ignored) { aspectRatioVersion = 0; }
        double savedAspectRatio = aspectRatioVersion < 1
                ? (4.0 / 3.0)
                : readDouble(p, "aspectRatio", 4.0 / 3.0);
        PlumPackFeatures.aspectRatio = Math.max(1.12, Math.min(1.87, savedAspectRatio));
        PlumPackFeatures.aspectRatioEnabled = Boolean.parseBoolean(p.getProperty("aspectRatioEnabled", "false"));
        PlumPackFeatures.mainHandX = readFloat(p, "mainHandX", 0.0F);
        PlumPackFeatures.mainHandY = readFloat(p, "mainHandY", 0.0F);
        PlumPackFeatures.mainHandScale = clampScale(readFloat(p, "mainHandScale", 1.0F));
        PlumPackFeatures.offHandX = readFloat(p, "offHandX", 0.0F);
        PlumPackFeatures.offHandY = readFloat(p, "offHandY", 0.0F);
        PlumPackFeatures.offHandScale = clampScale(readFloat(p, "offHandScale", 1.0F));
        PlumPackFeatures.fpsHudX = readFloat(p, "fpsHudX", 8.0F);
        PlumPackFeatures.fpsHudY = readFloat(p, "fpsHudY", 8.0F);
        PlumPackFeatures.fpsHudScale = clampScale(readFloat(p, "fpsHudScale", 1.0F));
        PlumPackFeatures.coordinatesHudX = readFloat(p, "coordinatesHudX", 8.0F);
        PlumPackFeatures.coordinatesHudY = readFloat(p, "coordinatesHudY", 30.0F);
        PlumPackFeatures.coordinatesHudScale = clampScale(readFloat(p, "coordinatesHudScale", 1.0F));
    }

    public static void save() {
        Properties p = new Properties();
        PlumBindManager.writeBinds(p);
        p.setProperty("optimizer", Boolean.toString(PlumPackFeatures.optimizer));
        p.setProperty("clientSounds", Boolean.toString(PlumPackFeatures.clientSounds));
        p.setProperty("fpsBoost", Boolean.toString(PlumPackFeatures.fpsBoost));
        p.setProperty("freelookHoldMode", Boolean.toString(PlumPackFeatures.freelookHoldMode));
        p.setProperty("autoSprint", Boolean.toString(PlumPackFeatures.autoSprint));
        p.setProperty("targetEsp", Boolean.toString(PlumPackFeatures.targetEsp));
        p.setProperty("coordinates", Boolean.toString(PlumPackFeatures.coordinates));
        p.setProperty("fpsHud", Boolean.toString(PlumPackFeatures.fpsHud));
        p.setProperty("purpleSky", Boolean.toString(PlumPackFeatures.purpleSky));
        p.setProperty("hitboxes", Boolean.toString(PlumPackFeatures.hitboxes));
        p.setProperty("triggerBot", Boolean.toString(PlumPackFeatures.triggerBot));
        p.setProperty("triggerBotDelayMs", Integer.toString(PlumPackFeatures.triggerBotDelayMs));
        p.setProperty("triggerBotCritOnly", Boolean.toString(PlumPackFeatures.triggerBotCritOnly));
        p.setProperty("triggerBotWhileSprinting", Boolean.toString(PlumPackFeatures.triggerBotWhileSprinting));
        p.setProperty("triggerBotRange", Double.toString(PlumPackFeatures.triggerBotRange));
        p.setProperty("xray", Boolean.toString(PlumPackFeatures.xray));
        p.setProperty("xrayDiamond", Boolean.toString(PlumPackFeatures.xrayDiamond));
        p.setProperty("xrayIron", Boolean.toString(PlumPackFeatures.xrayIron));
        p.setProperty("xraySpawner", Boolean.toString(PlumPackFeatures.xraySpawner));
        p.setProperty("xrayChest", Boolean.toString(PlumPackFeatures.xrayChest));
        p.setProperty("xrayBarrel", Boolean.toString(PlumPackFeatures.xrayBarrel));
        p.setProperty("xrayRange", Integer.toString(PlumPackFeatures.xrayRange));

        p.setProperty("arrayList", Boolean.toString(PlumPackFeatures.arrayList));
        p.setProperty("arrayListX", Float.toString(PlumPackFeatures.arrayListX));
        p.setProperty("arrayListY", Float.toString(PlumPackFeatures.arrayListY));
        p.setProperty("arrayListScale", Float.toString(PlumPackFeatures.arrayListScale));
        p.setProperty("chinaHat", Boolean.toString(PlumPackFeatures.chinaHat));
        p.setProperty("particles", Boolean.toString(PlumPackFeatures.particles));
        p.setProperty("blockOverlay", Boolean.toString(PlumPackFeatures.blockOverlay));
        p.setProperty("customCrosshair", Boolean.toString(PlumPackFeatures.customCrosshair));
        p.setProperty("crosshairPreset", Integer.toString(PlumPackFeatures.crosshairPreset));
        p.setProperty("itemPhysic", Boolean.toString(PlumPackFeatures.itemPhysic));
        p.setProperty("hitColor", Boolean.toString(PlumPackFeatures.hitColor));
        p.setProperty("hitColorRgb", Integer.toHexString(PlumPackFeatures.hitColorRgb));
        p.setProperty("hitColorAlpha", Float.toString(PlumPackFeatures.hitColorAlpha));
        p.setProperty("hitColorMode", Integer.toString(PlumPackFeatures.hitColorMode));
        p.setProperty("fullbright", Boolean.toString(PlumPackFeatures.fullbright));
        p.setProperty("worldParticle", Boolean.toString(PlumPackFeatures.worldParticle));
        p.setProperty("worldParticleStyle", Integer.toString(PlumPackFeatures.worldParticleStyle));
        p.setProperty("worldParticleAmount", Integer.toString(PlumPackFeatures.worldParticleAmount));
        p.setProperty("hitBubble", Boolean.toString(PlumPackFeatures.hitBubble));
        p.setProperty("jumpCircles", Boolean.toString(PlumPackFeatures.jumpCircles));
        p.setProperty("hitParticles", Boolean.toString(PlumPackFeatures.hitParticles));
        p.setProperty("hitParticleStyle", Integer.toString(PlumPackFeatures.hitParticleStyle));
        p.setProperty("targetEspAnimation", Integer.toString(PlumPackFeatures.targetEspAnimation));
        p.setProperty("targetEspColor", Integer.toHexString(PlumPackFeatures.targetEspColor));
        p.setProperty("hitboxColor", Integer.toHexString(PlumPackFeatures.hitboxColor));
        p.setProperty("hitboxOutlineColor", Integer.toHexString(PlumPackFeatures.hitboxOutlineColor));
        p.setProperty("hitboxOutlineWidth", Float.toString(PlumPackFeatures.hitboxOutlineWidth));
        p.setProperty("hitboxFillAlpha", Float.toString(PlumPackFeatures.hitboxFillAlpha));
        p.setProperty("aspectRatio", Double.toString(PlumPackFeatures.aspectRatio));
        p.setProperty("aspectRatioEnabled", Boolean.toString(PlumPackFeatures.aspectRatioEnabled));
        p.setProperty("aspectRatioVersion", "1");
        p.setProperty("mainHandX", Float.toString(PlumPackFeatures.mainHandX));
        p.setProperty("mainHandY", Float.toString(PlumPackFeatures.mainHandY));
        p.setProperty("mainHandScale", Float.toString(PlumPackFeatures.mainHandScale));
        p.setProperty("offHandX", Float.toString(PlumPackFeatures.offHandX));
        p.setProperty("offHandY", Float.toString(PlumPackFeatures.offHandY));
        p.setProperty("offHandScale", Float.toString(PlumPackFeatures.offHandScale));
        p.setProperty("fpsHudX", Float.toString(PlumPackFeatures.fpsHudX));
        p.setProperty("fpsHudY", Float.toString(PlumPackFeatures.fpsHudY));
        p.setProperty("fpsHudScale", Float.toString(PlumPackFeatures.fpsHudScale));
        p.setProperty("coordinatesHudX", Float.toString(PlumPackFeatures.coordinatesHudX));
        p.setProperty("coordinatesHudY", Float.toString(PlumPackFeatures.coordinatesHudY));
        p.setProperty("coordinatesHudScale", Float.toString(PlumPackFeatures.coordinatesHudScale));

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                p.store(writer, "PlumPack client settings");
            }
        } catch (IOException e) {
            PlumPackClient.LOGGER.warn("Could not save PlumPack config", e);
        }
    }

    public static java.util.List<String> listConfigs() {
        try {
            Files.createDirectories(CONFIG_DIR);
            try (var stream = Files.list(CONFIG_DIR)) {
                return stream.filter(Files::isRegularFile)
                        .map(path -> path.getFileName().toString())
                        .filter(name -> name.toLowerCase(java.util.Locale.ROOT).endsWith(".cfg"))
                        .sorted(String.CASE_INSENSITIVE_ORDER).toList();
            }
        } catch (IOException e) {
            PlumPackClient.LOGGER.warn("Could not list PlumPack configs", e);
            return java.util.List.of();
        }
    }

    public static String activeConfigName() { return FILE.getFileName().toString(); }

    public static boolean saveConfig(String name) {
        Path target = resolveConfig(name);
        if (target == null) return false;
        FILE = target;
        save();
        return Files.isRegularFile(FILE);
    }

    public static boolean loadConfig(String name) {
        Path target = resolveConfig(name);
        if (target == null || !Files.isRegularFile(target)) return false;
        FILE = target;
        load();
        return true;
    }

    public static boolean deleteConfig(String name) {
        Path target = resolveConfig(name);
        if (target == null || !Files.isRegularFile(target) || target.equals(FILE)) return false;
        try { return Files.deleteIfExists(target); }
        catch (IOException e) {
            PlumPackClient.LOGGER.warn("Could not delete PlumPack config {}", target, e);
            return false;
        }
    }

    public static boolean renameConfig(String oldName, String newName) {
        Path source = resolveConfig(oldName);
        Path target = resolveConfig(newName);
        if (source == null || target == null || !Files.isRegularFile(source) || Files.exists(target)) return false;
        try {
            Files.move(source, target);
            if (FILE.equals(source)) FILE = target;
            return true;
        } catch (IOException e) {
            PlumPackClient.LOGGER.warn("Could not rename PlumPack config", e);
            return false;
        }
    }

    private static Path resolveConfig(String name) {
        if (name == null) return null;
        String clean = name.trim();
        if (clean.isEmpty() || clean.length() > 40 || clean.contains("/") || clean.contains("\\")
                || clean.equals(".") || clean.equals("..")) return null;
        if (!clean.toLowerCase(java.util.Locale.ROOT).endsWith(".cfg")) clean += ".cfg";
        Path target = CONFIG_DIR.resolve(clean).normalize();
        return target.getParent() != null && target.getParent().equals(CONFIG_DIR.normalize()) ? target : null;
    }

    private static float clampScale(float value) {
        return Math.max(0.35F, Math.min(2.5F, value));
    }

    private static int readDecimalInt(Properties p, String key, int fallback) {
        try { return Integer.parseInt(p.getProperty(key, Integer.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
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
