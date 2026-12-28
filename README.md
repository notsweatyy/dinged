# Dinged

**One (over the top) ding mod to rule them all!**

A mod that dings when it done loading stuff, basically [iChun’s Ding](https://modrinth.com/mod/ding) reincarnated! 


## Install

| Loader                | Minecraft       | File                     |
|-----------------------|-----------------|--------------------------|
| Fabric                | 1.14+           | `.jar`                   |
| NeoForge              | 1.20.2+         | `.jar`                   |
| Forge                 | 1.13.2+         | `.jar`                   |
| Quilt                 | 1.14.4+         | `.jar`                   |
| Forge                 | 1.8–1.12.2      | `-forge-1.8-1.12.2.jar`  |
| Forge                 | 1.7.2 and 1.7.10 | `-forge-1.7.x.jar`       |
| Forge (using modloader) | 1.1 and 1.2.3–1.2.5 | `-forge-1.1-1.2.5.jar`   |
| Forge                 | 1.3.2–1.6.4     | `-forge-1.3.2-1.6.4.jar` |
| Babric / BTA          | b1.7.3 or BTA 7.x–8.x | `-babric-bta.jar`        |
| Legacy Fabric         | 1.3–1.13.2      | `-legacy-fabric.jar`     |
| Rift                  | 1.13–1.13.2     | `-rift.jar`              |
| Ornithe |~a1.0.1_01–1.14.4| `-ornithe.jar` |
| Risugami’s ModLoader  | a1.1.2_01–1.6.2 | `-modloader.jar`|

For Rift, use Java 8 and put the `-rift.jar` build in `mods/`. Compatible versions of [Rift Mod List](https://github.com/shedaniel/Rift-ModList) can open the config file.

For Ornithe with Fabric or Quilt, put only the `-ornithe.jar` build of Dinged in `mods/`. The mod should work without Ornithe Standard Libraries.

For Risugami’s ModLoader on a1.1.2_01 to b1.4_01, the mod can only be installed by merging it to minecraft.jar. You can just put it in the mod folder for b1.5_01 and onwards.

Please note that legacy fabric 1.7.9 has a mapping issue in the loader, so the mod doesn't work on that version only.

The mod will try to play a built-in sound if the game could not play a sound. 

To change settings, edit `config/dinged/dinged.properties` to change the volume or sounds. You can add custom sounds by adding .ogg or .wav in `config/dinged/sounds/`. 

Supports:

- [Cloth Config API](https://modrinth.com/mod/cloth-config)
- [OneConfig](https://modrinth.com/mod/oneconfig)
- [Glass Config API](https://modrinth.com/mod/glass-config-api)

Dinged also skips its startup sound when it detects startup sound from [Ding](https://modrinth.com/mod/ding) or [Modern UI](https://modrinth.com/mod/modern-ui) (as they are the only ones that I could think of).

## Planned loader support

yeah this ding mod is over the top

| Loader  | Target Minecraft versions |
|---------|---|
| [LiteLoader](https://www.liteloader.com/download) | 1.3.2–1.12.2 |
| [NilLoader](https://git.sleeping.town/exa/NilLoader) | b1.7.3–1.8.9 initially, starting with the endpoints |
| Java Agent | rd-132211 through the latest Java Edition release |
 
