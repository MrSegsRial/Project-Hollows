# Annaza, The Death Judge

**Current procedural fire** · [Renderer handoff](FLOW.md) · [Ignition comparison](previews/ignition.mp4) · [Encounter film](previews/encounter.mp4)

[Combined combat preview](previews/ascension.mp4) · [Eight frames](previews/ascension.jpg) · [v0.0.6 migration](MIGRATION.md) · [Validation](VALIDATION.md)

![Annaza in both phases](previews/phases.png)

[Low guard](previews/guard.png) · [Phase I](previews/annaza.png) · [Phase II](previews/phase_two.png) · [Timing sheet](TIMING.md) · [Manifest](manifest.json) · [Combat data](animations/combat.json) · [Sound bank](sounds/events.json)

Black Death has one individually authored boss and no normal species. The only traces of the ancient samurai are his two swords and the precision with which he uses them. His face stays dark beneath the red-lined woven kasa. The broken crest sits underneath it. The long silence in idle gives way to short bursts of violent motion.

[Watch the two sword guards and reactions](previews/parry.gif) · [Parry integration and Final Verdict overrides](../../PARRY.md)

## Two appearances on one skeleton

Phase I has five rows of shoulder armor, a bound waist, fluted hakama and a staggered low guard. The walking pose settles onto each planted leg two ticks after contact. Footsteps pair a heel strike with the delayed rattle of armor. Phase II opens the split mantle and reveals a broken red ring, luminous mask slits and wider fractures across the chest. The red moon, mist and ridge line are offline scenery. The broken ring and cloth are actual geometry.

Both appearances share 33 ordered bone names, parents and pivots. The two mantle bones follow the chest. The eclipse follows the pelvis. All three slots are empty in Phase I so the same pose array drives both. These additions are decorative. Keep the same body, nucleus and sword targets.

## Import into Forge 1.12.2

From ethereal_assets on the asset branch, stage into a fresh directory.

```sh
python3 shared/stage.py /tmp/annaza-stage black_death_annaza
```

1. Under src/main/resources/assets/projecthollow copy ethereal_assets/black_death/annaza and sounds/ethereals/black_death_annaza to the corresponding resource paths. Merge sounds.json by key. Copy the black_death_annaza row into the existing subscriber using the [registration helper](../../shared/audio/SoundRegistration.java). Register each ID once.
2. Use a separate boss definition. Preserve the 30 normal roster positions. Exclude classification boss and normal_roster false from ordinary species selection. Keep the existing common Skeleton and client renderer where integrated. The staged EtherealMesh.java is a reference. Copy body and nucleus suggestions into the host definition if needed. The generic stager excludes the manifest, editable files and preview material.
3. Preload models/rig.json and models/phase_two.json with the same animations/motion.json. Load animations/combat.json separately using Gson for boss state metadata and animations/blades.json for reference points. Older pose readers ignore extra fields. They do not dispatch effects, move entities, select targets, award hits, change health or hide geometry. No gameplay code is included.
4. Keep one fractional local age per clip, nominally 20 ticks per second. Schedule pose, trails, indicators and audio from the same age. Fire zero once at entry, then fire events in the interval after the previous age through the new age. Split wraps, suppress events while frozen and clear queued events on cancellation. Fade active sounds if retiming or interruption would leave a tail during a disappearance. At normal speed the authored cues leave every hidden interval silent.

## Scale and rig

Bind height is about 3.218 blocks. One block equals 16 editor units. Forward is negative Z, up is positive Y. Suggested body width is 0.91 and height is 3.08 blocks, centered at Y 1.54. Scale visual bounds, paths, offsets and radii together if the host changes size. The hat, sash and weapons do not enlarge the suggested body box. Use the manifest's separate nucleus box in bind coordinates. Apply the full animated parent chain before world placement.

The main chain is root → pelvis → abdomen → chest → neck → head → helmet → kasa. Chest also carries core → nucleus and two shoulder → upper → lower → hand → sword chains. Each thigh, knee, foot, split waist plate and rear sash is separate. Use limited head tracking while the swords are in motion. The left and right suffixes correspond to negative and positive X at rest.

The Blockbench free project contains the complete rig. The two standalone sword JSON files are exact detachable copies of their bone records. The runtime rig already includes both. Avoid drawing them twice. Remove or replace the matching record when swapping a mesh. Both grip pivots coincide with their parent hand pivots. Grip translation and rotation relative to the hand are zero. Apply the hand rotation exactly once.

