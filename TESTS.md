# Verification for 0.0.4 — Ethereal Awakening

Tested on Linux, Java 8u442, Gradle 4.9, Forge 14.23.5.2860 and Minecraft 1.12.2. Use a backup of the entire world for upgrades. The [earlier crystal test report](https://github.com/MrSegsRial/Project-Hollows/blob/90f7fe28db48ccc8e7f95b45ef1b3c437c728845/TESTS.md) describes 0.0.3.1 coverage.

## Clean build

All 20 JUnit tests passed. Run `./gradlew clean build` on Java 8. The 17 earlier tests cover Hollow lifecycle, fissures, membership, contamination, crystals and persistence. Three additional tests exercise all rig clips and finite nucleus transforms at half-tick intervals, 342 unique packaged audio references, saved population state and supported variants.

The release JAR includes ten rigs, ten motion sets, three texture passes per species and 342 original Vorbis takes. The editable models, staging scripts, gallery, server probes and demonstration files are excluded from the JAR.

## Dedicated server with the packaged mod

A copy of a 0.0.3.1 flat world kept its Petra Hollow, existing terrain and crystal data. Console checks over multiple starts confirmed the following.

* An owned Petra Heavy retained its UUID and owner. A mismatched Irradiant spawn inside that Hollow was rejected. Unowned Irradiant Heavy and Avian test spawns worked outside it.
* A cow retained tolerance 184. Dose increased from approximately 1.29 to 2.58 across the two observations. Setting it to 184 removed the cow. Population increased from one Heavy to eight members after conversion and the pending six-member wave. The next restart still reported eight members, zero pending and a continuing spawn timer.
* The server accepted sprint and aggression preview commands. A marked chest contributed 3 mEPC/s, resisted a second mark and passed a vanilla block check on restart.

## Instrumented dedicated server

A separate temporary Forge build exercised server methods with controlled RNG, entities and time. The checks are independent of JUnit. They did not require a human player.

* No natural members appeared by second 19. Five appeared at 20 and one more appeared 75 seconds later without needing passive creatures. The final radius-1,000 fixture kept 1,192 chunks loaded before and after 95 direct population passes. Those passes took 10.96 ms total using System.nanoTime, including initial placement. This is one subsystem sample, excluding the intervening game ticks and other systems.
* All ten skeletons produced usable animated core bounds for each clip. All catalogued sound events were registered. A Petra Humanoid left a 100-health test target untouched through tick 6, dealt six at tick 7 and dealt no extra damage at tick 8. A four-point hit aimed through its nucleus removed eight health. Death and a repeated release deducted 250 EPC in total.
* A chest retained its original tile object and seven diamonds when marked. Repeated exposure processing converted a saturated cow once. Heavy AI passed through acceleration, sprint, charge transitions, charge and braking. The Avian entered takeoff and flight after its spawn clip.
* A saved chunk unloaded and reloaded with the same nine population records, creature owner and chest marker. Triggering collapse removed the tested owned Heavy without further EPC loss.
* **Rapid reload caveat.** A forced unload and immediate reload of a newly generated chunk in the same server callback intermittently returned fresh terrain, losing even the vanilla chest in that fixture. Waiting for a completed save and disk I/O before requesting the chunk passed. Normal restarts passed. The cause of the same-tick failure is unresolved. No forced global flush was added to gameplay.

## Actual Minecraft client

A scripted development client ran under Xvfb and software OpenGL with the default textures. The first launch staged only Petra Humanoid. Its articulated body and luminous core were visually checked before the remaining nine were imported. The [ten images](docs/ethereals) are game-window captures. Further launches showed attack poses, flight, Radiance, sprint and charge, and a tinted row of non-cubic stairs.

The [silent combat clip](docs/ethereals/combat.mp4) shows a Heavy, Irradiant Humanoid and Irradiant Avian engaging stationary iron golem targets in a flat test world. A scene controller selected the targets and cameras. Combat ran on the integrated server. The 1200×720 software client reported roughly 2–14 FPS while recording and running concurrent builds, with a median near 8 FPS. This is not a hardware GPU benchmark. Client launch logs included missing vanilla sound files, legacy dependency scanner warnings and a lost Gradle daemon connection after captures and Minecraft shutdown. The separate clean build passed.

## Known limits

* Sound registration and playback dispatch were exercised using a null audio output. Audible mixing, exact alignment on remote clients, and clipping under heavy concurrency were not verified. The recording contains no audio.
* Only the Heavy has the armored exterior multiplier. Direct hits use the animated nucleus's enclosing box after vanilla body targeting. A protruding core cannot be hit if the original attack misses the entity. Blending and latency can shift the visual contact point. Motion transitions, landing, every impact, player status effects and remote multiplayer were not all tested end to end.
* Stock stairs and a vanilla chest were exercised. Third-party inventories, custom render layers, shader packs, protected areas, and modded machine or creature behavior need modpack testing. Special renderers can have no visible overlay. Markers track registry identity and can survive an immediate same-ID replacement. Use exclusions for sensitive machines.
* Species mappings are opt-in for modded entities. Conversion requires space and population capacity. No player terminal transformation, cure or equipment system is included. A third-party mod deleting entities without a normal death can leave stale membership. The world registry and region files should be backed up together.
* There is no offline population catch-up. Population work is bounded by attempts, while collecting candidate chunks and accounting markers still scales with loaded terrain. Long-running crowded servers, extreme marker density, dimension transfers, and hostile save edits remain unverified.
