package dev.turbobee202.advancementweather;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;

/** Cloth Config screen for the complete Advancement Weather Tracker settings. */
public final class AdvancementWeatherConfigScreen {
    private AdvancementWeatherConfigScreen() {
    }

    public static Screen create(Screen parent) {
        AdvancementWeatherConfig config = AdvancementWeatherConfig.INSTANCE;
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Advancement Weather Tracker Settings"))
                .setSavingRunnable(AdvancementWeatherConfig::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
        addBoolean(general, entries, "Enable weather HUD", "Turns the normal weather panel on or off.",
                config.hudEnabled, true, value -> config.hudEnabled = value);
        addBoolean(general, entries, "Only show HUD during thunderstorms",
                "When enabled, the persistent weather panel is hidden unless the current dimension is thundering. In dimensions without local weather, it follows the last Overworld thunder state observed by this client.",
                config.thunderstormOnlyHud, false, value -> config.thunderstormOnlyHud = value);
        addBoolean(general, entries, "Hide HUD in menus", "Hides the weather panel while a screen or menu is open.",
                config.hideHudWhenInMenus, false, value -> config.hideHudWhenInMenus = value);
        addBoolean(general, entries, "Show title", "Displays the title at the top of the weather panel.",
                config.showTitle, true, value -> config.showTitle = value);
        addString(general, entries, "HUD title", "Text shown as the first row of the weather panel.",
                config.titleText, "WEATHER", value -> config.titleText = value);
        addBoolean(general, entries, "Show dimension", "Displays the dimension you are currently in.",
                config.showDimensionLine, true, value -> config.showDimensionLine = value);
        addBoolean(general, entries, "Show Overworld weather in other dimensions",
                "Shows the last Overworld weather observed by this client while you are in another dimension.",
                config.showOverworldWeatherInOtherDimensions, true,
                value -> config.showOverworldWeatherInOtherDimensions = value);
        addBoolean(general, entries, "Show last-seen note",
                "Warns that cached Overworld weather may have changed while you were away.",
                config.showLastSeenNote, true, value -> config.showLastSeenNote = value);

        ConfigCategory content = builder.getOrCreateCategory(Component.literal("HUD Content"));
        addBoolean(content, entries, "Show prefixes", "Shows or hides the Weather, Dimension, and Overworld prefixes.",
                config.showPrefixes, true, value -> config.showPrefixes = value);
        addString(content, entries, "Weather prefix", "Text placed before the current weather value.",
                config.weatherPrefix, "Weather: ", value -> config.weatherPrefix = value);
        addString(content, entries, "Dimension prefix", "Text placed before the current dimension name.",
                config.dimensionPrefix, "Dimension: ", value -> config.dimensionPrefix = value);
        addString(content, entries, "Overworld prefix", "Text placed before the cached Overworld weather value.",
                config.overworldPrefix, "Overworld (last seen): ", value -> config.overworldPrefix = value);
        addString(content, entries, "Clear weather label", "Label shown when it is not raining.",
                config.clearLabel, "Clear", value -> config.clearLabel = value);
        addString(content, entries, "Rain label", "Label shown when it is raining without thunder.",
                config.rainLabel, "Rain", value -> config.rainLabel = value);
        addString(content, entries, "Thunderstorm label", "Label shown during a thunderstorm.",
                config.thunderLabel, "THUNDERSTORM", value -> config.thunderLabel = value);
        addString(content, entries, "No local weather label", "Label used in dimensions which do not have weather.",
                config.noLocalWeatherLabel, "No local weather", value -> config.noLocalWeatherLabel = value);
        addString(content, entries, "Unknown Overworld label", "Text shown until this client has observed the Overworld this session.",
                config.overworldUnknownLabel, "Overworld weather: unavailable here", value -> config.overworldUnknownLabel = value);
        addString(content, entries, "Last-seen note", "Small note displayed underneath cached Overworld weather.",
                config.lastSeenNote, "May have changed while you were away", value -> config.lastSeenNote = value);

        ConfigCategory layout = builder.getOrCreateCategory(Component.literal("Position and Layout"));
        addAnchor(layout, entries, config);
        addInt(layout, entries, "Horizontal offset", "Moves the HUD horizontally from its selected anchor.",
                config.offsetX, 12, -2000, 2000, value -> config.offsetX = value);
        addInt(layout, entries, "Vertical offset", "Moves the HUD vertically from its selected anchor.",
                config.offsetY, 12, -2000, 2000, value -> config.offsetY = value);
        addFloat(layout, entries, "HUD scale", "Scales the entire weather panel. Allowed range: 0.5x to 3.0x.",
                config.hudScale, 1.0f, 0.5f, 3.0f, value -> config.hudScale = value);
        addInt(layout, entries, "Maximum width", "Maximum width of the normal HUD panel in GUI pixels.",
                config.maxWidth, 340, 100, 900, value -> config.maxWidth = value);
        addInt(layout, entries, "Panel padding", "Space between the panel edge and its contents.",
                config.padding, 8, 0, 40, value -> config.padding = value);
        addInt(layout, entries, "Line spacing", "Extra vertical space between HUD rows.",
                config.lineSpacing, 2, 0, 20, value -> config.lineSpacing = value);

        ConfigCategory appearance = builder.getOrCreateCategory(Component.literal("Appearance"));
        addBoolean(appearance, entries, "Enable background", "Draws a background behind the weather panel.",
                config.backgroundEnabled, true, value -> config.backgroundEnabled = value);
        addString(appearance, entries, "Background color", "Hex color in #RRGGBB or #AARRGGBB format.",
                config.backgroundColor, "#101010", value -> config.backgroundColor = value);
        addFloat(appearance, entries, "Background opacity", "Background opacity from transparent (0) to opaque (1).",
                config.backgroundOpacity, 0.72f, 0.0f, 1.0f, value -> config.backgroundOpacity = value);
        addBoolean(appearance, entries, "Enable border", "Draws an outline around the weather panel.",
                config.borderEnabled, true, value -> config.borderEnabled = value);
        addString(appearance, entries, "Border color", "Hex color for the panel outline.",
                config.borderColor, "#606060", value -> config.borderColor = value);
        addString(appearance, entries, "Title color", "Hex color for the HUD title.",
                config.titleColor, "#FFFFFF", value -> config.titleColor = value);
        addString(appearance, entries, "Clear weather color", "Hex color used for clear weather.",
                config.clearColor, "#55FF55", value -> config.clearColor = value);
        addString(appearance, entries, "Rain color", "Hex color used for normal rain.",
                config.rainColor, "#5599FF", value -> config.rainColor = value);
        addString(appearance, entries, "Thunderstorm color", "Hex color used for thunderstorm text.",
                config.thunderColor, "#FF5555", value -> config.thunderColor = value);
        addString(appearance, entries, "Information color", "Hex color used for dimension and status text.",
                config.infoColor, "#E0E0E0", value -> config.infoColor = value);
        addBoolean(appearance, entries, "Text shadow", "Draws a shadow behind HUD text for readability.",
                config.textShadow, true, value -> config.textShadow = value);

        ConfigCategory alert = builder.getOrCreateCategory(Component.literal("Thunderstorm Alert"));
        addBoolean(alert, entries, "Enable thunderstorm alerts", "Enables the thunderstorm alert system.",
                config.thunderAlertEnabled, true, value -> config.thunderAlertEnabled = value);
        addBoolean(alert, entries, "Show large popup", "Displays the persistent warning popup when thunder starts.",
                config.showThunderPopup, true, value -> config.showThunderPopup = value);
        addBoolean(alert, entries, "Dim the screen", "Darkens the rest of the screen to make the warning stand out.",
                config.dimScreenBehindAlert, true, value -> config.dimScreenBehindAlert = value);
        addBoolean(alert, entries, "Pulse the popup border", "Makes the warning border pulse while the alert is visible.",
                config.pulseAlertBorder, true, value -> config.pulseAlertBorder = value);
        addBoolean(alert, entries, "Play Minecraft thunder sound", "Plays the vanilla lightning-bolt thunder sound locally when a storm is detected.",
                config.playThunderSound, true, value -> config.playThunderSound = value);
        addFloat(alert, entries, "Thunder sound volume", "Volume of the alert sound. Allowed range: 0 to 2.",
                config.thunderSoundVolume, 1.0f, 0.0f, 2.0f, value -> config.thunderSoundVolume = value);
        addBoolean(alert, entries, "Alert when joining during a storm", "Shows the warning if you first enter the Overworld while it is already thundering.",
                config.alertOnJoinDuringStorm, true, value -> config.alertOnJoinDuringStorm = value);
        addString(alert, entries, "Popup title", "Large heading at the top of the alert.",
                config.alertTitle, "!!! THUNDERSTORM !!!", value -> config.alertTitle = value);
        addString(alert, entries, "Popup message", "Main warning text.",
                config.alertMessage, "A THUNDERSTORM HAS STARTED", value -> config.alertMessage = value);
        addString(alert, entries, "Dismiss instructions", "Instruction line above the displayed dismiss key.",
                config.alertDismissHint, "Dismiss with the key shown below, or wait for the storm to end.",
                value -> config.alertDismissHint = value);
        addInt(alert, entries, "Popup width", "Width of the centered warning panel.",
                config.alertPopupWidth, 380, 220, 900, value -> config.alertPopupWidth = value);
        addString(alert, entries, "Popup background color", "Hex color for the thunder popup background (#RRGGBB or #AARRGGBB).",
                config.alertBackgroundColor, "#101010", value -> config.alertBackgroundColor = value);
        addFloat(alert, entries, "Popup background opacity", "Background opacity from transparent (0) to opaque (1).",
                config.alertBackgroundOpacity, 0.72f, 0.0f, 1.0f, value -> config.alertBackgroundOpacity = value);
        addBoolean(alert, entries, "Enable popup border", "Draws an outline around the thunder popup.",
                config.alertBorderEnabled, true, value -> config.alertBorderEnabled = value);
        addString(alert, entries, "Popup border color", "Hex color for the thunder popup outline.",
                config.alertBorderColor, "#606060", value -> config.alertBorderColor = value);
        addString(alert, entries, "Popup alert text color", "Hex color for the main warning text.",
                config.alertColor, "#FF3333", value -> config.alertColor = value);
        addString(alert, entries, "Popup accent color", "Hex color for the popup title and dismiss key.",
                config.alertAccentColor, "#FFD83D", value -> config.alertAccentColor = value);

        return builder.build();
    }

    private static void addBoolean(ConfigCategory category, ConfigEntryBuilder entries,
                                   String name, String tooltip, boolean current, boolean defaultValue,
                                   Consumer<Boolean> save) {
        category.addEntry(entries.startBooleanToggle(label(name), current)
                .setDefaultValue(defaultValue)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addInt(ConfigCategory category, ConfigEntryBuilder entries,
                               String name, String tooltip, int current, int defaultValue,
                               int min, int max, Consumer<Integer> save) {
        category.addEntry(entries.startIntField(label(name), current)
                .setDefaultValue(defaultValue)
                .setMin(min)
                .setMax(max)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addFloat(ConfigCategory category, ConfigEntryBuilder entries,
                                 String name, String tooltip, float current, float defaultValue,
                                 float min, float max, Consumer<Float> save) {
        category.addEntry(entries.startFloatField(label(name), current)
                .setDefaultValue(defaultValue)
                .setMin(min)
                .setMax(max)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addString(ConfigCategory category, ConfigEntryBuilder entries,
                                  String name, String tooltip, String current, String defaultValue,
                                  Consumer<String> save) {
        category.addEntry(entries.startStrField(label(name), current == null ? defaultValue : current)
                .setDefaultValue(defaultValue)
                .setTooltip(help(tooltip))
                .setSaveConsumer(save)
                .build());
    }

    private static void addAnchor(ConfigCategory category, ConfigEntryBuilder entries, AdvancementWeatherConfig config) {
        AdvancementWeatherConfig.Anchor current;
        try {
            current = AdvancementWeatherConfig.Anchor.valueOf(config.anchor.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException ignored) {
            current = AdvancementWeatherConfig.Anchor.TOP_LEFT;
        }

        category.addEntry(entries.startEnumSelector(label("HUD anchor"), AdvancementWeatherConfig.Anchor.class, current)
                .setDefaultValue(AdvancementWeatherConfig.Anchor.TOP_LEFT)
                .setTooltip(help("Choose which screen corner or edge the HUD is positioned against."))
                .setSaveConsumer(value -> config.anchor = value.name())
                .build());
    }

    private static Component label(String value) {
        return Component.literal(value);
    }

    private static Component[] help(String value) {
        return new Component[]{Component.literal(value)};
    }
}
