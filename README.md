# Offhand Positioner (Minecraft 26.2 / Fabric)

Client-side project targeting Minecraft 26.2, Fabric Loader 0.19.3, Java 25, Fabric API 0.161.2+26.2, and Mod Menu 20.0.5.

## Build

1. Install JDK 25.
2. Open this folder in IntelliJ IDEA or run `gradle build` with Gradle 9.5.1.
3. The distributable JAR will be in `build/libs/`.
4. Install Fabric API and Mod Menu 20.0.5 in the client instance.

## Configuration

Open **Mod Menu → Offhand Positioner → Configure** to access the configuration screen.

- **X Coordinate:** Sets the horizontal position.
- **Y Coordinate:** Sets the vertical position.
- **Save Changes:** Saves your settings.
- **Reset:** Restores the default coordinates (8, 8).

Coordinates are measured from the top-left corner of the screen.

## Current Status

**Development status:** Alpha

- [x] Mod Menu integration
- [x] X/Y coordinate editor
- [x] Save and reset functionality
- [ ] Actual in-game offhand HUD relocation
- [ ] Vanilla offhand rendering preservation

This project is still under active development. Features may be incomplete or change in future releases.
