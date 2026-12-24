# Offhand Positioner (26.2)

A client-side Fabric mod that lets you move the vanilla offhand HUD slot to custom X/Y coordinates.

Created because I didn't like the vanilla offhand position interfering with my armor status HUD.

May have to change uku's armor hud settings from "Offhand slot: ADHERE" to "Offhand Slot: Always Ignore"

## DISCLAIMER - THIS MOD IS 100% VIBECODED

![Offhand Positioner Configuration GUI](showcase-images/2026-12-24_01.46.52.png)

## Features

- Custom X/Y positioning.
- Simple Mod Menu configuration screen.
- Save Changes and Reset buttons.
- Preserves vanilla item rendering.
- Moves the offhand item slot.
- Saves configuration between sessions.
- Sodium compatibility tested.

## Before & After

| Before | After |
|---|---|
| ![Before](showcase-images/before.png) | ![After](showcase-images/after.png) |

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 26.2 |
| Fabric Loader | 0.19.3+ |
| Fabric API | 0.161.2+26.2 |
| Mod Menu | 20.0.5+ |
| Java | 25+ |

## Installation

1. Install Fabric Loader for Minecraft 26.2.
2. Install Fabric API.
3. Install Mod Menu.
4. Download the latest Offhand Positioner JAR from [Releases](https://github.com/belt123802/offhandpositioner/releases).
5. Place the downloaded JAR in your Minecraft `mods` folder.
6. Launch Minecraft using your Fabric profile.

### Finding your mods folder

**Windows:** Press `Win + R`, enter `%appdata%\.minecraft\mods`.

**Linux:** `~/.minecraft/mods`

**macOS:** `~/Library/Application Support/minecraft/mods`

## Usage

1. Launch Minecraft.
2. Open the Mods menu.
3. Select Offhand Positioner.
4. Click Configure.
5. Enter your desired X and Y coordinates.
6. Click **Save Changes** to apply and save your settings.

### Coordinates

- **X:** Horizontal position.
- **Y:** Vertical position.
- Increasing X moves the offhand right.
- Increasing Y moves the offhand down.
- Coordinates are measured from the top-left corner of the screen.

Default coordinates: `X = 8`, `Y = 8`.

### Resetting

Click the **Reset** button to restore the default coordinates. Click Save Changes to keep the reset position.

## Configuration

Your settings are stored in:

`config/offhand-positioner.json`

Changes are only persisted when you click Save Changes.

## Compatibility

Tested on:
- Minecraft 26.2
- Fabric
- Mod Menu
- Sodium

## Development

To build from source:

```bash
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

The compiled JAR will be generated in `build/libs/`.

## License

See the [LICENSE](LICENSE) file.
