# Fast Effects

[ EN ] [RU](README.ru.md)

Apply status effects in a couple of clicks. Save presets, bind them to hotkeys, and apply effects to yourself or to any creature you aim at.

![Effect window](docs/mod_window.png)

## Features

- **Effect window:** pick an effect, set its level and duration (or make it infinite), then apply it with a button.
- **Presets:** save your favorite effect setups, edit them, delete them (hold a preset to remove it) and bind a hotkey to each one.
- **Hotkeys:** a preset's hotkey applies it instantly, without opening the window.
- **Target switching:** choose whether hotkeys apply effects to yourself or to the creature you are aiming at.
- **Brush mode:** aim at creatures and the selected effect is applied to them instantly.
- **Clear effects:** remove all effects from the selected target with one key.

https://github.com/user-attachments/assets/e0ecc3c6-59d0-45ed-bd1c-2a6d392e9038

## Default keys

| Key | Action                                          |
|-----|-------------------------------------------------|
| `O` | Open the effect window                          |
| `C` | Switch the default target (yourself / creature) |
| `B` | Toggle Brush mode                               |
| `H` | Clear effects of the selected target            |

All keys can be changed in Options > Controls.

### For older versions, switch to previous branches.

<img src="docs/screenshot.png" alt="versions" width="400">

## Requirements

- Minecraft 26.3
- [Fabric Loader](https://fabricmc.net/use/)
- [Fabric API](https://modrinth.com/mod/fabric-api)

The mod is **client-side only**: it works on any server (and in singleplayer) without being installed there. It applies effects through the `/effect` command, so you need permission to use it (operator status, or cheats enabled in singleplayer).

## Installation

1. Install Fabric Loader and Fabric API.
2. Put the mod's `.jar` file into your `mods` folder.

## Building from source

```
./gradlew build
```

The finished mod is in `build/libs/` (use the file without `-sources` in its name). You need the Java version that Minecraft 26.2 requires.

## License

See [LICENSE](LICENSE).

## Issues

Found a bug or have an idea? Open an [issue](https://github.com/CheeKahTeaLow/fast_effects/issues).