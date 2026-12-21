# Installing Essence of Power 0.0.9.1

1. Back up the entire server, including worlds, player data, mods and configuration. Trial the update on a copy of your 0.0.9 world. The [0.0.8 release candidate](https://github.com/MrSegsRial/Project-Hollows/tree/d0390696b9e6c39d585896b42e327a26c0f1269c/downloads) is preserved. The 0.0.7 branch `crimson-ascension-v0.0.7` at `932d8bb` and its downloads remain available. Removing registered Hollow blocks and entities can trigger missing mappings and permanent loss in converted saves. Never approve a conversion on your only copy.
2. Use 64-bit Java 8, Minecraft 1.12.2 and [Forge 14.23.5.2860](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html).
3. Install [GeckoLib Forge 1.12.2 3.0.31](https://modrinth.com/mod/geckolib/version/PePYVhnE). The original artifact has SHA-1 `abab17e7e19cba9ab575425a32419eb9db9cb876`. Forge reports 3.0.30 from the upstream annotation.
4. Place that dependency and `projectascension-0.0.9.1.jar` in both client and server mods directories. Remove earlier Project Hollow and Ascension builds from those directories. The registry and network identity remain `projecthollow`. Leave source archives outside mods.
5. Start on Normal difficulty. Confirm dimension 88 is free or set the same free ID on both sides before creating the world. Keep the ID unchanged thereafter. Restart after editing config. Use a server view distance of at least four chunks for Gates or six for sanctuary construction.
6. Join and use the [operator guide](README.md) for a quick test. Look in newly generated terrain for natural Gates.

## Migrating from Into the Depths

Stop the server cleanly and preserve a matching backup of the world, player files, configuration and old JARs. Install the same build on every client. Keep the original dungeon dimension ID. Compare the JAR with the SHA-256 file in downloads.

On first boot the server creates config/ascension-artifacts-091.json. The earlier ascension-artifacts.json stays on disk but is inactive. Before admitting players, stop the test server, port any custom ranges, pools and flawless chances by ID and restart. Keep all IDs, ranks and names unchanged. Existing rolls and equipped stacks are retained. This update cannot reconstruct items already lost to an earlier Creative overwrite.

Review the new essence settings in [CONFIG](CONFIG.md). The XP curve applies to saved progress on restore. Existing levels, allocated and unspent points survive. XP can advance several levels. Characters already above 200 keep their level. Gold and ring data travel with PlayerPersisted. Check /phsystem PLAYER inspect and /phgold PLAYER, then verify equipment in Survival before and after switching modes.

Generated rooms keep their saved geometry and encounter flags. Old claimed rewards stay claimed. Pre-update defeats do not grant retroactive stones or participation credit. Clear or back up any active runs before updating. To roll back, stop and restore the matching backup as a unit.

## Graphics

On slower systems choose LOW and turn off vfxShaders in config/projecthollow.cfg. Select Low separately inside the System settings. Reduce render distance before adjusting server combat. No shader pack is required.

## Rebuild

Use a Java 8 JDK and `bash gradlew clean build`. The wrapper uses Gradle 4.9. ForgeGradle downloads Forge, stable 39 mappings and the pinned Modrinth dependency. Use the reobfuscated JAR in build/libs. The compiled roster is checked in. To regenerate it, extract dungeon_assets from upstream commit 7044161 and run `python tools/bake.py /path/to/dungeon_assets` with NumPy and SciPy installed. The verification directory is outside the normal build. Never distribute a build with test probes injected.
