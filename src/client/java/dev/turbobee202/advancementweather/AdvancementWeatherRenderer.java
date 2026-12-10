package dev.turbobee202.advancementweather;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public final class AdvancementWeatherRenderer {
    private AdvancementWeatherRenderer() {
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        AdvancementWeatherConfig config = AdvancementWeatherConfig.INSTANCE;
        AdvancementWeatherState.Snapshot snapshot = AdvancementWeatherState.snapshot(client);

        boolean thunderstormActive = snapshot.currentDimensionHasWeather()
                ? snapshot.currentWeather() == AdvancementWeatherState.WeatherKind.THUNDER
                : snapshot.hasOverworldSample() && snapshot.lastOverworldThundering();
        boolean hudVisible = config.hudEnabled
                && (!config.thunderstormOnlyHud || thunderstormActive)
                && (client.gui == null || !client.gui.hud.isHidden())
                && !(config.hideHudWhenInMenus && client.gui != null && client.gui.screen() != null);
        if (hudVisible) {
            renderWeatherPanel(graphics, client, config, snapshot);
        }

        // The warning remains independent of the ordinary HUD toggle and vanilla HUD-hidden setting.
        if (snapshot.alertVisible() && config.thunderAlertEnabled && config.showThunderPopup) {
            renderThunderAlert(graphics, client, config);
        }
    }

    private static void renderWeatherPanel(GuiGraphicsExtractor graphics, Minecraft client,
                                           AdvancementWeatherConfig config,
                                           AdvancementWeatherState.Snapshot snapshot) {
        List<Row> rows = new ArrayList<>();
        if (config.showTitle && !config.titleText.isBlank()) {
            rows.add(new Row(config.titleText, config.titleColor));
        }

        if (snapshot.currentDimensionHasWeather()) {
            AdvancementWeatherState.WeatherKind kind = snapshot.currentWeather();
            rows.add(new Row(withPrefix(config.weatherPrefix, weatherLabel(kind, config), config.showPrefixes), weatherColor(kind, config)));
        } else {
            rows.add(new Row(withPrefix(config.weatherPrefix, config.noLocalWeatherLabel, config.showPrefixes), config.infoColor));
        }

        if (config.showDimensionLine) {
            rows.add(new Row(withPrefix(config.dimensionPrefix, snapshot.dimensionName(), config.showPrefixes), config.infoColor));
        }

        if (!snapshot.inOverworld() && config.showOverworldWeatherInOtherDimensions) {
            if (snapshot.hasOverworldSample()) {
                rows.add(new Row(withPrefix(config.overworldPrefix, weatherLabel(snapshot.lastOverworldWeather(), config), config.showPrefixes),
                        weatherColor(snapshot.lastOverworldWeather(), config)));
                if (config.showLastSeenNote) {
                    rows.add(new Row(config.lastSeenNote, config.infoColor));
                }
            } else {
                rows.add(new Row(config.overworldUnknownLabel, config.infoColor));
            }
        }

        if (rows.isEmpty()) return;

        float scale = config.hudScale;
        Font font = client.font;
        int guiWidth = Math.max(1, Math.round(graphics.guiWidth() / scale));
        int guiHeight = Math.max(1, Math.round(graphics.guiHeight() / scale));
        int textMaxWidth = Math.max(20, Math.min(config.maxWidth - config.padding * 2,
                guiWidth - config.padding * 2));

        int contentWidth = 0;
        for (Row row : rows) {
            row.text = ellipsize(font, row.text, textMaxWidth);
            contentWidth = Math.max(contentWidth, font.width(row.text));
        }

        int boxWidth = Math.min(config.maxWidth, contentWidth + config.padding * 2);
        boxWidth = Math.max(boxWidth, Math.min(config.maxWidth, config.padding * 2 + 40));
        boxWidth = Math.min(boxWidth, guiWidth);
        int rowHeight = font.lineHeight + config.lineSpacing;
        int boxHeight = config.padding * 2 + rows.size() * rowHeight - config.lineSpacing;

        graphics.pose().pushMatrix();
        graphics.pose().scale(scale, scale);

        int x = horizontalPosition(config.anchor, guiWidth, boxWidth, config.offsetX);
        int y = verticalPosition(config.anchor, guiHeight, boxHeight, config.offsetY);
        x = Math.max(0, Math.min(guiWidth - boxWidth, x));
        y = Math.max(0, Math.min(guiHeight - boxHeight, y));

        if (config.backgroundEnabled) {
            graphics.fill(x, y, x + boxWidth, y + boxHeight,
                    withOpacity(parseColor(config.backgroundColor, 0x00101010), config.backgroundOpacity));
        }
        if (config.borderEnabled) {
            graphics.outline(x, y, boxWidth, boxHeight, parseColor(config.borderColor, 0xFF606060));
        }

        int cursorY = y + config.padding;
        for (Row row : rows) {
            // Without prefixes, short values such as "Clear" and "Rain" should
            // be centered inside the panel instead of appearing left-shifted
            // because the panel has a minimum width or is sized by another row.
            int textX = config.showPrefixes
                    ? x + config.padding
                    : x + (boxWidth - font.width(row.text)) / 2;
            graphics.text(font, row.text, textX, cursorY,
                    parseColor(row.color, 0xFFFFFFFF), config.textShadow);
            cursorY += rowHeight;
        }

        graphics.pose().popMatrix();
    }

    private static void renderThunderAlert(GuiGraphicsExtractor graphics, Minecraft client,
                                           AdvancementWeatherConfig config) {
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        Font font = client.font;

        int panelWidth = Math.max(1, Math.min(config.alertPopupWidth, screenWidth - 24));
        int padding = Math.max(8, config.padding);
        int lineHeight = font.lineHeight;
        int lineGap = Math.max(3, config.lineSpacing + 4);
        int panelHeight = padding * 2 + lineHeight * 4 + lineGap * 3;

        // The popup is centered on both axes and does not inherit HUD anchor/offset settings.
        int left = (screenWidth - panelWidth) / 2;
        int top = Math.max(4, (screenHeight - panelHeight) / 2);
        int right = left + panelWidth;
        int bottom = top + panelHeight;

        if (config.dimScreenBehindAlert) {
            graphics.fill(0, 0, screenWidth, screenHeight, 0x85000000);
        }

        int textWidth = Math.max(1, panelWidth - padding * 2);
        String title = ellipsize(font, config.alertTitle, textWidth);
        String message = ellipsize(font, config.alertMessage, textWidth);
        String hint = ellipsize(font, config.alertDismissHint, textWidth);
        String keyName = AdvancementWeatherClient.DISMISS_ALERT_KEY == null
                ? "H"
                : AdvancementWeatherClient.DISMISS_ALERT_KEY.getTranslatedKeyMessage().getString();
        String keyLine = ellipsize(font, "Press " + keyName + " to dismiss", textWidth);

        int background = withOpacity(
                parseColor(config.alertBackgroundColor, 0xFF101010),
                config.alertBackgroundOpacity
        );
        graphics.fill(left, top, right, bottom, background);

        if (config.alertBorderEnabled) {
            int borderColor = parseColor(config.alertBorderColor, 0xFF606060);
            if (config.pulseAlertBorder && client.level != null) {
                double pulse = 0.5 + 0.5 * Math.sin(client.level.getGameTime() * 0.55);
                int originalAlpha = (borderColor >>> 24) & 0xFF;
                int alpha = Math.round(originalAlpha * (0.55f + 0.45f * (float) pulse));
                borderColor = (alpha << 24) | (borderColor & 0x00FFFFFF);
            }
            graphics.outline(left, top, panelWidth, panelHeight, borderColor);
        }

        int cursorY = top + padding;
        graphics.text(font, title, (screenWidth - font.width(title)) / 2,
                cursorY, parseColor(config.alertAccentColor, 0xFFFFD83D), true);
        cursorY += lineHeight + lineGap;

        graphics.text(font, message, (screenWidth - font.width(message)) / 2,
                cursorY, parseColor(config.alertColor, 0xFFFF3333), true);
        cursorY += lineHeight + lineGap;

        graphics.text(font, hint, (screenWidth - font.width(hint)) / 2,
                cursorY, 0xFFE7E7E7, true);
        cursorY += lineHeight + lineGap;

        graphics.text(font, keyLine, (screenWidth - font.width(keyLine)) / 2,
                cursorY, parseColor(config.alertAccentColor, 0xFFFFD83D), true);
    }

    private static String withPrefix(String prefix, String label, boolean showPrefixes) {
        if (!showPrefixes || prefix == null || prefix.isBlank()) return label;
        String cleanPrefix = prefix.stripTrailing();
        String cleanLabel = label == null ? "" : label.stripLeading();
        return cleanPrefix.isEmpty() ? cleanLabel : cleanPrefix + " " + cleanLabel;
    }

    private static String weatherLabel(AdvancementWeatherState.WeatherKind kind, AdvancementWeatherConfig config) {
        return switch (kind) {
            case CLEAR -> config.clearLabel;
            case RAIN -> config.rainLabel;
            case THUNDER -> config.thunderLabel;
            case UNKNOWN -> "Unknown";
        };
    }

    private static String weatherColor(AdvancementWeatherState.WeatherKind kind, AdvancementWeatherConfig config) {
        return switch (kind) {
            case CLEAR -> config.clearColor;
            case RAIN -> config.rainColor;
            case THUNDER -> config.thunderColor;
            case UNKNOWN -> config.infoColor;
        };
    }

    private static int horizontalPosition(String anchor, int screenWidth, int boxWidth, int offset) {
        return switch (anchor) {
            case "TOP_CENTER", "CENTER", "BOTTOM_CENTER" -> (screenWidth - boxWidth) / 2 + offset;
            case "TOP_RIGHT", "CENTER_RIGHT", "BOTTOM_RIGHT" -> screenWidth - boxWidth - offset;
            default -> offset;
        };
    }

    private static int verticalPosition(String anchor, int screenHeight, int boxHeight, int offset) {
        return switch (anchor) {
            case "CENTER_LEFT", "CENTER", "CENTER_RIGHT" -> (screenHeight - boxHeight) / 2 + offset;
            case "BOTTOM_LEFT", "BOTTOM_CENTER", "BOTTOM_RIGHT" -> screenHeight - boxHeight - offset;
            default -> offset;
        };
    }

    private static String ellipsize(Font font, String input, int maxWidth) {
        if (font.width(input) <= maxWidth) return input;
        String value = input;
        while (!value.isEmpty() && font.width(value + "…") > maxWidth) {
            value = value.substring(0, value.length() - 1);
        }
        return value.isEmpty() ? "…" : value + "…";
    }

    private static int parseColor(String value, int fallback) {
        if (value == null) return fallback;
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        try {
            long parsed = Long.parseLong(hex, 16);
            if (hex.length() == 8) return (int) parsed;
            if (hex.length() == 6) return 0xFF000000 | (int) parsed;
        } catch (NumberFormatException ignored) {
            // The config loader will replace malformed values with defaults.
        }
        return fallback;
    }

    private static int withOpacity(int color, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * 255.0f)));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static final class Row {
        private String text;
        private final String color;

        private Row(String text, String color) {
            this.text = text;
            this.color = color;
        }
    }
}
