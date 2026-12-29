# SonaraMods

Multi-mod Minecraft repository. Each project has its own version and build configuration. GitHub Actions builds the collection and publishes updated distributable JARs.

## Projects
- Sonara's Bizarre Adventure — root Gradle project.
- StarFPS — `starfps/`, client-side NeoForge optimization for Minecraft 1.21.1.

## StarFPS
Press **F8** to open the settings. Built-in profiles: Performance, Low, Potato and Disabled. Adjust sliders and save custom named profiles. Custom profiles are stored in `.minecraft/config/starfps/profiles/`.

## Build
Java 21. Run `./gradlew clean build` (Windows: `gradlew.bat clean build`).


## Perspective

A configurable F5 camera cycle for Minecraft 1.21.1 / NeoForge. Includes first/third-person views, front view, top-down, side, low-angle and under-player presets, plus editable custom camera presets. Configure it from **Options → Video Settings → Perspective**.


## Stargaze Easy GPU Shader

Stargaze is a lightweight Iris/Oculus shaderpack for Minecraft 1.21.1. The first release focuses on a single-pass color pipeline: restrained color grading, daylight/dusk/night atmosphere, weather-aware tone, and optional subtle vignette. It deliberately avoids shadow maps, screen-space reflections, volumetric lighting, and other expensive passes in its initial release.

The shaderpack is distributed as a ZIP in GitHub Releases (not as a NeoForge JAR). Source: `stargaze/`.
