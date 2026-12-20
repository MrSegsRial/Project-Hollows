# 0.0.8 verification report

This is a multiplayer release candidate. [Server and mesh evidence](verification/age/results.txt) · [LOW, GUI scale 1](docs/age/gate-low.png) · [ULTRA, GUI scale 2](docs/age/bosses-ultra.png)

## What ran

* Java 8u514, Forge 14.23.5.2860, Minecraft 1.12.2, GeckoLib PePYVhnE. Offline clean Gradle build including reobfJar, 25 tests passed, zero skipped. Archive CRC check passed. No AgeProbe or RecoveryProbe class in the shipped JAR.
* Final JAR on a loopback dedicated server with the saved test world. All 22 dungeon IDs and Annaza summoned successfully. Server accepted the E Ashjaw Gate command, restored both completed dungeons and the active Undead pack, and reported the completed sanctuary with Annaza spawned. A console appender error during batched commands dropped some terminal lines. The server's latest.log recorded all 23 successes. Forge also logged a Maven directory warning with the test classpath.
* Removal audit against 932d8bb. The active source no longer schedules Hollow simulation or registers the old species, crystals or conversion handlers. The projecthollow namespace, sanctuary data and System player keys remain. Annaza.java is unchanged. Two-pass sanctuary generation reached 29,282 of 29,282 and spawned Annaza. No full two-phase replay on this version.
* Unit tests covered 1,200 encounter plans, all Gate ranks and bosses, pack budgets, route coordinates, saved run round trips, duplicate final death rejection, 12 unique boss themes, roster resources, attack markers, XP and System progression. Geometry tests are independent of GPU rendering.

## Two-client dungeon test

On a fresh flat Normal world, two ordinary Forge clients joined the instrumented dedicated server. The test selected a natural Gate where available. It created the F+ Undead entrance because the initial natural rolls were Ashjaw. It selected a naturally generated F Ashjaw Gate for the second run.

The [test harness](verification/age/hollow/AgeProbe.java) positioned the players, invoked the portal's main-hand interaction, moved them to encounter triggers and applied server player damage. It awakened the profiles and prevented incoming damage to isolate progression. It did not simulate manual swordplay or natural exploration.

| Run | Pack | Boss | Result |
|---|---|---|---|
| Undead #3 | Four enemies, 20 XP each player | Rotten Warden, 225 XP split 112 and 113 | One diamond item entity, both players back in dimension 0 |
| Ashjaw #1 | One enemy, 14 XP each player | Goblin Warrior, 35 XP split 17 and 18 | One diamond item entity, both players back in dimension 0 |

Both profiles reached level 2 with three points. Both runs retained stage 4 through restart. These runs preceded the last block protection, summon and targeting changes. The final JAR startup and summon checks were separate.

The [recovery test](verification/recovery/hollow/RecoveryProbe.java) forced a death inside Gate #7 and processed a respawn request. The player returned to dimension 0 with 20 HP, level 2, 65 XP and three points, re-entered, disconnected and triggered dimension unload. The same account reconnected to dimension 88 with the same two saved enemy UUIDs, then retreated to dimension 0. The final uninstrumented server recovered stage 1 with two remaining after restart.

## Rendering

HIGH and ULTRA linked the Legion GLSL program. LOW ran with shaders disabled. Two bosses and an animated Gate rendered on software OpenGL. The two screenshots cover different GUI scales. The final night-lightmap adjustment compiled but was not recaptured. No physical N4020 test or GPU frame-time benchmark was available.

The Java mesh sweep used a synthetic pose at quarter-tick intervals over all 33 actions with 155 cues. Each quality sampled 5,744 frames. CPU timings include test instrumentation and JVM warm-up. They are single-run measurements without GL submission.

| Detail | Peak vertices | Total vertices | Mean CPU µs/sample |
|---|---:|---:|---:|
| LOW | 624 | 947,520 | 15.70 |
| HIGH | 1,200 | 1,831,104 | 12.10 |
| ULTRA | 1,968 | 3,009,216 | 19.45 |

## Open checks and limits

* Manual combat balance, individual hit arcs, phase changes, stagger, all 155 effects in live combat and larger multiplayer groups still need playtesting. Server socket sweeps use expanded player boxes. Spells use host arrow, support and radial damage logic. Some authored effects, including barrier behavior and moving ground waves, are approximations.
* Dungeons share a fixed connected room plan with family-specific materials, details and optional treasure. There is no automatic reclamation of abandoned cells. Extreme terrain, modded teleportation, server crashes mid-save and modified world borders were not tested.
* Use fresh worlds. The existing System world panel and combat input were tested on the 0.0.7 baseline. Only its key category changed in SystemClient. The full camera matrix and migration of populated 0.0.7 worlds were not repeated here. W-Engines retain the existing power-source interfaces. The baseline did not include a playable equipment system.
* Verification classes are opt-in source sets for disposable worlds. For a repeat run, include only verification/age or verification/recovery in the server's main Java source set through a temporary Gradle init script. Use two test clients for AgeProbe and a client named Observer for RecoveryProbe. Restart Observer after its scripted disconnection. Clean and rebuild without the extra source set before distribution.
