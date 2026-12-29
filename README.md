# Offhand Positioner (Minecraft 26.2 / Fabric)

Client-side project targeting Minecraft 26.2, Fabric Loader 0.19.3, Java 25, Fabric API 0.161.2+26.2, and Mod Menu 20.0.5.

## Build

1. Install JDK 25.
2. Open this folder in IntelliJ IDEA or run `gradle build` with Gradle 9.5.1.
3. The distributable JAR will be in `build/libs/`.
4. Install Fabric API and Mod Menu 20.0.5 in the client instance.

## Current implementation status

The project includes the Fabric client entrypoint, Mod Menu config-screen factory, draggable preview, explicit Save Changes button, Reset button, and JSON persistence at `config/offhand-positioner.json`.

**Important limitation:** this is a configuration/editor scaffold, not yet a finished HUD relocation mod. The editor currently drags and saves a preview rectangle; the vanilla offhand slot is not moved in-game. Minecraft 26.2's HUD uses the extraction/render-state pipeline (`HudElementRegistry` and `GuiGraphicsExtractor`), and relocating the existing vanilla offhand element requires a version-verified mixin into the vanilla hotbar/offhand extraction path. That hook has deliberately not been guessed or shipped as broken code. See Fabric's 26.2 notes: https://fabricmc.net/2026/06/15/262.html
