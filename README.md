# Offhand Positioner (26.2)

A client-side Fabric mod that lets you move the vanilla offhand HUD slot to custom X/Y coordinates.

> **Beta (`0.2.5-beta`):** Stable `1.0.0` will include additional quality-of-life features.

Created because I didn't like the vanilla offhand position interfering with my armor status HUD.

May have to change uku's armor hud settings from "Offhand slot: ADHERE" to "Offhand Slot: Always Ignore".

## Versioning

Offhand Positioner uses **Semantic Versioning**, following the `MAJOR.MINOR.PATCH` format, with a prerelease label where applicable.

Prerelease versions use the format `MAJOR.MINOR.PATCH-PRERELEASE.HOTFIX`.

- `-alpha` — Early development builds; features may be incomplete.
- `-beta` — Feature-complete builds undergoing testing.
- `.1`, `.2`, etc. — Iterations of the same prerelease version, commonly used for hotfixes or additional testing.

Examples:
- `0.2.5-alpha.1` — First alpha iteration.
- `0.2.5-alpha.2` — Second alpha iteration.
- `0.2.5-beta.1` — Beta hotfix.
- `0.2.5` — Final release without a prerelease label.

A hotfix that is released as a new patch version can instead increment the PATCH number, for example `0.2.5-beta` → `0.2.6-beta`.

Patch numbers reset to `0` when the minor version increases, and both minor and patch numbers reset when the major version increases.

## Before & After

| Before | After |
|---|---|
| ![Before](showcase-images/before.png) | ![After](showcase-images/after.png) |

## Features

- Custom X/Y positioning.
- Enable/disable toggle for the mod (disabling restores vanilla offhand position and rendering, without uninstalling).
- Show/hide toggle for the relocated offhand HUD slot (offhand item use is unaffected).
- Simple Mod Menu configuration screen.
- Save Changes and Reset buttons.
- Preserves vanilla item rendering.
- Moves the offhand item slot.
- Saves configuration between sessions.
- Sodium compatibility tested.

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
4. Download the latest Offhand Positioner JAR from [Releases](https://github.com/beltmann/offhandpositioner/releases).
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
5. Set X and/or Y as percentages of screen width/height; leave either blank to keep that axis at its vanilla position.
6. Toggle **Enable Mod** to turn positioning on or off (off returns to vanilla), or **Show offhand HUD** to show or hide the slot; offhand item use is unaffected.
7. Click **Save Changes** to apply and save your coordinates and toggle settings.

### Coordinates

- **X:** Horizontal position.
- **Y:** Vertical position.
- Increasing X moves the offhand right.
- Increasing Y moves the offhand down.
- Coordinates are percentages (0–100) of screen width and height, measured from the top-left corner.
- The offhand slot is clamped to stay on-screen at any GUI scale or resolution, with the same 1 px bottom background clip as vanilla; saved values are not changed by display changes.

By default, the offhand uses its vanilla position (both X and Y blank). You can set only X, only Y, or both.

### Resetting

Click the **Reset** button to clear X and Y back to the vanilla position. Click **Save Changes** to keep the reset position.

## Configuration

Your settings are stored in:

`config/offhand-positioner.json`

Changes are only persisted when you click Save Changes. Vanilla positioning is saved as `{}`; custom percentage coordinates are saved as `{"version": 1, "x": ..., "y": ...}` with either `x` or `y` optional. Older pixel-based configs are migrated once on load.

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
