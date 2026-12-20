# Installing The Age of Ascension

1. Back up the entire server, including worlds, player data, mods and configuration. Start with a new world. The [0.0.8 release candidate](https://github.com/MrSegsRial/Project-Hollows/tree/d0390696b9e6c39d585896b42e327a26c0f1269c/downloads) is preserved. The 0.0.7 branch `crimson-ascension-v0.0.7` at `932d8bb` and its downloads remain available. Removing registered Hollow blocks and entities can trigger missing mappings and permanent loss in converted saves. Never approve a conversion on your only copy.
2. Use 64-bit Java 8, Minecraft 1.12.2 and [Forge 14.23.5.2860](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html).
3. Install [GeckoLib Forge 1.12.2 3.0.31](https://modrinth.com/mod/geckolib/version/PePYVhnE). The original artifact has SHA-1 `abab17e7e19cba9ab575425a32419eb9db9cb876`. Forge reports 3.0.30 from the upstream annotation.
4. Place that dependency and `projectascension-0.0.9.jar` in both client and server mods directories. Remove earlier Project Hollow and Ascension builds from those directories. The registry and network identity remain `projecthollow`. Leave source archives outside mods.
5. Start on Normal difficulty. Confirm dimension 88 is free or set the same free ID on both sides before creating the world. Keep the ID unchanged thereafter. Restart after editing config. Use a server view distance of at least four chunks for Gates or six for sanctuary construction.
6. Join and use the [operator guide](README.md) for a quick test. Look in newly generated terrain for natural Gates.

## Graphics

On slower systems choose LOW and turn off vfxShaders in config/projecthollow.cfg. Select Low separately inside the System settings. Reduce render distance before adjusting server combat. No shader pack is required.

## Rebuild

Use a Java 8 JDK and `bash gradlew clean build`. The wrapper uses Gradle 4.9. ForgeGradle downloads Forge, stable 39 mappings and the pinned Modrinth dependency. Use the reobfuscated JAR in build/libs. The compiled roster is checked in. To regenerate it, extract dungeon_assets from upstream commit 7044161 and run `python tools/bake.py /path/to/dungeon_assets` with NumPy and SciPy installed. The verification directory is outside the normal build. Never distribute a build with test probes injected.
