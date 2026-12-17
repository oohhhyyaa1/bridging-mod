# Hybrid Bridging

A client-side Fabric mod that lets you bridge without lining the crosshair up on a block face. When you right-click with a block and the crosshair misses, it places against the nearby face you were aiming closest to. Normal vanilla placement is untouched.

## Downloads

Get the JAR for your version from [Releases](https://github.com/oohhhyyaa1/bridging-mod/releases/latest) and drop it in your `mods` folder.

| Minecraft | JAR | Java |
|---|---|---:|
| 1.20 - 1.20.1 | `mc1.20.1` | 17 |
| 1.21 - 1.21.1 | `mc1.21.1` | 21 |
| 1.21.2 - 1.21.4 | `mc1.21.4` | 21 |
| 1.21.5 - 1.21.8 | `mc1.21.8` | 21 |
| 1.21.9 - 1.21.11 | `mc1.21.11` | 21 |
| 26.1 - 26.1.2 | `mc26.1` | 25 |
| 26.2 | `mc26.2` | 25 |
| 26.3 - 26.4.1 | `mc26.4` | 25 |

Requires Fabric Loader 0.16.10+. Fabric API is not needed.

## How It Works

The mod only acts when the crosshair targets nothing. It searches solid block faces around your feet, keeps those within `placementTolerance` of your line of sight and inside your normal interaction range, and prefers faces in the direction you are moving. The chosen face is handed to vanilla's own right-click handling, so cooldowns, arm swing and networking are unchanged.

It only builds below the level of your feet. It does nothing if your main hand holds something other than a block, and unless you are sneaking it will not click chests, crafting tables and other interactive blocks. It does not move you, turn your camera or extend reach. The offhand is used when your main hand is empty.

**Multiplayer:** this places blocks on faces your crosshair is not touching. Some servers and anti-cheat plugins forbid that. Check the rules before using it online.

## Configuration

The mod creates config/bridging-mod.json on first launch.

| Option | Default | Description |
|---|---:|---|
| enabled | true | Master toggle. |
| fallbackSearchRadius | 3 | Search radius, clamped from 1 to 5. |
| placementTolerance | 1.0 | Maximum distance from the crosshair ray segment, clamped from 0.01 to 1.5 blocks. |
| edgeAssistance | true | Prefers forward placements when floor support is missing ahead. |
| diagonalAssistance | true | Adds movement-alignment preference during diagonal movement. |

Malformed configuration falls back to defaults and the file is left as it is. Numeric values are sanitized when loaded.

## Building

Requires JDK 25 (it also produces the Java 17 and 21 builds).

```
./gradlew build                   # default target (1.21.1)
./gradlew build -Ptarget=1.20.1   # any file name in versions/
```

The JAR is written to `build/<target>/libs/`. On Windows use `gradlew.bat`. Unit tests run as part of `build`.

## License

See LICENSE for licensing information.
