# Ashjaw Gate bosses

![Shared scale](court.png)

[20 fps combat reel](court.mp4) · [Boss index](boss_index.json) · [Tuning defaults](bosses.json)

| Gate | Boss | Scale | Triangles | Actions | Physical contacts in server ticks |
|---|---|---:|---:|---:|---|
| F | [Warrior](warrior.json) | 1.12 | 360 | 12 | attack 13, combo 12/23, overhead 21 |
| F+ | [Champion](champion.json) | 1.23 | 432 | 13 | attack 14, bash 11, counter 18, combo 11/22/35 |
| E | [Veteran](veteran.json) | 1.32 | 468 | 13 | attack 10, feint 22, riposte 13, chain 10/18/26/37 |
| E+ | [Chieftain](chieftain.json) | 1.46 | 480 | 11 | attack 22, cleave 15/29 |
| D | [King](king.json) | 1.83 | 828 | 16 | attack 18, edict 15/28/41, quake 26, onslaught 11/20/29/38/49, reversal 17, execution 18/30/43/66 |

This index takes precedence over rank labels in historical images and GLB studies. The original Chieftain is shared with roster.json. Register him once at E+ only. Ordinary goblins retain their existing resources across gates.

## Forge handoff

Use the asset copy and provider conventions in README.md. Resolve each resource relative to this directory. New atlases are 128² RGBA (64 KiB decoded per type, no mips). Preserve nearest filtering and root scale. No renderer extensions required for the models. Keep one authoritative controller with room for at least 16 actions plus aliases and an unset state (use a byte). Replicate action ID, sequence number, start tick and phase. Reset one-shot playback on sequence change. Only the King has a real phase_transition clip. Other transition keys alias spawn.

Load bosses.json separately as editable server defaults. Health and damage use points, armor uses vanilla armor points, speed uses the movement attribute and XP is a proposed award. These are unbalanced starting values. Clip files contain animation contracts, independent of stats. All timing is relative to action start at 20 Hz. Use half-open windows, two ticks of initial transition for one-shots, then sample at (age−2)/20 seconds. Run physical markers once per sequence and tick, including when updates skip over a marker. Never award a second hit for a simultaneous ground cue. Guard and parry last until release. The Veteran's feint at 9 cancels at 12 without contact.

Local coordinates use sixteenths of a block, +Y up and −Z forward. Resolve animated transforms including parent scale before projecting to world space. Use socket_weapon at the grip, socket_edge at the guard and socket_element at the tip on new bosses. Sweep the intervening blade for presentation. Champion uses socket_bash at the shield face. Veteran has socket_parry at the offhand bracer. socket_core follows the chest. The existing Chieftain only has grip, element and core. Derive ground positions from the terrain below contact, never from an untransformed pivot.

## King choreography

Phase I alternates deliberate edict cuts with bulwark guard and quake. At the configured health fraction finish the current action, latch the transition once, lift the crown on its own bone, cue socket_crown at tick 16, roar at 28 and switch the pool at 46. Finish the 50-tick clip before playing phase II. Onslaught and reversal punish openings.

**Execution — The Crown Falls** lasts 86 ticks. Mark the arena at 9, sweep twice, thrust at 43 and raise at 51. The King rises before driving the axe down at 66. Use socket_ring at the feet as the projected origin of the delayed pulses at 70 and 76. Quake has a single pulse at 30. Proposed radii in blocks are keyed by event in bosses.json. Recovery locks follow the sidecars, including time while delayed pulses propagate. Area cues, VFX and collision require host integration.

## Reproduction

Run python fighter.py ROLE for warrior, champion, veteran and king. Run python check_court.py, python court.py and the Java checker described in README.md. The checker now parses all ten types. The external reel repeats shorter action lists independently. Orange timestamps mark physical contacts. The two King panels compare phase pools, with the transition at the end of I. Preview projection approximates joint transforms and omits controller blends, hit detection, post effects and particles. Verify culling, weapon arcs, foot placement, phase replication and collision in Forge before release.