For each parent-first bone, multiply the parent matrix by T(pivot + animated translation) Rz Ry Rx T(-pivot). Use degrees and absolute bind pivots. The geometry is already in bind space. For the local blade offsets in combat.weapons, add the sword pivot first. The edge begins 0.219 blocks forward from the hand. The two lengths along the blade axis are 1.49 and 1.69 blocks. The curved points rise by 0.131 blocks at the tip. Treat the two segments on either side of the midpoint as swept capsules with provisional radius 0.061. Transform to world space and interpolate through the active contact. Use one contact per declared strike, including dual contacts. Clear history on reanchor, visibility changes and cancellation.

## Crimson Ascension

Fire belongs to Annaza alone. His old sword drills survive corruption, but his short pauses now break into long advancing cuts. The [timing sheet](TIMING.md) lists every blade and audio cue. The [migration checklist](MIGRATION.md) is required for gameplay integration.

Read `animations/combat.json` revision `crimson_ascension`. In each clip filter by phase, then selection, range, clearance and allowed_next. Intersect transitions with the destination phase. Blend into the next loaded guard over the last two recovery ticks, keeping the destination warning intact. Never start a clip at its first impact. The standard draw lands at 9. Advancing Cuts lands at 8, 15 and 22. In Phase II Barrage delivers six cuts from 6 to 36 with seven ticks to settle. Delayed Edge deliberately holds past the ordinary timing.

| Family | Playback and movement |
|---|---|
| Twin Crimson | Cross 5, ignite 6, spring back 8, plant 12, drive 14, fatal contact 18, independent fatal cross 19. Travel another 20 blocks from the crossing. |
| Execution | Rear uses the historical ID. Append _left, _right or _front for the other angles, then _ii for Phase II. Hide 13–22 or 8–13 inclusive. Reappear 23 or 14. Strike 32 or 21. Reserve the landing before the dissolve. |
| Rejection | Enter the hold. A real incoming blow selects deflect_left or deflect_right at catch, then rejection_counter. Exit the hold if unanswered. Phase II opens at 2–5, slips into redirection_ii, then counters at 5, 10, 15 and 21 relative to rejection_counter_ii. |
| Death’s Embrace | Left 13 and right 19 each consume a separate part of the rotation. Release the 10-block annulus at 21. |
| False Judgement | Cancel the false lift at 8. Reverse at 10. The only contact is 17. |
| Crimson Pursuit | Accelerate at 4. Cap the 22.75-block approach to stop within sword reach. Contact 17, eruption 18, then chain into cuts or a guard. |
| Final Verdict | See the exact chain below. The last two contacts and traveling cross are fatal. |
| Crimson Crescent | Right and left horizontal, descending diagonal and rising diagonal variants travel 24 blocks. The Phase II volley releases at 6, 12, 18 and 24, each traveling 27 blocks. |
| Hellfire Dominion | Ground stab 15, fractures 16. Six, nine and twelve positions warn twelve ticks before bursts at 28, 33 and 38. Final wave at 38. The stab is a pose. No physical strike is scheduled. |
| Ashen Dance | Lock the path basis at entry with the target near local Z −6.25. Use the authored flank crossings and facing turns. Preserve the retreat and reengagement. |
| Burning Judgement | Optional ten-tick activation pose. The sustained state follows the Phase II flag and has no damage marker. |

### Local time and collision

Use linear interpolation of root_curve rows [age, X, Z]. Move by successive differences rotated into the entry facing, clipping against solid geometry and stopping short of the target. Rebase the origin and facing at reanchor. Never sweep the reset delta. Gait speeds are blocks per second. Apply time dilation once. For modular sections trim the queue to the interval, count shared boundaries once and subtract starting age and displacement. For nonadjacent Ashen routes rotate and translate the next path around the target, blend the entry guard and restore any warning that started before the new section. Abort to recovery if clearance fails.

The server owns strikes, projectiles, waves, pillars, burns and hit gating. Gold blade contacts allow parry or dodge. Fatal red cuts require a dodge. Read fatal and parryable independently for hazards. Red area warnings mark dodge-only ground danger. Blue marks an incoming crescent. Keep all indicators visible above fire. Give each projectile, ring and hit its own ID and prevent double damage at launch overlap. A strike’s recovery field marks release of that blow. The clip recovery interval spans the settling motion through exit.

