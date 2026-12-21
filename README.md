# Dinged

**One (over the top) ding mod to rule them all!**

A mod that dings when it done loading stuff. Basically [iChun’s Ding](https://modrinth.com/mod/ding) reincarnated. 

## Install

| Loader                  | Minecraft             | File       |
|-------------------------|-----------------------|------------|
| Fabric                  | 1.14+                 | `.jar`     |
| NeoForge                | 1.20.2+               | `.jar`     |
| Forge                   | 1.13.2+               | `.jar`     |
| Quilt                   | 1.14.4+               | `.jar`     |
| Babric / BTA            | b1.7.3 or BTA 7.x–8.x | `-babric-bta.jar` |
| Forge (using modloader) | 1.1 and 1.2.3–1.2.5   | `-forge-1.1-1.2.5.jar` |
| Forge                   | 1.3.2–1.6.4           | `-forge-1.3.2-1.6.4.jar` |
| Forge                   | 1.7.2 and 1.7.10      | `-forge-1.7.x.jar` |
| Forge                   | 1.8–1.12.2            | `-forge-1.8-1.12.2.jar` |
| Legacy Fabric           | 1.3–1.13.2            | `-legacy-fabric.jar` |

Please note that legacy fabric 1.7.9 has a mapping issue in the loader, so the mod doesn't work.

For BTA, it uses a built-in ding if the assets hasn’t downloaded yet.

To change settings, edit `config/dinged/dinged.properties` to change the volume or sounds. Put custom .ogg or .wav files in `config/dinged/sounds/`. 


Supports:

- [Cloth Config API](https://modrinth.com/mod/cloth-config)
- [OneConfig](https://modrinth.com/mod/oneconfig)
- [Glass Config API](https://modrinth.com/mod/glass-config-api)


Dinged skips its startup sound when it detects an enabled startup sound in Ding or Modern UI. For other mods, set `gameLoaded=false` to silence only Dinged’s startup sound.
