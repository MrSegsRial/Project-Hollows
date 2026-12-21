# Essence of Power 0.0.9.1 verification

## Build and provenance

Integration branch `dev/essence-of-power-v0.0.9.1` includes release 694042d and systems 130c17d by ancestry. Integration commits 75977aa, d2a036f and 7013699 cover the isolated inventory window, encounter hooks and verification work. Earlier downloads remain intact.

The offline Gradle 4.9 clean build on Zulu Java 8u514 executed all 11 tasks including reobfJar for Minecraft 1.12.2 and Forge 14.23.5.2860. The server and both clients used GeckoLib PePYVhnE, SHA-1 abab17e7e19cba9ab575425a32419eb9db9cb876. Its annotation reports 3.0.30. The JAR CRC check passed. It contains 22 roster models, 142 artifact models and textures each, and 122 Essence OGGs. It excludes the multiplayer probes and old catalog fixture.

## Automated coverage

45 tests across 21 suites passed with zero failures, errors or skips. Run `bash gradlew clean build` and `python -B artifacts/verify.py`. The latter matched all definitions, models and reproducible textures with 142 distinct masks.

* Layout tests check determinism, connected floor tiles, sockets, separation, optional rooms and path diversity on 384 plans across both families and six tiers. The new routing test follows every ordered room pair on another sweep of 384 graphs and requires each hop to traverse a tree edge. Dungeon tests sample 1,200 encounter plans and check loot bounds.
* New tests cover all twelve resistance defaults, sampled contact tracks, Skeleton Archer markers and numerical flight at 6–19 blocks. Audio tests resolve both variants of each of 61 cues and check all boss cry and stomp IDs.
* A fixture from 694042d exercises 32 old-range rolls per design, including flawless rolls. All 4,544 validate against the current catalog with matching names, IDs and ranks. This samples historical definitions, not every possible private server override.
* Other checks cover old room defaults, archived UUIDs, returns, stone queues, completion and reward guards, ten-slot overflow migration, modifier limits, Gold arithmetic, Shop packet validation, XP sharing, level 200 and above-cap restores.

## Dedicated play sessions

Two actual Forge clients joined a loopback dedicated server on Normal, view distance four, using virtual displays and a null audio sink. Automation supplied player input, healing and positioning. Enemy navigation, attack selection, damage, projectile physics and animation messages ran in the game. No human playthrough or listening assessment was conducted. See [observations](verification/integration91/observations.txt) and [clean server extracts](verification/integration91/production.txt).

| Check | Observation |
|---|---|
| Archer | Initial shots spawned on time but fell short. After gravity correction six arrows spawned on shoot tick 21 and six hit, from 14 to about 18.7 blocks. Client samples advanced through draw and release. |
| Goblin King | Acquired at 32 blocks, closed to 2.56 and hit on attack tick 18. A deliberate teleport into the model led to separation and an edict hit on tick 15 at 1.59 blocks. Client attack samples advanced through ticks 2, 6, 11, 17, 21, 26 and 31. |
| Knockback | The King had 0.95 resistance and resisted 94 of 100 direct vanilla knockBack calls. This is a sample. Other ranks were checked by tests. |
| Pursuit | Two Scouts and a Fighter pursued from local Z 22.9–25.2 through a corridor to the entrance at Z 0.5. All reached within three blocks by sample 200. Scouts dealt damage at attack tick 6. |
| Gate and audio | Both clients logged one E+ Hollowborn Legion announcement for 136, 4, 168. No replay was observed on restart. Client events included attack, draw, release, impact, hurt, death, detection, footsteps, boss cry and stomps, crypt ambience and tribal drums. |
| Kill and completion XP | Scripted damage credited two awakened players against ordinary and boss enemies. In F Gate 6 two F+ kills and the E boss yielded (38 + 38 + 440) / 2 + 100 = 358 XP each. Both reached level 4 with 134 XP and 9 points. Repeating completion and restarting preserved both totals. |
| Physical chests | The F Gate held F+ ordinary essence and an E Dead Commander engraving alongside a Worn Signet. Another F run produced E+ Mage Marrow essence. Removing slot zero and retrying the grant left it empty. After restart the remaining ring and stones were present and both claimed slots stayed empty. |
| Equipment | Client cursor transactions equipped six rings per player. Window zero stayed at 46 slots. Both players kept 36 distinct stack counts and six rings through two Creative round trips and death with keepInventory enabled in the first session. |
| Restart and retest | The next scripted fill raced the sixth equip on one client. That player started and ended with 35 test stacks. The other kept 36. Both retained six rings across respawn, dimension transfers, reconnect and restart. The harness now waits for all six. On the clean build the empty slot was checked and filled. Before and after two additional round trips, server NBT predicates matched all 36 item IDs, slots and counts plus six equipment keys on both players. Profile inspection showed six flat bonuses per player in aggregate. |
| Mid-encounter save | Before stopping, a Scout was set to 7 HP and another killed by command. The clean reobfuscated JAR loaded the same world with both clients. UUID and NBT checks found the 7 HP Scout and Fighter. The defeated UUID was absent. Revisiting the original chamber kept Gate 7 at two guards. |

## Reproduction and limits

Use only a disposable test world for the probes. They change inventory, game rules, player positions and health. Build a separate instrumented copy with `bash gradlew -I verification/integration91/probe.gradle clean build`. Use it on the server and two fresh clients, a flat world at floor Y 4 and default dimension 88. Connect both, wait for DONE, stop cleanly and reconnect both for the chest and pursuit checks. The first two sessions used the earlier fixed-delay fill. The reload probe adds the corridor test. The final build also factors out the tested route hop, adds alternate chest locations and a shaman cue. Rebuild without the init script before distributing.

Two attempts to join during an intermediate session failed with a Forge handshake encoder error. Both clients subsequently connected after restarting the local server, including on the clean build. The cause remains unresolved. Console logging occasionally reported an appender error, so checks used the server file log as well. Offline skin requests and the nonstandard Gradle cache layout produced environment warnings.

Live tests sampled a subset of the roster. They do not establish balance, frame-perfect rendering, manual dodge quality, obstruction recovery for every room, every cue, every modded inventory interaction or high-latency behavior. The four optional Annaza cue pairs are packaged and registered. Her existing soundtrack remains in charge to avoid doubled cues. Paths operate in ticking chunks without permanent tickets. Creative chest destruction, hard crashes during a save, keepInventory off, an actual pre-update user world and physical N4020 performance were not independently tested. Shop sales and Gold restart evidence from the systems branch is retained in [the integration notes](CODEX1_INTEGRATION.md). Purchases and crafting are outside this release.
