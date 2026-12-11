# Advancement Weather Tracker (Minecraft Java 26.4 / Fabric)

Advancement Weather Tracker is a client-only Fabric mod. It displays the current weather in a configurable HUD panel and raises a large, persistent warning when a thunderstorm begins.

## Features

- Displays **Clear**, **Rain**, or **THUNDERSTORM** in a configurable HUD panel.
- HUD styling includes configurable anchor, offsets, scale, width, padding, background color/opacity, border, weather colors, and text shadow.
- Optional **Only show HUD during thunderstorms** mode hides the persistent HUD in clear weather and ordinary rain. In dimensions without local weather, it uses the last Overworld thunder state observed by the client.
- Optional HUD prefixes can be shown or hidden; when hidden, HUD text is centered inside the panel.
- When thunder starts in the Overworld, displays a large center-screen warning with configurable background color, opacity, and border color, plus an optional pulsing border and screen dimming.
- Plays Minecraft's vanilla lightning-bolt thunder sound once when a storm is detected.
- The alert stays visible until dismissed with its keybind, or until the client observes that the Overworld thunderstorm has ended.
- The dismissal key defaults to **H** and can be changed under **Options → Controls → Key Binds → Advancement Weather Tracker**.
- If you enter the Nether, End, or another dimension, the HUD can show the last Overworld weather this client observed. It is marked as last-seen because it may have changed while you were away.
- Full Cloth Config screen, opened from **Mods → Advancement Weather Tracker → Configure** when Mod Menu is installed.
- Settings are also stored in `config/advancement_weather_tracker.json` and can be edited without Mod Menu.
- No server-side mod, commands, or custom packets are required.

## Important multiplayer / dimension detail

A client-only mod can read the weather state of the `ClientLevel` the player is currently in. A vanilla server does not provide a guaranteed live view of every other dimension's weather to a client that is elsewhere. For that reason, when you are outside the Overworld, Advancement Weather Tracker displays the most recent Overworld weather it actually observed and warns that it may be stale. If you join directly in another dimension before visiting the Overworld, it displays an unavailable message instead of falsely claiming the Overworld is clear.

Thunderstorm alerts are detected while the client is in the Overworld. If you leave the Overworld during a storm, the alert can remain until you return and the client observes that the storm has ended; the client cannot reliably detect an unseen weather change in another dimension without server support.

## Requirements

- Minecraft Java Edition **26.4**
- Fabric Loader **0.20.1 or newer**
- Fabric API **0.169.3+26.4 or newer**
- Java / JDK **25**
- Cloth Config API for Fabric **26.4.162+fabric or newer**
- Mod Menu **22.0.0-rc.1** (optional, for the in-game Configure button)

The mod is marked `environment: client`. Put the Advancement Weather Tracker JAR in your own `mods` folder; the server does not need Advancement Weather Tracker installed.

## Build

### Build with GitHub Actions

The project contains `.github/workflows/build.yml` to compile the mod using Java 25 and Gradle 9.8.0.

1. Upload the contents of this folder, including the hidden `.github` folder, to a GitHub repository.
2. Commit the files. The GitHub Actions build starts automatically.
3. Open the repository's **Actions** tab, open the newest **Build Advancement Weather Tracker** run, and download the `advancement-weather-tracker-minecraft-26.4` artifact.
4. Install `advancement-weather-tracker-1.1.0.jar` in your Minecraft `mods` folder alongside Fabric API and Cloth Config.

### Build locally

Install JDK 25 and Gradle 9.8.0, open a terminal in the project folder, and run:

```powershell
gradle --no-daemon --no-configuration-cache clean build
```

On Windows, `build.bat` runs the same command. The output is:

```text
build/libs/advancement-weather-tracker-1.1.0.jar
```

## Configuration

With Cloth Config and Mod Menu installed, open **Mods → Advancement Weather Tracker → Configure**.

The settings are grouped into:

- **General** – HUD visibility, thunderstorm-only HUD mode, title, dimension line, and cached Overworld weather.
- **HUD Content** – labels, prefixes, and the Show prefixes toggle.
- **Position and Layout** – nine anchor positions, X/Y offsets, scale, width, padding, and spacing.
- **Appearance** – normal HUD background, opacity, border, weather colors, information color, and text shadow.
- **Thunderstorm Alert** – popup visibility, dimming, pulsing/border options, sound toggle and volume, joining during a storm, popup wording, width, background color/opacity, and border color.

The config file is:

```text
.minecraft/config/advancement_weather_tracker.json
```

## 26.4 port notes

Minecraft 26.4 changes Fabric HUD element rendering callbacks to accept only `GuiGraphicsExtractor`; this port updates the renderer callback accordingly. Build dependencies are set to Fabric API 0.169.3+26.4, Cloth Config 26.4.162+fabric, and Mod Menu 22.0.0-rc.1. The 26.4 toolchain uses Java 25, Fabric Loader 0.20.1, Loom 1.19, and Gradle 9.8.0.