Final Verdict starts with pursuit at 12. The four alternating cuts at 18, 24, 30 and 36 use the [dedicated binds](../../PARRY.md). On success cancel only that contact, replace its impact sound and fire with the override clash, and sample the override sword path through age +4. Continue scheduling the next warning from the parent. Rotation hits at 46, silence spans 54–59, rear return is 60, Execution hits at 67, blades cross at 74 and ignite at 75. Backstep 76, lunge 82, fatal blades 86, traveling cross 87, exit 94. Keep the attack clock running during reactions. For other gold contacts select deflect_pose with the phase_two_ prefix in Phase II, blending from the actual wrist. During a continuing chain use only the struck arm as a short additive recoil that fades before the next cut.

### Renderer contract for Forge 1.12.2

Load [the material library](effects/crimson/library.json) once. Resolve paths relative to this boss. Use clip vfx instead of duplicating the legacy effects pass for combat. Retain legacy ash for death. Effect tick and end are inclusive emission bounds. Default to one emission per local tick and count one. Merge overlapping continuous emitters by socket and material. Respect phase filters, count and interval_ticks. Sample a bone at its transformed pivot, along as a fraction of the curved blade, and blade_intersection at the closest midpoint of the two edges. Root is ground level. Capture outgoing smoke before hiding. Keep detached particles alive, suspend attached emitters while hidden and resume only at the new position.

* Use standard LWJGL 2 textured triangles and quads with depth testing, no depth writes, full-bright additive fire and alpha smoke. Restore GL state. Texture coordinates start top left. Advance loop sheets by frame_ticks modulo frames, stretch one-shots across lifetime. Interpolate opacity, width and scale linearly at curve_domain. An event lifetime overrides the profile. Multiply intensity by the profile value once. Batch by material, cache sockets and pool history buffers. No shader pack is required.
* Sweep both edge halves between successive half-tick samples in animations/blades.json. Transform every sample with its historical world origin and facing. Smooth along the strip with intermediate FK samples on tight turns. Map U from oldest to newest and V from base to tip. Expand the outer edge by width_blocks along the ribbon normal, retaining the sampled inner edge. Feed blade_fire from the current edge, ascended as a second hot rim and afterburn from the previous world positions. Clear history on interruption, hide, reanchor or teleport. Pose snapshots retain the displaced mesh with echo as a fading mask. Speed streaks follow velocity. Ground wakes stay behind.
* Launch at the recorded socket, using the host’s locked direction. Cross mesh X/Y spans the aim plane. Crescent local +X points downrange, Y spans the edge, Z is its normal. Apply roll around travel, scale to span and sweep radius each update. Emit the indicated trail along the path. Stop on collision or range, fire on_impact or on_expire and detach from clip lifetime. Animate wave radius linearly to max_radius over duration, scaling the annulus thickness to width. Project the warning onto the same path.
* Place pillar j at angle offset_degrees + 360j/columns around the saved root in XZ. Raycast downward once and reuse each valid location for its telegraph, spire, smoke and embers. Skip unsafe positions. Stretch the unit spire vertically to height and apply width separately. Follow ground normals for fractures, preserving gaps between warnings. No block edits. Emit cinders upward with drag and dark fragments ballistically. Stop emitters on cancellation and clear all owned resources on despawn and world unload.
* Lower at 8, accumulate at the nucleus from 12, tremble at 16, split armor light at 21, ignite at 28, flare at 36. Swap both mesh and light maps at 42 without resetting pose. Expand the ring, open the mantle by 46 and settle at 55. Keep the Phase I 32-tick nucleus pulse until swap, then hold full brightness. Start phase_two.persistent once, including loaded Phase II entities. Wrap current along the segmented eclipse and vent smoke behind the shoulders. Keep the core and warnings clear. Use scorch only on a host-confirmed burn and dissolve on release. Stop persistent fire on death.
* Use the registered positional sound events, gains from levels.json and pitch limits from sounds/events.json. Choose one take per cue. The four-times oversampled peaks describe individual takes. Limit overlapping layers on the bus. Pin single-take cues at unity pitch and fade old tails before a hidden interval. Do not double-trigger contact footsteps. Schedule the override’s clash locally on a confirmed deflection, suppressing duplicate generic clash audio.

## Rebuild

From ethereal_assets use Python 3 with NumPy, SciPy, Pillow and FFmpeg with libvorbis. Motion uses the checked-in rig and catalog helpers. Audio regenerates container serials. Preserve any manual edits before regenerating. Optional film rendering also uses g++, libx264 and DejaVu Sans.

```sh
D=black_death/annaza
for job in motion fire audio catalog tables verify
do
    python3 "$D/source/$job.py"
done
python3 shared/verify_parries.py
python3 shared/check_library.py
python3 "$D/source/film.py"
```
