# Advancement Weather Tracker (Minecraft Java 26.3 / Fabric)

Advancement Weather Tracker is a client-only Fabric mod. It displays the current weather in a configurable HUD panel and raises a large, persistent warning when a thunderstorm begins.

## Features

- Displays **Clear**, **Rain**, or **THUNDERSTORM** in a HUD panel.
- Uses the same general panel style as Advancement HUD Tracker: configurable anchor, offsets, scale, width, padding, background, opacity, border, colors, and text shadow.
- When thunder starts in the Overworld, displays a large center-screen warning with a darkened background and pulsing border.
- Plays Minecraft's vanilla lightning-bolt thunder sound once when a storm is detected.
- The alert stays visible until you dismiss it using its keybind, or until the client observes that the Overworld thunderstorm has ended.
- The dismissal key defaults to **H** and can be changed under **Options → Controls → Key Binds → Advancement Weather Tracker**.
- If you enter the Nether, End, or another dimension, the HUD shows the last Overworld weather this client observed. It is explicitly marked as last-seen because it may have changed while you were away.
- Full Cloth Config screen, opened from **Mods → Advancement Weather Tracker → Configure** when Mod Menu is installed.
- Settings are also stored in `config/advancement_weather_tracker.json` and can be edited without Mod Menu.
- No server-side mod, commands, or custom packets are required.

## Important multiplayer / dimension detail

A client-only mod can read the weather state of the `ClientLevel` the player is currently in. A vanilla server does not provide a guaranteed live view of every other dimension's weather to a client that is elsewhere. For that reason, when you are outside the Overworld, Advancement Weather Tracker displays the most recent Overworld weather it actually observed and warns that it may be stale. If you join directly in another dimension before visiting the Overworld, it displays an unavailable message instead of falsely claiming the Overworld is clear.

Thunderstorm alerts are detected while the client is in the Overworld. If you leave the Overworld during a storm, the alert can remain until you return and the client observes that the storm has ended; the client cannot reliably detect an unseen weather change in another dimension without server support.

## Requirements

- Minecraft Java Edition **26.3**
- Fabric Loader **0.20.1 or newer**
- Fabric API **0.169.0+26.3 or newer**
- Java / JDK **25**
- Cloth Config API for Fabric **26.3.161 or newer**
- Mod Menu **21.0.3** (optional, for the in-game Configure button)

The mod is marked `environment: client`. Put the Advancement Weather Tracker JAR in your own `mods` folder; the server does not need Advancement Weather Tracker installed.

## Build

### Build with GitHub Actions

The project contains `.github/workflows/build.yml` to compile the mod using Java 25 and Gradle 9.8.2.

1. Create a new GitHub repository for this project.
2. Upload the contents of this folder, including the hidden `.github` folder.
3. Commit the files. The GitHub Actions build starts automatically.
4. Open the repository's **Actions** tab, open the newest **Build Advancement Weather Tracker** run, and download the `advancement-weather-tracker-minecraft-26.3` artifact.
5. Put `advancement-weather-tracker-1.0.0.jar` in your Minecraft `mods` folder alongside Fabric API and Cloth Config.

### Build locally

Install JDK 25 and Gradle 9.8.2, open a terminal in the project folder, and run:

```powershell
gradle --no-daemon --no-configuration-cache clean build
```

On Windows, `build.bat` runs the same command. The output is:

```text
build/libs/advancement-weather-tracker-1.0.0.jar
```

## Configuration

With Cloth Config and Mod Menu installed, open **Mods → Advancement Weather Tracker → Configure**.

The settings are grouped into:

- **General** – HUD visibility, title, dimension line, cached Overworld weather.
- **HUD Content** – labels and prefixes for Clear, Rain, Thunderstorm, and non-weather dimensions.
- **Position and Layout** – nine anchor positions, X/Y offsets, scale, width, padding, and spacing.
- **Appearance** – background, opacity, border, weather colors, information color, and text shadow.
- **Thunderstorm Alert** – popup visibility, dimming, pulsing border, sound toggle and volume, joining during a storm, popup wording, size, position, and colors.

The config file is:

```text
.minecraft/config/advancement_weather_tracker.json
```
