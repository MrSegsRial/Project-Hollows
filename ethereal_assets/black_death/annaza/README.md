# Annaza, The Death Judge

![Annaza in both phases](previews/phases.png)

[Low guard](previews/guard.png) · [Phase I](previews/annaza.png) · [Phase II](previews/phase_two.png) · [Timing sheet](TIMING.md) · [Manifest](manifest.json) · [Combat data](animations/combat.json) · [Sound bank](sounds/events.json)

Black Death has one individually authored boss and no normal species. The only traces of the ancient samurai are his two swords and the precision with which he uses them. His face stays dark beneath the red-lined woven kasa. The broken crest sits underneath it. The long silence in idle gives way to short bursts of violent motion.

[Watch the two sword guards and reactions](previews/parry.gif) · [Parry integration and Final Verdict overrides](../../PARRY.md)

## Two appearances on one skeleton

Phase I has five rows of shoulder armor, a bound waist, fluted hakama and a staggered low guard. The walking pose settles onto each planted leg two ticks after contact. Footsteps pair a heel strike with the delayed rattle of armor. Phase II opens the split mantle and reveals a broken red ring, luminous mask slits and wider fractures across the chest. The red moon, mist and ridge line are offline scenery. The broken ring and cloth are actual geometry.

Both appearances share 33 ordered bone names, parents and pivots. The two mantle bones follow the chest. The eclipse follows the pelvis. All three slots are empty in Phase I so the same pose array drives both. These additions are decorative. Keep the same body, nucleus and sword targets. The 16 attack trajectories are unchanged from 274cb29.

## Import into Forge 1.12.2

From ethereal_assets on the asset branch, stage into a fresh directory.

```sh
python3 shared/stage.py /tmp/annaza-stage black_death_annaza
```

1. Under src/main/resources/assets/projecthollow copy ethereal_assets/black_death/annaza and sounds/ethereals/black_death_annaza to the corresponding resource paths. Merge sounds.json by key. Copy the black_death_annaza row into the existing subscriber using the [registration helper](../../shared/audio/SoundRegistration.java). Register each ID once.
2. Use a separate boss definition. Preserve the 30 normal roster positions. Exclude classification boss and normal_roster false from ordinary species selection. Keep the existing common Skeleton and client renderer where integrated. The staged EtherealMesh.java is a reference. Copy body and nucleus suggestions into the host definition if needed. The generic stager excludes the manifest, editable files and preview material.
3. Preload models/rig.json and models/phase_two.json with the same animations/motion.json. Load animations/combat.json separately using Gson for boss state metadata and animations/blades.json for reference points. Older pose readers ignore extra fields. They do not dispatch effects, move entities, select targets, award hits, change health or hide geometry. No gameplay code is included.
4. Keep one fractional local age per clip, nominally 20 ticks per second. Schedule pose, trails, indicators and audio from the same age. Fire zero once at entry, then fire events in the interval after the previous age through the new age. Split wraps, suppress events while frozen and clear queued events on cancellation. Fade active sounds if retiming or interruption would leave a tail during a disappearance. At normal speed the authored cues leave both absences silent.

## Scale and rig

Bind height is about 3.218 blocks. One block equals 16 editor units. Forward is negative Z, up is positive Y. Suggested body width is 0.91 and height is 3.08 blocks, centered at Y 1.54. Scale visual bounds, paths, offsets and radii together if the host changes size. The hat, sash and weapons do not enlarge the suggested body box. Use the manifest's separate nucleus box in bind coordinates. Apply the full animated parent chain before world placement.

The main chain is root → pelvis → abdomen → chest → neck → head → helmet → kasa. Chest also carries core → nucleus and two shoulder → upper → lower → hand → sword chains. Each thigh, knee, foot, split waist plate and rear sash is separate. Use limited head tracking while the swords are in motion. The left and right suffixes correspond to negative and positive X at rest.

The Blockbench free project contains the complete rig. The two standalone sword JSON files are exact detachable copies of their bone records. The runtime rig already includes both. Avoid drawing them twice. Remove or replace the matching record when swapping a mesh. Both grip pivots coincide with their parent hand pivots. Grip translation and rotation relative to the hand are zero. Apply the hand rotation exactly once.

For each parent-first bone, multiply the parent matrix by T(pivot + animated translation) Rz Ry Rx T(-pivot). Use degrees and absolute bind pivots. The geometry is already in bind space. For the local blade offsets in combat.weapons, add the sword pivot first. The edge begins 0.219 blocks forward from the hand. The two lengths along the blade axis are 1.49 and 1.69 blocks. The curved points rise by 0.131 blocks at the tip. Treat the two segments on either side of the midpoint as swept capsules with provisional radius 0.061. Transform to world space and interpolate through the active contact. Use one contact per declared strike, including dual contacts. Clear history on reanchor, visibility changes and cancellation.

## Combat extension annaza/1

The [timing sheet](TIMING.md) lists all 60 clips and 25 strike markers. The keys under combat.clips are stable IDs. Read strikes individually for the source of truth on color, defense options, timing and blade selection. Warning is the first indicator tick. Bright starts three ticks before impact. Recovery is the release of that blow. Blue supports ordinary dodge and parry, gold emphasizes a clash or heavy sweep with both options, and red reserves a dodge for fatal, unparryable strikes. Twin Crimson and Execution are classified as fatal even against enchanted diamond armor. The host owns balance and damage. Keep a valid escape route and clear prior hit locks before each warning.

