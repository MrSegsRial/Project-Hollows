# Vesper, the Tollkeeper

This is a full Project Ascension 0.0.9.1 feature build for Forge 14.23.5.2860, Minecraft 1.12.2 and Java 8. Use a separate test profile and replace the previous Project Ascension jar. Keep the project's GeckoLib 3 dependency (Modrinth version PePYVhnE). No Epic Fight or 1.20 assets from other mods are required.

In a non-Peaceful test world with cheats, face south on an open floor with at least 8 blocks of headroom. Use a geared Survival player for combat.

    /summon projecthollow:vesper ~ ~ ~6 {Rotation:[180f,0f]}

Vesper is an S-rank boss. Existing Gate selection ends at D+ and remains unchanged. No natural spawns. Future encounter code can call Roster.find("vesper").create(world) and assign the instance and room before spawning. A qualifying player kill uses the existing engraved boss stone roll and the participation-based S boss XP schedule (15,200 XP pool by default). Keep mob loot enabled. Avoid assigning a second stone from a future global drop handler.

## Combat clock

The inherited Raider controller owns server attacks, navigation, facing, parries, stagger, saved phase and the 50% threshold. Default tuning in monsters.vesper is 1,024 HP, 24 armor, 0.285 movement speed and 44 raw damage. Heavy blows use 1.5× damage. These are provisional balance values.

| Action | Duration in ticks | Contact or event |
|---|---:|---|
| Spawn | 64 | Turns toward nearby Survival player |
| Cleave | 49 | 26 |
| Knell | 68 | 36 heavy |
| Eclipse | 64 | Phase II at 33, five-block pulse at 40 |
| Vespers | 74 | 16, 26, 51 heavy finisher |
| Midnight | 81 | Forward step at 16, heavy impact at 45 |
| Stagger | 23 | No damage |
| Death | 76 | No damage |

Phase I chooses Cleave or Knell. Phase II chooses Midnight, Vespers or Knell. The host tests a swept axe edge against expanded player boxes from each marker through two more ticks. Anticipation ends at the first contact. Recovery follows the final window, then seven ticks of shared cooldown. Midnight's vertical travel is animated on the rig. The collision body stays on the ground. The run cycle handles pursuit, with walk available for future use.

## Editing

Run python tools/vesper/forge.py, then motion.py and export.py in that same directory from the repository root, using Python 3 with Pillow, NumPy and SciPy. Intermediate resources live in build/vesper. Export updates dedicated Vesper entries in the existing JSON catalogs. Review diffs after edits. Half-tick poses drive GeckoLib, and integer samples of both axe endpoints drive Legion procedural trails and collision. Non-looping clips omit the first two ticks for the existing Raider blend. The dedicated full-bright mask pulses faster after Eclipse.

Build with Gradle 4.9 and Java 8 using ./gradlew build. The optional verification/vesper/test.gradle init script adds a development-only runClient capture that creates a disposable world, moves and heals the tester, forces half health and exits. Never include the script in a release build.

## Verification

Java 8 clean build passed 41 tests. Re-export matched all seven generated resources byte for byte. The integrated client showed the model, attacks and phase HUD. On a stationary, repeatedly healed test player the server logged 200 to 134 HP after Knell and Midnight, and 200 to 156.83 after Eclipse. The test forced the phase threshold. The separate wide capture backs away after attack selection. The Gradle client daemon disconnected during shutdown after capture. No dedicated multiplayer, loot or balance playthrough was performed for this boss.
