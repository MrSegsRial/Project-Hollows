# 0.0.4.3 dodge cue

27 tests passed including attack countdown boundaries and follow-up hits. Dedicated Forge loaded and saved a copied 0.0.4.2 world. The one-time migration changed the old 20-tick value to 40. Client rendering and multiplayer timing remain unverified.

# Dash and Time Dilation · 0.0.4.2

Forge 14.23.5.2860 on Minecraft 1.12.2, Java 8u442, Gradle 4.9. [Previous verification and limitations](https://github.com/MrSegsRial/Project-Hollows/blob/58d6ce680ebefa347eb3177bf9ca6e09d01758de/TESTS.md)

## Automated tests

Clean build passed all 26 tests. The three new tests cover all eight input angles and neutral forward at two camera headings, four-step displacement, and protection eligibility before movement and on ticks 1–5. Direction coverage here is mathematical. The client exercised a subset.

## Actual Forge client with a staged encounter

[Silent video](docs/ethereals/dodge42.mp4) · [Server positions from the recording](verification/dash.txt)

The integrated survival client sent scripted movement requests through the normal mod channel. A scene controller positioned Heavies, selected an attack animation and applied a mob damage source in third person and a moving arrow damage source in first person during step one. Both registered a perfect dodge and health stayed at 20. These were timed damage calls. Natural hit selection, live arrow interception and manual key rebinding remain unverified.

The first run exposed vanilla restoring player coordinates during PlayerTick. With movement moved to WorldTick, a right dash from X 0.5 reached −0.046875, −1.25, −2.453125 and −3.0. A left dash returned to 0.5. Diagonal movement covered 3.5 blocks. A forward dash into a wall beginning at Z 5 stopped at Z 4.70, leaving the player hitbox flush against the wall. No movement correction warnings appeared in the final run.

## Instrumented dedicated server

[Probe source](verification/DodgeProbe.java) · [Observed ticks and positions](verification/field.txt)

In an empty superflat test copy, a server-started hook ran DodgeProbe.run on the Overworld. Two coincident fields of radius 100 used rates 0.15 and 0.50 for 20 ticks. The lowest rate won. Two Forge fake players passed the player exclusion check and direct event tests for starvation, magic and fall damage remained uncanceled.

| Subject | Age after 20 ticks | Age after 21 ticks |
|---|---:|---:|
| All ten Ethereals individually | 3 | 4 |
| Moving arrow | 3 | 4 |
| Source cow and out-of-range cow | 20 | 21 |
| World time elapsed | 20 | 21 |

Both Heavies stayed in charge and both Avians stayed in flight. Arrow displacement reached 2.9701 blocks then 3.9404. No tested entity retained the update block flag after a world step. World-start handlers between the timing listeners consumed 14.41 ms total over 20 ticks in this small fixture, about 0.72 ms per tick. This includes other handlers and excludes network load with online players. World time progressed normally. Redstone, machines, daylight and EPC were not independently benchmarked.

## Release JAR and remaining limits

The uninstrumented JAR started on a dedicated server with a copied 0.0.4.1 world. It reported 8/10 owned, the existing Petra Heavy UUID and owner, the chest at (0,4,54) and its unchanged 3 mEPC/s chunk marker. Save and shutdown completed. The probe and scene controller are excluded from the JAR.

* Real multiplayer, high latency, crowded fields, modded projectile classes, unloaded boundaries, and sprint, jump and water combinations need playtesting. Position corrections are server-driven. Client-only menus are checked on the normal input path. The server independently checks open containers.
* Dilation schedules whole entity updates, so motion can look stepped. Mounts and riders are exempt. Client animation timing may differ under packet delay. The gray effect uses a translucent overlay. The cues combine existing Minecraft sounds and particles. The virtual client used null audio and its development Gradle daemon disconnected during shutdown after capture. Audible balance remains unverified.
* The earlier same-callback rapid chunk reload issue remains open. No persistence hooks were changed.

JAR SHA-256 `19fd14505a7a4cb1c7cb3522f6530616a1a54228fec688c313fd951ef0469b90`
