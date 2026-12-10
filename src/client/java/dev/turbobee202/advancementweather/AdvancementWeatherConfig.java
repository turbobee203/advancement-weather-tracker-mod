package dev.turbobee202.advancementweather;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.regex.Pattern;

/** JSON-backed settings, exposed in-game through Cloth Config. */
public final class AdvancementWeatherConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("Advancement Weather Tracker");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = Path.of("config", "advancement_weather_tracker.json");
    private static final Pattern COLOR_PATTERN = Pattern.compile("#?(?i:[0-9a-f]{6}|[0-9a-f]{8})");

    public static AdvancementWeatherConfig INSTANCE = new AdvancementWeatherConfig();

    // General and content.
    public boolean hudEnabled = true;
    public boolean thunderstormOnlyHud = false;
    public boolean hideHudWhenInMenus = false;
    public boolean showTitle = true;
    public String titleText = "WEATHER";
    public boolean showDimensionLine = true;
    public boolean showOverworldWeatherInOtherDimensions = true;
    public boolean showLastSeenNote = true;
    public boolean showPrefixes = true;
    public String weatherPrefix = "Weather: ";
    public String dimensionPrefix = "Dimension: ";
    public String overworldPrefix = "Overworld (last seen): ";
    public String clearLabel = "Clear";
    public String rainLabel = "Rain";
    public String thunderLabel = "THUNDERSTORM";
    public String noLocalWeatherLabel = "No local weather";
    public String overworldUnknownLabel = "Overworld weather: unavailable here";
    public String lastSeenNote = "May have changed while you were away";

    // Position and layout. Anchors match the Advancement HUD Tracker.
    public String anchor = "TOP_LEFT";
    public int offsetX = 12;
    public int offsetY = 12;
    public float hudScale = 1.0f;
    public int maxWidth = 340;
    public int padding = 8;
    public int lineSpacing = 2;

    // Appearance. Hex colors accept #RRGGBB or #AARRGGBB.
    public boolean backgroundEnabled = true;
    public String backgroundColor = "#101010";
    public float backgroundOpacity = 0.72f;
    public boolean borderEnabled = true;
    public String borderColor = "#606060";
    public String titleColor = "#FFFFFF";
    public String clearColor = "#55FF55";
    public String rainColor = "#5599FF";
    public String thunderColor = "#FF5555";
    public String infoColor = "#E0E0E0";
    public boolean textShadow = true;

    // Thunderstorm alert.
    public boolean thunderAlertEnabled = true;
    public boolean showThunderPopup = true;
    public boolean dimScreenBehindAlert = true;
    public boolean pulseAlertBorder = true;
    public boolean playThunderSound = true;
    public float thunderSoundVolume = 1.0f;
    public boolean alertOnJoinDuringStorm = true;
    public String alertTitle = "!!! THUNDERSTORM !!!";
    public String alertMessage = "A THUNDERSTORM HAS STARTED";
    public String alertDismissHint = "Dismiss with the key shown below, or wait for the storm to end.";
    public int alertPopupWidth = 380;
    public String alertBackgroundColor = "#101010";
    public float alertBackgroundOpacity = 0.72f;
    public boolean alertBorderEnabled = true;
    public String alertBorderColor = "#606060";
    public String alertColor = "#FF3333";
    public String alertAccentColor = "#FFD83D";

    public enum Anchor {
        TOP_LEFT,
        TOP_CENTER,
        TOP_RIGHT,
        CENTER_LEFT,
        CENTER,
        CENTER_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_CENTER,
        BOTTOM_RIGHT
    }

    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (!Files.exists(FILE)) {
                INSTANCE = new AdvancementWeatherConfig();
                save();
                return;
            }

            JsonObject merged = JsonParser.parseString(GSON.toJson(new AdvancementWeatherConfig())).getAsJsonObject();
            try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (parsed != null && parsed.isJsonObject()) {
                    for (var entry : parsed.getAsJsonObject().entrySet()) {
                        merged.add(entry.getKey(), entry.getValue());
                    }
                }
            }

            AdvancementWeatherConfig loaded = GSON.fromJson(merged, AdvancementWeatherConfig.class);
            INSTANCE = loaded == null ? new AdvancementWeatherConfig() : loaded;
            INSTANCE.sanitize();
            save(); // Also writes any defaults introduced by newer versions.
        } catch (Exception exception) {
            LOGGER.error("Could not read Advancement Weather Tracker config; restoring defaults.", exception);
            try {
                if (Files.exists(FILE)) {
                    Files.move(FILE, FILE.resolveSibling(FILE.getFileName() + ".broken"),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException moveError) {
                LOGGER.warn("Could not preserve the broken config file.", moveError);
            }
            INSTANCE = new AdvancementWeatherConfig();
            save();
        }
    }

    public static void save() {
        INSTANCE.sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException exception) {
            LOGGER.error("Could not save Advancement Weather Tracker config to {}", FILE, exception);
        }
    }

    public void sanitize() {
        if (anchor == null || !anchor.matches("(?i)(TOP_LEFT|TOP_CENTER|TOP_RIGHT|CENTER_LEFT|CENTER|CENTER_RIGHT|BOTTOM_LEFT|BOTTOM_CENTER|BOTTOM_RIGHT)")) {
            anchor = "TOP_LEFT";
        }
        anchor = anchor.toUpperCase(Locale.ROOT);
        offsetX = clamp(offsetX, -2000, 2000);
        offsetY = clamp(offsetY, -2000, 2000);
        hudScale = clamp(hudScale, 0.5f, 3.0f);
        maxWidth = clamp(maxWidth, 100, 900);
        padding = clamp(padding, 0, 40);
        lineSpacing = clamp(lineSpacing, 0, 20);
        backgroundOpacity = clamp(backgroundOpacity, 0.0f, 1.0f);
        thunderSoundVolume = clamp(thunderSoundVolume, 0.0f, 2.0f);
        alertPopupWidth = clamp(alertPopupWidth, 220, 900);
        alertBackgroundOpacity = clamp(alertBackgroundOpacity, 0.0f, 1.0f);

        titleText = text(titleText, "WEATHER", 48);
        weatherPrefix = text(weatherPrefix, "Weather: ", 40);
        dimensionPrefix = text(dimensionPrefix, "Dimension: ", 40);
        overworldPrefix = text(overworldPrefix, "Overworld (last seen): ", 60);
        clearLabel = text(clearLabel, "Clear", 40);
        rainLabel = text(rainLabel, "Rain", 40);
        thunderLabel = text(thunderLabel, "THUNDERSTORM", 40);
        noLocalWeatherLabel = text(noLocalWeatherLabel, "No local weather", 60);
        overworldUnknownLabel = text(overworldUnknownLabel, "Overworld weather: unavailable here", 90);
        lastSeenNote = text(lastSeenNote, "May have changed while you were away", 90);
        alertTitle = text(alertTitle, "!!! THUNDERSTORM !!!", 80);
        alertMessage = text(alertMessage, "A THUNDERSTORM HAS STARTED", 100);
        alertDismissHint = text(alertDismissHint, "Dismiss with the key shown below, or wait for the storm to end.", 140);

        backgroundColor = color(backgroundColor, "#101010");
        borderColor = color(borderColor, "#606060");
        titleColor = color(titleColor, "#FFFFFF");
        clearColor = color(clearColor, "#55FF55");
        rainColor = color(rainColor, "#5599FF");
        thunderColor = color(thunderColor, "#FF5555");
        infoColor = color(infoColor, "#E0E0E0");
        alertBackgroundColor = color(alertBackgroundColor, "#101010");
        alertBorderColor = color(alertBorderColor, "#606060");
        alertColor = color(alertColor, "#FF3333");
        alertAccentColor = color(alertAccentColor, "#FFD83D");
    }

    private static String text(String value, String fallback, int maxLength) {
        if (value == null || value.isBlank()) return fallback;
        String clean = value.strip();
        return clean.length() > maxLength ? clean.substring(0, maxLength) : clean;
    }

    private static String color(String value, String fallback) {
        if (value == null || !COLOR_PATTERN.matcher(value.trim()).matches()) return fallback;
        String clean = value.trim();
        return clean.startsWith("#") ? clean : "#" + clean;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
