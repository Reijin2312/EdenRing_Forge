# Eden Ring for Forge and NeoForge

Explore floating islands in the rings of a distant planet. Build a portal, discover alien forests and meet the creatures that live among the islands.

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/edenring-forge) | [Report a bug](https://github.com/Reijin2312/EdenRing_Forge/issues)

## Versions

| Minecraft | Loader | Source and build instructions |
| --- | --- | --- |
| 1.20.1 | Forge | [main](https://github.com/Reijin2312/EdenRing_Forge/tree/main) |
| 1.21.1 | NeoForge | [neoforge-1.21.1](https://github.com/Reijin2312/EdenRing_Forge/tree/neoforge-1.21.1) |
| 1.21.11 | NeoForge | [neoforge-1.21.11](https://github.com/Reijin2312/EdenRing_Forge/tree/neoforge-1.21.11) |
| 26.1, 26.1.1, 26.1.2 | NeoForge | [neoforge-26.1](https://github.com/Reijin2312/EdenRing_Forge/tree/neoforge-26.1) |
| 26.2 | NeoForge | [neoforge-26.2](https://github.com/Reijin2312/EdenRing_Forge/tree/neoforge-26.2) |
| 26.3 | NeoForge | [neoforge-26.3](https://github.com/Reijin2312/EdenRing_Forge/tree/neoforge-26.3) |
| 26.4, 26.4.1 | NeoForge | [neoforge-26.4](https://github.com/Reijin2312/EdenRing_Forge/tree/neoforge-26.4) |

## Installation

Install the mod and its libraries for the same Minecraft version and loader on both the client and the server.

- **Forge** requires [BCLib](https://github.com/Reijin2312/BCLib_Forge) and [WunderLib](https://github.com/Reijin2312/WunderLib_Forge)
- **NeoForge** requires [BCLib](https://github.com/Reijin2312/BCLib-New-Dawn), [WorldWeaver](https://github.com/Reijin2312/WorldWeaver-New-Dawn) and [WunderLib](https://github.com/Reijin2312/WunderLib-New-Dawn)

Start a fresh world when moving from Forge to NeoForge. Some Astrallium item IDs changed and the port does not convert existing saves.

## Building the Forge version

Use JDK 17. For a local build with the libraries, place their Forge sources in `../BCLib-1.20.1` and `../WunderLib-1.20.1`. Run `gradlew.bat build` on Windows or `./gradlew build` on Linux and macOS. The mod jar is in `build/libs`.

For NeoForge, open the branch for your Minecraft version above. Each branch includes its own build instructions and client and server tests.

## Credits

These unofficial ports are based on Eden Ring by Paulevs and [Eden Ring Reforked](https://github.com/ErzeKawek/EdenRing-Reforked/tree/3ac5718bc7973f8ace4c97dac0d66bbd995bc8ee) by ErzeKawek, ChristopherJ123 and Villhume. Music by y3z0n and Firel.
