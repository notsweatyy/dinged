# Dinged

**One (over the top) ding mod to rule them all!**

A mod that dings when it done loading stuff, basically [iChun’s Ding](https://modrinth.com/mod/ding) reincarnated! 

## Install

| Loader                  | Minecraft             | File       |
|-------------------------|-----------------------|------------|
| Fabric                  | 1.14+                 | `.jar`     |
| NeoForge                | 1.20.2+               | `.jar`     |
| Forge                   | 1.13.2+               | `.jar`     |
| Quilt                   | 1.14.4+               | `.jar`     |
| Babric / BTA            | b1.7.3 or BTA 7.x–8.x | `-babric-bta.jar` |
| Forge (using modloader) | 1.1 and 1.2.3–1.2.5   | `-forge-1.1-1.2.5.jar` |
| Risugami’s ModLoader    | a1.1.2_01–1.6.2 (experimental) | `-modloader.jar` |
| Forge                   | 1.3.2–1.6.4           | `-forge-1.3.2-1.6.4.jar` |
| Forge                   | 1.7.2 and 1.7.10      | `-forge-1.7.x.jar` |
| Forge                   | 1.8–1.12.2            | `-forge-1.8-1.12.2.jar` |
| Legacy Fabric           | 1.3–1.13.2            | `-legacy-fabric.jar` |

For standalone Risugami’s ModLoader, use Java 8. On early versions that scan only the Minecraft jar, install Dinged as a jar mod. If you use Forge, install only the matching Forge build.

Please note that legacy fabric 1.7.9 has a mapping issue in the loader, so the mod doesn't work.

For BTA, it uses a built-in ding if the assets hasn’t downloaded yet.

To change settings, edit `config/dinged/dinged.properties` to change the volume or sounds. Put custom .ogg or .wav files in `config/dinged/sounds/`. 


Supports:

- [Cloth Config API](https://modrinth.com/mod/cloth-config)
- [OneConfig](https://modrinth.com/mod/oneconfig)
- [Glass Config API](https://modrinth.com/mod/glass-config-api)


Dinged also skips its startup sound when it detects startup sound from [Ding](https://modrinth.com/mod/ding) or [Modern UI](https://modrinth.com/mod/modern-ui) (as they are the only ones that I could think of).
