package dev.turbobee202.advancementweather;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;

/**
 * Reads weather from the local client world. In other dimensions it remembers
 * the last Overworld state the client actually observed instead of inventing a
 * live value that the server may not have synchronized.
 */
public final class AdvancementWeatherState {
    private static boolean hasOverworldSample;
    private static WeatherKind lastOverworldWeather = WeatherKind.UNKNOWN;
    private static boolean lastOverworldThundering;
    private static boolean hasInitializedThunderState;
    private static boolean previousOverworldThundering;
    private static boolean alertVisible;
    private static boolean dismissedForCurrentStorm;

    private AdvancementWeatherState() {
    }

    public enum WeatherKind {
        CLEAR,
        RAIN,
        THUNDER,
        UNKNOWN
    }

    public record Snapshot(
            boolean inOverworld,
            String dimensionName,
            boolean currentDimensionHasWeather,
            WeatherKind currentWeather,
            boolean hasOverworldSample,
            WeatherKind lastOverworldWeather,
            boolean lastOverworldThundering,
            boolean alertVisible
    ) {
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) return;

        Level level = client.level;
        if (!Level.OVERWORLD.equals(level.dimension())) {
            // The client has only its current ClientLevel. Keep the last Overworld
            // sample while away; do not mistake Nether/End's clear sky for Overworld weather.
            return;
        }

        boolean thundering = level.isThundering();
        lastOverworldWeather = detect(level);
        lastOverworldThundering = thundering;
        hasOverworldSample = true;

        if (!hasInitializedThunderState) {
            hasInitializedThunderState = true;
            previousOverworldThundering = thundering;
            if (thundering && AdvancementWeatherConfig.INSTANCE.alertOnJoinDuringStorm) {
                beginAlert(client);
            }
        } else if (thundering && !previousOverworldThundering) {
            beginAlert(client);
        }

        if (!thundering) {
            alertVisible = false;
            dismissedForCurrentStorm = false;
        }
        previousOverworldThundering = thundering;

        if (!AdvancementWeatherConfig.INSTANCE.thunderAlertEnabled) {
            alertVisible = false;
        }
    }

    private static void beginAlert(Minecraft client) {
        AdvancementWeatherConfig config = AdvancementWeatherConfig.INSTANCE;
        if (!config.thunderAlertEnabled) return;

        dismissedForCurrentStorm = false;
        alertVisible = config.showThunderPopup;
        if (config.playThunderSound && config.thunderSoundVolume > 0.0f) {
            client.getSoundManager().play(
                    SimpleSoundInstance.forUI(
                            Holder.direct(SoundEvents.LIGHTNING_BOLT_THUNDER),
                            1.0f,
                            config.thunderSoundVolume
                    )
            );
        }
    }

    public static void dismissAlert() {
        if (!alertVisible) return;
        alertVisible = false;
        dismissedForCurrentStorm = true;
    }

    public static boolean shouldShowAlert() {
        return alertVisible && !dismissedForCurrentStorm
                && AdvancementWeatherConfig.INSTANCE.thunderAlertEnabled
                && AdvancementWeatherConfig.INSTANCE.showThunderPopup;
    }

    public static Snapshot snapshot(Minecraft client) {
        if (client.level == null) {
            return new Snapshot(false, "Unknown", false, WeatherKind.UNKNOWN,
                    hasOverworldSample, lastOverworldWeather, lastOverworldThundering, shouldShowAlert());
        }

        Level level = client.level;
        boolean inOverworld = Level.OVERWORLD.equals(level.dimension());
        boolean hasLocalWeather = level.canHaveWeather();
        WeatherKind current = hasLocalWeather ? detect(level) : WeatherKind.UNKNOWN;

        return new Snapshot(
                inOverworld,
                dimensionName(level),
                hasLocalWeather,
                current,
                hasOverworldSample,
                lastOverworldWeather,
                lastOverworldThundering,
                shouldShowAlert()
        );
    }

    private static WeatherKind detect(Level level) {
        if (level.isThundering()) return WeatherKind.THUNDER;
        if (level.isRaining()) return WeatherKind.RAIN;
        return WeatherKind.CLEAR;
    }

    private static String dimensionName(Level level) {
        if (Level.OVERWORLD.equals(level.dimension())) return "Overworld";
        if (Level.NETHER.equals(level.dimension())) return "Nether";
        if (Level.END.equals(level.dimension())) return "The End";
        return level.dimension().identifier().toString();
    }

    public static void reset() {
        hasOverworldSample = false;
        lastOverworldWeather = WeatherKind.UNKNOWN;
        lastOverworldThundering = false;
        hasInitializedThunderState = false;
        previousOverworldThundering = false;
        alertVisible = false;
        dismissedForCurrentStorm = false;
    }
}
