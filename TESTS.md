# Verification report for 0.0.3

Environment: Minecraft 1.12.2, Forge 14.23.5.2860, Java 8u442, Gradle 4.9, Linux.

## Automated tests

Run `./gradlew clean build` with Java 8. All 13 JUnit tests passed. The five foundation and four spatial distortion cases exercise earlier mechanics. Four corruption cases check placement ranges and legacy data, deterministic ownership and atmospheric state, chunk index serialization and removal, fractional emission carry and overflow protection.

## Dedicated server

A local server loaded a copy of a 0.0.2 flat world. Both centers stayed at (653, 4, -59) and (661, 4, -59). Three recorded fissures remained in the checked Hollow. A radius-1,000 spawn on terrain with height 4 had center Y −195.29. It recorded 59 conversions in 96 attempts. After a restart with no intersecting chunks loaded, the manual step returned without loading terrain. A separate step on the smaller Hollow succeeded with four changes in 16 attempts.

A temporary server test harness controlled transformation rolls against real blocks in another flat world. It exercised 18 assertions across two starts, with no player required. It checked exclusion of air, bedrock, a chest and a block outside the sphere. It produced a corrupted grass block, a formation and buried ore. Those three yielded 23 initial EPC, with no second award on retry. At 68 mEPC/s, 15 one-second samples credited one whole EPC. Two overlapping Hollows still received 68 mEPC/s combined. Collapsing stopped new changes. The test also checked companion depth.

On restart the same three blocks retained their rate. A new Hollow received their emissions. Destroying the formation with drops lowered the rate to 28 mEPC/s. Replacing the grass left 25 mEPC/s from the ore. Manual removal left the ore intact. These checks used server block operations, not manual pickaxe mining. The harness is excluded from the distribution.

## Actual client

A temporary script drove a Forge development client with integrated server on a virtual display using Mesa software rendering. The test placed one of each material in a row, then moved the player between a Hollow, an overlap and the exterior. Screenshots showed the material models, crystal cluster, progressively changing ground, particles, tinted haze, fissures and the original exterior. See [the overlap screenshot](docs/anomaly.png).

The development setup needed two fixes included in build.gradle. Forge now sees resources alongside development classes, and runClient and runServer use the official Forge 2860 Side enum before MergeTool's incompatible development copy. Neither changes the installed Forge JAR. Several vanilla sound files were unavailable, so this visual test skipped the remaining asset download step. After the scripted shutdown saved the world, Gradle reported a disconnected daemon. The separate clean build and dedicated server are independent of that run.

## Limits

* No remote multiplayer client session, manual survival mining, shader pack, or low-end hardware benchmark was performed. The virtual display screenshots do not measure transition timing or frame rate.
* The radius-1,000 check covers placement and bounded processing. It does not simulate an entirely loaded 2,000-block-wide world. Populated boundary chunks require more work than fully enclosed ones. Many overlapping Hollows or long-running worlds with heavy contamination can cost more memory and CPU.
* Normal block changes use callbacks. Editors that directly replace chunk sections can bypass them. A rotating audit fixes stale indexed removals, but it does not discover missing records from externally inserted blocks.
* Contaminated sand, foliage, grass and logs are static shared materials. They do not retain vanilla metadata, gravity, decay or growth. Natural Hollow formation, biological corruption, Ethereals, industrial machinery and combat systems remain out of scope.
