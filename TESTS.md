# Into the Depths · 0.0.9 verification

## Build and coverage

The release starts at 0.0.8 candidate d039069 and integrates feature/artifact-catalog at 33ccf4d. The offline clean Gradle build ran reobfJar with Java 8u514 and Forge 14.23.5.2860 for Minecraft 1.12.2. **36 tests passed, zero failed or skipped**. The JAR passed its ZIP CRC check and contains 142 artifact item textures. No probe or screenshot classes are packaged.

* LayoutTest generated 32 seeds per rank and family, covering 384 plans. Each group contained more than five distinct paths and both presence and absence of treasure. Checks covered repeatable serialized plans, disjoint room footprints, parent connection sockets, flood-fill reachability of every floor tile with half-block steps, boss accessibility and saved column ordering. A separate NBT round trip retained the reward flag, return point, timer and active UUID. All-rank coverage is at plan level. The flood fill excludes decorations, enemies and temporary closed bars.
* DungeonTest checked 1,200 encounter budgets and boss selections. Loot bounds were sampled across all six ranks. The artifact test exercised 32 ordinary rolls per design, forced flawless rolls, malformed penalties and NBT serialization. The six-slot migration test checks the four legacy return items. Tests also cover the attribute engine, progression, effects and shared XP.
* `python -B artifacts/verify.py` matched every catalog definition, model and texture and confirmed 142 distinct alpha masks. The only resource change from 33ccf4d was mcmod.info. The shipped catalog, names and balance data match the feature branch.

## Two-client dedicated sessions

A local Forge server on Normal difficulty hosted two real Forge clients with GeckoLib PePYVhnE. The clients used software OpenGL with LOW and ULTRA settings. Test-only classes in [verification/depths](verification/depths) drove Minecraft inventory clicks, captured the framebuffer and advanced the scenarios. [First session](verification/depths/first.txt) · [After restart](verification/depths/restart.txt)

Both clients opened the survival inventory, moved six server-created stacks through the cursor into slots 46–51, removed slot 51 and re-equipped it. The server recorded six → five → six equipped items. Two +3 STR rings produced 16 Strength from 10. Equipped items survived a forced death and client respawn, travel in both directions, disconnect, server restart and reconnection. Both players restored six rings, 52 inventory slots including vanilla and Strength 16. The test used ordinary pickup clicks. Shift-click routing, every creative-mode interaction and conflicting inventory mods were not exhaustively tested.

| E Gate | Family | Boss | Collected artifact |
|---|---|---|---|
| 5 | Ashjaw | Goblin King | Ring of Small Courage |
| 6 | Hollowborn | Unyielding King | Tarnished Silver Ring |
| 7 | Ashjaw | Goblin King | Wolf Fang Ring |
| 8 | Hollowborn | Dead Commander | Wolf Fang Ring |

Each run logged incremental builds, encounter activation, one boss-room artifact pickup, one three-diamond stack and both players returning to distinct coordinates in dimension 0. The second pair included side rooms and the ambient-light adjustment. All four runs reported stage 4 with zero active enemies. The test harness invoked travel and placed players in rooms, protected them from ordinary incoming damage, used server player damage to finish encounters and invoked item collision for pickup. The checks exercise multiplayer state and loot. They do not measure the difficulty or prove every route by manually walking it.

## Captures

[Six equipped slots](docs/depths/inventory.png) · [Strength breakdown](docs/depths/strength.png) · [Derived breakdown](docs/depths/derived.png)

[Tribal pit](docs/depths/pit.png) · [Great hall](docs/depths/ashjaw.png) · [Legion nave](docs/depths/nave.png) · [Mausoleum](docs/depths/legion.png)

The 1000×650 captures use GUI scale 2. Both boss screenshots show separate top rows for Gate coordinates, rank, elapsed time and boss health. The timer measures occupied play time and has no forced deadline.

## Limits and reproduction

No physical Intel N4020, 4 GB load trial, long-term multiplayer stress test, full legacy-world migration or real-time crash during a loot write was tested. Idle cleanup frees construction buffers and archives parsed layouts, leaving persistent region files for Forge to unload. It does not reclaim disk space. The idle archive was round-tripped in a test. A live five-minute timeout with another party present was not exercised.

For reproduction, use a disposable local flat world and Java 8. Temporarily add verification/depths as a main Java source directory via a Gradle init script for both test clients and server. Connect two test accounts with empty inventories and let both families complete. Restart on the same world for the recovery path. This harness changes inventories, forces a death, moves players and kills monsters. Keep it off public servers. Run a clean build without the init script for distribution.

## Final uninstrumented check

After the scenario runs, the final build also restored idle leases on load and cleared leftover optional guard references at completion. The same clean reobfuscated JAR was installed on server and both clients. Both logged in together. The server restored four completed Gates with no active enemies and two level 3 profiles, each with Strength 16. [Console query results](verification/depths/clean.txt). Test startup used a cached Forge classpath and local offline accounts. Forge logged its Maven path warning, offline skin lookup failures and a console appender error during batched commands. The dedicated server log retained the query results. No test controls are in the release.
