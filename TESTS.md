# Ascension 0.0.5 verification

Forge 14.23.5.2860 · Minecraft 1.12.2 · Java 8 · Gradle 4.9

## Automated checks

The clean build passed 30 tests. The suite checks saved index order, 30 rig and motion pairs, 90 texture paths, 480 clips, 614 sound events referencing 1,534 distinct OGG files, pose sampling, core transforms, role attacks, marker boundaries, four-step dash travel, the protection window and frontal parry math. CombatPlan tests cover a feint, two contacts, chain and phase NBT, the one-way 50% transition, numeric multipliers and execution visibility. The test-only Duelist and scene controllers are absent from the JAR.

## Instrumented Forge dedicated server

[Probe](verification/AscProbe.java) · [Results](verification/ascension.txt)

Use only a disposable normal-difficulty superflat world. Copy the probe into a separate development copy under src/main/java/hollow. Invoke AscProbe.run with the Overworld during FMLServerStartedEvent. The probe writes test terrain, spawns mobs and changes game rules.

* Six Hollows converted fully exposed cows through the living event and added natural population members via the regular scheduler with the initial delay removed. The unit suite excludes Black Death. Transformation coverage used one mapped animal per roster.
* Thirty entities built animated core bounds. With overlapping 0.15 and 0.5 rates, all thirty and an arrow advanced three updates in twenty controlled passes, then resumed on the next pass. Both original and all four new Heavies matched their individual charge maxima on the sampled free step. Avians started in flight. Twenty mixed passes took 40.16 ms total on this instance, including the arrow and field processing. This is a short harness measurement without connected clients.
* Marker injection against high-health targets verified 69 contacts across 44 species/clip pairs. Includes sustained pulses, mutated limb attacks, fault slam and edge flurry. The probe advanced to attack frames directly. It did not measure the natural frequency of each move. Behind-target displacement succeeded on open grass and failed against sealed geometry.
* Forge fake-player attack events checked a sword deflection, one-use guard, recovery rejection, a second deflection after clearing the test timer, a rear miss and a red hit. A million-damage event from an isolated high-level attacker was canceled on dash tick four while field activation was locked and was allowed through on tick five. These are event checks. Full enchanted armor, totem use, latency, human reaction timing and the full boss lifecycle were not exercised.

## Actual Minecraft client

A development Forge client with an integrated survival server displayed six staged groups. The [renderer log](verification/rendered.txt) recorded all thirty unique IDs after the mesh passes. The scene controller selected clips and disabled autonomous combat. The client ran before the final cue metadata, entry sound and movement refinements. The launcher reported a Gradle daemon disconnect after Minecraft logged shutdown and world saving. Audio was routed to a null device. This confirms render execution, without judging every pose, flash, sound mix, or remote synchronization.

## Packaged release

The production JAR started on a dedicated server using a copy of the 0.0.4.3 test world. The owned population stayed at 8/10, the existing Petra Heavy retained its UUID and Hollow owner, and a marked chest retained its block and 3 mEPC/s chunk marker. Save and shutdown completed. A custom 5.25-block distance survived while cooldowns migrated from 14 and 160 to 10 and 80. The old default distance migrated to 4 on the earlier probe installation.

JAR SHA-256 `6bd40e74eee628c59e2ba678a83ef17d0481083de51ae5584771b713e59dec1a`

## Remaining limits

* No live multiplayer session, extended stress run, third-party weapon compatibility test or full hand-played parry run. The R binding is unassigned if another control has already reserved it. Dilation uses whole update steps, so slowed movement can appear stepped.
* The high-level host is unregistered. Encounter-specific target policy, renderer, weapon socket data, timings, final balance and spawn rules belong to the future encounter. No Annaza mob or placeholder ships.
* The [earlier same-callback chunk reload issue](https://github.com/MrSegsRial/Project-Hollows/blob/58d6ce680ebefa347eb3177bf9ca6e09d01758de/TESTS.md) remains open. Back up both world and config before upgrading.
