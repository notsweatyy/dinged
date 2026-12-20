# Dinged · all-versions experiment

Dinged plays the experience-orb sound when the game starts, a world opens, a local world finishes saving on exit, or resources finish reloading. It builds on the original Fabric version in this repository and takes inspiration from [iChun's Ding](https://modrinth.com/mod/ding).

## Install

Put one copy of `dinged-2.0.0-experimental.1.jar` in the client's `mods` directory. Remove any previous copy of Dinged from that instance. The same jar targets all three loaders. Fabric API, Cloth Config and Mod Menu are optional.

| Loader | Intended range | Integration |
| --- | --- | --- |
| Fabric | 1.14 through 26.4.1 | Client tick mixin, Mod Menu and F8 |
| Forge | 1.14.2 through 26.4.1 where Forge is available | Forge tick event through 1.16.5, then a client tick mixin |
| NeoForge | 1.20.2 through 26.4.1 where NeoForge is available | Client tick mixin and NeoForge config factory |

The metadata has no upper Minecraft version bound. Later versions including 27.1 need testing. A loader accepting the jar does not establish that Minecraft's methods and fields still match.

## Settings

Open Dinged from the loader's Mods screen or Fabric's Mod Menu. On Fabric you can also press **F8** on the vanilla title screen. If a compatible Cloth Config is installed, the screen has a sound filename, volume slider and four switches. Without it, Dinged opens the file in Notepad on Windows or the desktop editor on other platforms.

The first client tick creates `config/dinged/dinged.properties` and `config/dinged/sounds/` in the instance working directory. You can edit the file directly. Changes apply on the next notification.

```properties
sound=
volume=100
gameLoaded=true
worldLoaded=true
worldSaved=true
resourcesLoaded=true
```

- Drop `ding.ogg` or `ding.wav` in the sounds folder to replace the default. With an empty filename, Dinged checks those names in that order and then uses Minecraft's sound. For another filename, set e.g. `sound=bell.ogg`.
- Use PCM WAV or mono/stereo Ogg Vorbis. Vorbis clips are limited to 16 MiB and 30 seconds. MP3 and Ogg Opus aren't supported.
- Volume ranges from 0 to 100. The vanilla sound uses Minecraft's sound manager. Custom audio and the built-in fallback chime use the system audio device and are independent of Minecraft's volume sliders.
- Startup and initial resource loading count as one notification. The world notification waits for a player and a closed loading screen. Save means the local world and integrated server have closed. It does not signal autosaves, server-side save confirmations or multiplayer disconnects.

## Build and verify

Use JDK 25 and run `./gradlew build` or `.\gradlew.bat build` on Windows. The universal jar is under `build/libs/`. The mod targets Java 8 bytecode for older clients. Run Minecraft with the Java version required by that game and loader.

The `common/` directory holds notifications, settings, audio, the Cloth Config bridge and Minecraft name mappings. Loader entry points and metadata are under `fabric/`, `forge/` and `neoforge/`. Only the legacy Forge tick adapter needs a separate version folder. The build compiles against the loader APIs and leaves them out of the jar.

The automated tests cover event ordering, local versus multiplayer exits, settings, sound selection, WAV and volume.

Headless checks during development verified Fabric Loader 0.20.1 tick and keyboard injections and sound API signatures on 1.14, 1.14.4, 1.16.5, 1.20.1, 1.21.5, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1. These checks used JDK 25 and a shared library classpath. Mixin can warn about missing alternate class names when selecting the target for a particular version.

Separate checks on clients remapped to Forge names covered 1.14.4, 1.16.5, 1.17.1, 1.20.1 and 1.21.11. Full Forge and NeoForge launches, the rendered settings screens and audible playback still need in-game testing.

Before marking a game/loader pair supported, run these in a real client.

1. Launch to the menu, join a world, then save and quit. Listen for one sound at each step.
2. Join and leave multiplayer. Check that leaving does not play the save sound.
3. Reload resources with F3+T. Check for a single sound when the overlay disappears.
4. Try the menu with and without Cloth Config, disable each switch, set volume to zero and try both custom file formats.

## Remaining scope

Earlier Minecraft releases, Babric, BTA (Babric), Java Agent, Legacy Fabric, LiteLoader, Risugami's ModLoader, NilLoader, Ornithe, Quilt and Rift still need dedicated validation or implementation. The built-in synthesized chime needs no Minecraft assets, but BTA first-launch asset downloading remains untested.