The root_curve triples are local tick, cumulative X and cumulative Z displacement in blocks. Interpolate between knots in the entry facing and clamp travel against world obstacles. On reanchor start a fresh segment at the selected rear position. Never interpolate across the relocation. The root yaw for turns and spins is present in the mesh. Transfer the final turn to host facing once on exit. Gaits give speed_bps and direction. The host supplies actual travel. The blade samples exclude suggested travel and world yaw.

The track array is indexed by clip, half-tick sample, left or right, base / midpoint / tip, XYZ. Use live pose sampling for blended poses and game-side placement. Allowed transitions are suggestions. A suffix such as @9 means enter that destination at its tick 9. Blend differing poses briefly outside active strikes. Preserve the complete warning for any strike retained during branching.

| Ability | Suggested integration |
| --- | --- |
| Twin Crimson | Cross at 11, step back at 16, plant at 24 and accelerate at 28. The red cross lands at 34. |
| Execution | Approach, wind at 27, hide on integer ticks 32 through 41, reanchor and show at 42. Warning starts at 44 for the cut at 52. |
| Rejection | Enter rejection, loop rejection_hold with defensive window 0–27. Branch on contact to deflect_left or deflect_right, then rejection_counter. Otherwise take rejection_exit. The stance itself has no damage marker. |
| Death's Embrace | Extend at 18 and rotate 360 degrees through 34. The suggested coverage is one surrounding sweep at 24. Use the sampled arcs for reach and avoid repeated contacts. |
| False Judgement | Cancel at 14 and switch at 17. Only the real strike at 27 has a hit. |
| Crimson Pursuit | Accelerate over the first five ticks, then close into a parryable cut at 28. |
| Final Verdict | Phase II only. Pursuit at 24, four parryable cuts at 35, 46, 57 and 68, rotation at 90, disappearance on 104–113, rear strike at 125, cross at 159 and recovery through 179. |

For modular Final Verdict playback use the nine named sections of the same continuous curve. The end pose of one range is the start of the next. Clip the event queue to each selected interval and process the shared boundary once. When entering a section independently subtract its starting age from events and starting displacement from the root curve. Never start mid-warning. Cut the chain into recovery or a guard break on a successful interruption. Release any forced tracking before a fatal strike.

## Rendering and phase change

Use the opaque skin pass, a full-bright body pass excluding nucleus, then a nucleus-only pass with the 32-tick pulse. At half health the host can select judgement_of_the_death_judge. Lower at 13, tremble from 16, flare at 34 and switch to phase_two_light.png and phase_two_core.png at 42. At the same tick, select the complete rig at combat.phase_two.model in place of the base rig. Keep the animation age and sampled pose unchanged. Draw the selected rig in all three passes and keep that selection through subsequent actions, including death. Use the host phase flag when loading a boss already in Phase II. A client that only switches maps will miss the mantle, ring and face changes. Hold the nucleus at full brightness thereafter. Exit into the aggressive stance at 55. The phase metadata specifies defense ×0.6, attack ×2 and movement ×1.5. Phase-specific gait speeds already include the movement change. Use shorter reaction clips and preserve warning windows. This is an escalation with no healing or resurrection.

The host must skip every mesh and trail pass for hide_ticks [a,b] while a ≤ age < b+1. Effect ranges use inclusive integer endpoints. Use textured quads with depth testing, no depth writes and restored blend state. No external shader is required. Draw trail as a ribbon from recent blade base and tip pairs, newest at U=1, fading after three local ticks. For Twin Crimson draw both ribbons and center the cross billboard at the closest midpoint between the two swept edges. Place sweep horizontally around the root. Use wind as a rotating expanding ring at disappearance, ember for brief return motes, spark at deflection, flare at the nucleus and alpha-blended ash during collapse. Keep the dodge indicator in its own pass. Phase portraits use an offline backdrop and bloom.

Sound definitions include file duration, gain, pitch range and four-times-oversampled peak estimates. Use one variation per event, at the entity position. Reanchor audio with the model. The brief vacuum leads into silence, then a short gust on return. Avoid dispatching a second step from the contact list when the sound cue already covers it.

## Rebuild and test

From ethereal_assets with Python 3, NumPy, SciPy, Pillow, FFmpeg with libvorbis and DejaVu fonts, run the following commands. Preserve manual edits first. The generator writes both model formats. The editable projects models/annaza.bbmodel and models/annaza_phase_two.bbmodel contain the corresponding meshes and identical pivots. Motion and audio are authored separately.

```sh
D=black_death/annaza
for job in build motion effects audio catalog tables portrait
do
    python3 "$D/source/$job.py"
done
python3 shared/catalog.py
python3 "$D/source/verify.py"
python3 shared/check_library.py
```

Use the [shared Java 8 instructions](../../README.md) and compile source/CheckBlades.java with shared/runtime/*.java. Run projecthollow.client.ethereal.CheckBlades with black_death/annaza as its argument. This verifies the half-tick samples independently against the Java sampler. The host must implement the custom cue colors, transitions, time-scaled clock, visibility and FX. Live Forge rendering, latency, multiplayer dodge fairness, audio stacking, terrain contact and Blockbench round trips remain untested. Profile the 16,492-triangle Phase I and 20,564-triangle Phase II meshes in the intended renderer. Check cape clearance during spins, especially near walls.
