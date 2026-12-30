# NEXORA Client — Minecraft 26.3 / Fabric

Client-side HUD and ClickGUI foundation.

## Pinned toolchain

- Minecraft: `26.3`
- Fabric Loader: `0.19.5`
- Fabric API: `0.162.0+26.3`
- Fabric Loom: `1.18.2`
- Gradle: `9.7.1`
- JDK: `25`

## Build

On Windows run `gradlew.bat build`; on Linux/macOS run `chmod +x gradlew && ./gradlew build`. The launchers bootstrap Gradle 9.7.1 and require network access for Gradle and Maven dependencies.

## Included features

- Right Shift opens the custom NEXORA ClickGUI.
- Categories: Combat, Movement, Visuals, Player, Misc.
- HUD: FPS, coordinates, sprint state, attack cooldown, session timer, active modules and potion effects.
- Module entries are informational/local display features; no automated attacking or movement input is included.

The official Gradle wrapper JAR is not bundled; the scripts bootstrap the pinned Gradle distribution directly.
