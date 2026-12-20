# 0.0.7 release verification

The world-space client update passed 44 tests and nine camera and GUI-scale combinations. See [System verification](SYSTEM.md#world-space-verification). The original release results follow.

The release branch starts at dev/unified-crimson-system commit 02e31bb. OpenJDK 8u514, Gradle 4.9 and Forge 14.23.5.2860 completed clean build including reobfJar. All 43 tests passed in 16 suites, with no skips. The packaged classes target Java 8. Archive checks found no probe shaders, probe classes, client gallery or scripted encounter harness.

A Forge universal dedicated server and two Minecraft 1.12.2 clients loaded the identical release JAR using cached runtime libraries and a loopback offline test world. Forge logged the expected version change from 0.0.7-crimson.1. Both profiles retained their previous values.

| Player | Level | XP | Available points |
|---|---:|---:|---:|
| Observer | 4 | 975 | 9 |
| Fighter | 8 | 2167 | 21 |

Both clients connected on LOW. Observer linked Flow. Fighter used shaders disabled. Both observed the death message when Annaza killed Fighter. A vanilla summon supplied a 500 HP boss for this check. After a save, dedicated restart and Observer reconnect, inspection returned the same boss UUID at 500 HP in Phase II idle and the same Observer profile. Both compressed player saves also restored independently. Attempts to grant XP and spawn a test encounter with removed commands were rejected.

The earlier [two-client integration run](UNIFIED.md) covers forced shader failure, attack timing and XP sharing. This release smoke test used software GL, without a physical low-end GPU, online authentication or a long-duration load test. It verifies a copied development world, not every historical save or mod combination. The test environment emitted library-path, offline skin lookup and terminal logging warnings. None prevented the connections or save checks. Back up before upgrading.

---

# 0.0.6 verification and limits

[Evidence](verification/judge.txt) · [Ascension baseline](https://github.com/MrSegsRial/Project-Hollows/blob/ef97efd/TESTS.md)

## Automated checks

Java 8, Forge 14.23.5.2860, Minecraft 1.12.2. Gradle 4.9 clean build and reobfuscation succeeded. All 32 JUnit tests passed. The distribution contains 1,586 OGG files including 52 for Annaza. Test controllers are outside the mod.

* The roster suite checked 30 stable species IDs, texture sets and 540 clips. The Judge suite checked 30 guard definitions and 30 seven-tick reactions, sampled all 60 Annaza clips including ten parry poses on both skeletons, checked finite transforms and matched 25 impact markers to trajectories. This covers asset data. It cannot assess animation quality in motion.
* NBT tests include formation birth, missing legacy birth, stage retention, six faces, Hollow state and residue. The server config contained 40/4/32 and the migration flag. No exhaustive customized config matrix or three-hour growth run.
* A dedicated release server opened a copy of the prior save. It reported 8/10 owned, the same Petra Heavy UUID and owner, an intact chest and its existing chunk marker. On another save the encounter record was visible before the palace chunk loaded. After moving world spawn to the palace and restarting, inspection found the same UUID, 1,200 HP, Phase II and the center floor block. This probe had forced Phase II at full health.

## Injected checks on a dedicated server

JudgeProbe was added only to a test build at server start. It restored the survey/build cursor at 18,240 of 29,282 and finished one sanctuary. The Hollow had no ordinary population index. Twenty travel calls at each injected gait covered 3, 6 and 12 blocks on level ground. AI gait selection on uneven ground was outside this measurement.

A simulated sword user in Protection IV diamond supplied an attack event and inherited damage handling. Four separately injected Verdict frames at 35, 46, 57 and 68 produced binds 1–4 and left 20 HP. Parry state was cleared between frames. Twin Crimson at dash age 1 left 20 HP and triggered perfect dodge. Age 6 left 0 HP. These tests exercised contact geometry and event handling. They do not establish that a human can complete the uninterrupted sequence over a network.

## Client playback

[Phase I](docs/judge/phase1.png) and [Phase II](docs/judge/phase2.png) are direct Minecraft framebuffer captures. Gallery drove the integrated client on a software display, moved a creative camera, accelerated construction, hid the HUD and set health to 45% for the transformation. The server reported the phase change. The first run revealed a vanilla 1,024 HP cap. Both sides subsequently reported 1,200 using a dedicated attribute. The development client logged legacy ASM module scanning and missing sound warnings. Audio used a null device. Some capture launches ended with a Gradle daemon disconnect after screenshots. The separate production build passed.

## Corruption profile

LoadProbe ran three batches of 400 simulated scheduling iterations on Forge per version with eight Petra records including a radius-1000 Hollow. Only one Hollow effectively contributed distributed attempts. The terrain and loaded chunk counts differed. Timings cover accumulated work per batch, in milliseconds.

| Version | Distributed | Local spread | Crystals | Distributed attempts per batch | Loaded chunks before and after |
|---|---|---|---|---:|---|
| Before | 31.7, 35.8, 15.3 | 19.0, 6.8, 5.9 | 13.4, 11.0, 6.5 | 640 | 1378 → 1378 |
| 0.0.6 | 18.4, 8.9, 7.6 | 12.7, 17.3, 3.8 | 10.7, 10.2, 6.7 | 40 | 1350 → 1350 |

Distributed work dropped by 16× in sample count. Local spread remains variable. Loaded candidate queues, staggered passes and fewer neighbor notifications reduce bursts. Vanilla lighting and client mesh rebuilds still occur. The world profile includes other maintenance. No isolated rendering, index, lighting or particle timings, sustained exploration benchmark, or Celeron FPS claim.

A fresh Forge control without Project Hollow lost 0/32 chests on immediate reload and 0/32 after waiting. A prior control lost one on immediate reload. The intermittent same-callback issue remains unresolved. No global save or chunk-loading patch was applied.

## Still to verify

No human-played combat. Test all eight moves end to end, live sword alignment and sweep boundaries, shield and HUD timing, latency, death prevention, sealed blink cases, time dilation through a full combo, defeat/reload and multiplayer retreat. Check ordinary guards and Avian blends visually, other variants, overlapping skies, entry/exit fades and compatibility with other renderers. Palace tests used flat terrain. Back up saves and avoid Peaceful. See the [encounter guide](ENCOUNTER.md) for site restrictions.
