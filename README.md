# SonaraMods

Multi-mod Minecraft repository. Each project has its own version and build configuration. GitHub Actions builds the collection and publishes distributable files.

## Published components (Minecraft 1.21.1 / NeoForge 21.1.269)
- Arcane Combat — `arcanecombat/`, Rune Belt with 3 rune sockets and 9 abilities.
- StarFPS — `starfps/`, client-side performance profiles and optimization controls.
- Perspective — `perspective/`, configurable F5 camera presets.
- Stargaze Easy GPU Shader — `stargaze/`, Iris/Oculus shaderpack (distributed as ZIP).

Sonara's Bizarre Adventure remains in the source repository but is intentionally not part of the current updater release manifest.

## Arcane Combat
Craft the Rune Belt and elemental runes. Use the belt item to equip it, press **H** to manage its three rune sockets, then press **G** to enable ability mode. The nine number keys cast three abilities from each socket; **Shift+G** exits ability mode. Abilities are validated and executed by the server.

The recipes use vanilla ingredients and are compatible with recipe-based EMC calculation through ProjectE/AutoEMC.

## Build
Java 21. Run `./gradlew clean build` (Windows: `gradlew.bat clean build`).
