# Hollowborn Legion • ordinary dungeon monsters

![Lineup](legion.png)

[Combat reel](legion.mp4) · [Resource and combat index](index.json)

| Rank | Timing file | Triangles | Clips | Contact or release ticks |
|---|---|---:|---:|---|
| F | [Rotwalker](rotwalker.json) | 264 | 9 | claw 15, grab 19 with release 31 |
| F+ | [Skeleton Archer](skeleton_archer.json) | 336 | 9 | shoot 21, reposition plants at 14 |
| E | [Restless Soldier](restless_soldier.json) | 288 | 11 | bash 11, slash 12, combo 12/22 |
| E+ | [Grave Stalker](grave_stalker.json) | 384 | 11 | lunge 10, crosscut 9/15, flurry 8/14/22 |
| D | [Undead Knight](undead_knight.json) | 468 | 12 | cleave 18, crush 24, counter 17, chain 14/24/43 |
| D+ | [Bone Mage](bone_mage.json) | 384 | 11 | bolt 17, grave wave 23, ward 18, summon 31 |

## Codex 1 integration

Merge only assets/projecthollow into src/main/resources/assets/projecthollow. Use the existing Forge 1.12.2 GeckoLib 3.0.31 provider with the paths in index.json, dropping assets/projecthollow/ for resource locations. Bind the single nearest-filter atlas per creature. The Knight and Mage use 128² and the others 64². Total decoded RGBA is 192 KiB before mipmaps. Keep timing JSON available to the server through a separate data loader or generated tables. Exclude previews, test stubs and tools from the mod.

Select animation.ID.KEY using the lowercase index ID and exact clip key. Common loops are idle, walk, run and combat. Spawn, stagger and death are one-shots. Hold death at the last pose. Sync action, sequence number and server start tick. Restart repeated actions on a new sequence. Use 20 Hz, loops at age/20 seconds and a two-tick transition for one-shots followed by max(0,age−2)/20 seconds. Clips are in place. Apply movement and targeting in the host. Geometry uses sixteenths of a block, +Y up, forward −Z. Include animated ancestor transforms and root scale once.

Each combat sidecar defines telegraph, physical markers, contact windows and recovery in server ticks relative to action start. Intervals are start-inclusive and end-exclusive. Evaluate server hit volumes during windows, deduplicating per target, sequence and physical tick even when two sockets coincide. Never derive damage from rendered frames. Use named events separately. Soldier guard runs from 5 until 15. Knight parry and counter both deflect from 6 until 10. Counter strikes at 17. Crush ground is a presentation cue at contact.

## Attachments and future effects

- socket_core follows the chest. socket_weapon and socket_offhand follow right and left hands. Equipment is already modeled. Use socket_edge for sword tips, socket_guard for Knight parry sparks, socket_bash for the shield and socket_right/left for Stalker blades.
- Archer aims at 8, draws at 16 and releases at 21. Draw a client string between socket_top and socket_bottom via socket_nock during draw. At release return to a straight line and use socket_projectile for arrow presentation.
- Mage channels at socket_element. Bolt charges at 8 and releases from socket_projectile at 17. Grave wave marks at 12 and pulses at 23 around socket_ground projected to terrain. Ward selects an ally at 9, cues support from socket_offhand at 18 and fades at 26. Summon marks a server-approved ground point at 11, cues emergence at 31 and fades at 39. Cancel pending events on interruption. The host owns targets, limits, projectiles, summons and status effects.

## Verification

Run python build.py ID per creature from this directory with Pillow. Run python verify.py for UV bounds, hierarchy, loop seams, windows, sockets and index generation. Compile test/*.java at Java 8 language level with geckolib-forge-1.12.2-3.0.31.jar, Gson 2.8.0 and Guava 21. Run Check with the six space-separated IDs as arguments. JsonException is only a test stub. The GeckoLib converter and animation parser accepted six rigs and 63 clips.

In the repository, python show.py film reuses the sibling Ashjaw preview module with NumPy, SciPy, Pillow, DejaVu Sans and FFmpeg. The 20 fps external reel cycles shorter tracks independently and labels local ticks. It omits transitions, bowstring, projectiles and gameplay effects. Verify pose blending, grip alignment, collision, movement speed and culling in Forge before release.
