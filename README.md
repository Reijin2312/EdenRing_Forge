# Eden Ring for NeoForge 26.1.1

[All versions](https://github.com/Reijin2312/EdenRing_Forge#versions) | [Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/edenring-forge)

This port combines [Eden Ring Reforked](https://github.com/ErzeKawek/EdenRing-Reforked/tree/3ac5718bc7973f8ace4c97dac0d66bbd995bc8ee) with content from [Eden Ring for Forge 1.20.1](https://github.com/Reijin2312/EdenRing_Forge).

## Build

Use JDK 25. The development build expects the following NeoForge libraries in sibling directories. Versions are configured in [gradle.properties](gradle.properties).

- `../BCLib-26.1/build/libs/bclib-26.1.15.jar`
- `../WunderLib-26.1/build/libs/wunderlib-26.1.5.jar`
- `../WorldWeaver-26.1/build/libs/worldweaver-26.1.20.jar`

Run `gradlew.bat jar` to build the mod in `build/libs`. Install the three libraries alongside the mod.

## Tests

Run `.\verify.ps1` from PowerShell to build the jar and run the server and client suites against it. The server suite also runs with Diskwing spawning disabled in an isolated test directory. The client needs a display. It creates a new local world, checks the models and biome distribution, travels through an Eden portal in both directions, opens the guide and checks the portal and painting again after reopening the save. Screenshots are saved to `run/screenshots` and the combined log is written to `verify.log`.

Run `gradlew.bat runGameTestServer` for the server suite alone. The tests live in `src/gametest` and are excluded from the mod jar.

The server tests exercise 52 world features, plant growth, composting, mob behaviour, equipment and portal mechanics. The client also turns through all 34 guide pages.

### Dedicated server

Run `python verify-network.py` on Windows after building the JAR. Use NeoForge 26.1.2.109 with the corresponding Minecraft artifacts cached locally. Review the Minecraft EULA before creating `build/network/server/eula.txt` with `eula=true`. Put the following client dependencies in `build/eden-compat/`:

- `Jade-mc26.1-NeoForge-26.1.12.jar`
- `jei-26.1.2-neoforge-29.54.0.123.jar`
- `mezz_config-26.1.2-neoforge-0.7.6-standalone.jar`

The test uses a fresh local world and a loopback-only server. It verifies client login and portal travel in both directions. Check `build/network/runClient.log` and `runServer.log` for diagnostics. JEI and Jade startup checks do not exercise every recipe or tooltip.

## Save compatibility

Use a fresh world for testing. The item registry follows Reforked. The ore drops `edenring:astrallium` and smelting produces `edenring:astrallium_ingot`. The Forge 1.20.1 port used different IDs for these items. No save conversion is included.

## Credits

Original Eden Ring by paulevs. NeoForge port by Raijin.

### Reforked contributors

* ErzeKawek (Main Dev)
* ChristopherJ123 (Dev)
* Villhume (Dev)
* y3z0n (Music)
* Firel (Music)
