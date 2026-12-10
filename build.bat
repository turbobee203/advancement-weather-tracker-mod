@echo off
setlocal

echo Building Advancement Weather Tracker for Minecraft 26.3...
echo Make sure Java 25 and Gradle 9.8.2 are installed and on PATH.

gradle --no-daemon --no-configuration-cache clean build
if errorlevel 1 (
    echo.
    echo BUILD FAILED. Read the error above.
    exit /b 1
)

echo.
echo BUILD SUCCESSFUL.
echo JAR: build\libs\advancement-weather-tracker-1.0.1.jar
endlocal
