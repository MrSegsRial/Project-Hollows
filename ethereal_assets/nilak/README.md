# Nilak · Forge 1.12.2 handoff

![Nilak roster](previews/lineup.png)

Slate joints carry overlapping glacial steel plates. Thin luminous faults cross the armor. A split octagonal socket surrounds a cyan spindle. The shared illustration uses independently framed runtime rigs with offline lighting. The Avian is seen from below to expose the feather fan. Use the linked species tables for scale, suggested body and nucleus bounds, local timings and sound events.

| Species | Clips | Events | Mono takes | Suggested use of the authored poses |
| --- | ---: | ---: | ---: | --- |
| [Humanoid](humanoid/) | 16 | 23 | 55 | Use rime_rake for a deliberate single reach and split_claw for alternating hands. |
| [Quadruped](quadruped/) | 17 | 25 | 58 | Reserve ice_pounce for a high arc and fang_lunge for a short closing bite. |
| [Hunter](hunter/) | 18 | 27 | 65 | The blades open before the three contacts of edge_flurry. Lance_dash extends one blade for a straight thrust. |
| [Heavy](heavy/) | 24 | 29 | 72 | Shelf_crush drops both fists. Fault_slam adds a second blow after the rebound. |
| [Avian](avian/) | 19 | 26 | 63 | Use frost_dive for a descending talon pass and wing_cut for a two-sided sweep. |
| Total | 94 | 130 | 313 | |

## Import

Run from ethereal_assets on ethereal-asset-development with a new destination directory.

```sh
python3 shared/stage.py /tmp/nilak-stage nilak_humanoid nilak_quadruped nilak_hunter nilak_heavy nilak_avian
```

1. Under src/main/resources/assets/projecthollow in the staging tree, copy ethereal_assets/nilak and sounds/ethereals/nilak_* into the corresponding mod directories. Merge the staged sounds.json entries into the existing object. Use the glacial group and five Nilak registration rows in [SoundRegistration.java](../shared/audio/SoundRegistration.java) with the common list and helper. Register each event once.
2. Keep the existing shared Skeleton and client renderer in an integrated workspace. The staged Java file is a reference implementation. Load models/rig.json and animations/motion.json under each species prefix, for example projecthollow:ethereal_assets/nilak/hunter/. Retain the current Java 8, Gson and LWJGL 2 pipeline.
3. Append stable species IDs to the host roster, preserving existing save order. Refresh ethereal.json from manifest body and nucleus bounds, clips, impact_ticks, motion contacts and audio cues. Manifests and sounds/events.json are build inputs. The generic stager leaves them out of the JAR. Transform the nucleus target through its animated parents before world placement. Body suggestions exclude extended blades, wing tips and decorative ridges.
4. Bind textures/skin.png for the opaque mesh, textures/light.png for the full-bright seams and textures/core_emissive.png for the independent 32-tick nucleus pulse. Bright facets imply translucent ice on opaque geometry. No additional rendering dependency is needed. Optional drifting frost would require host particles. True refraction would need a separate material pass and depth sorting. Neither is required for these assets.

## Local timing

One second equals 20 local ticks at normal speed. Read anticipation, warning, blue_cue, impact and recovery from each attack's markers. The matching arrays describe successive contacts. The v0.0.4.3 countdown takes the nearest strictly future impact within eight ticks. The ring brightens when one to three ticks remain. For the Hunter's edge_flurry the impacts are 10, 15 and 20, with bright cues at 7, 12 and 17. The existing charge approach estimate remains host controlled.

Drive pose, sounds and warning countdown with the same fractional local age. Fire cues on entry at zero, then once when crossing their tick. Split loop wraps, pause during freezes and cancel pending events on interruption. A host using ticksExisted for warnings needs to supply its scaled age during time dilation. Existing Vorbis tails play independently. A marker declares timing only. All attack uses here are suggestions.

The shared frost_buildup raises the shoulders and draws the limbs in. Expansion separates plates, compression closes them, thermal_fracture releases a stagger and glacial_discharge carries a timed outward motion. Recovery eases out of compression. Death collapses the breast and shoulder plates as the body settles. Use short host blends between unrelated states.

Suggested Heavy travel speeds are 2.1 blocks/s walking, 4.1 in pursuit, 6.2 sprinting and 8.4 charging. The four corresponding loops take 32, 20, 18 and 14 ticks. Connect with walk_to_sprint, sprint_to_charge, charge_to_sprint and sprint_stop. Retain fractional contact times. Use the brake event at tick 8 of sprint_stop. Recovery takes 36 ticks.

## Sound and editing

The Humanoid creaks between hollow calls. The Quadruped snarls through ice cracks. The Hunter has fast upward blade sweeps. The Heavy layers pressure waves, roars and delayed fractures. Avian calls echo over air and feather movement. The synthesis uses generated noise, oscillators, modal ringing and swept fracture transients. All positional files are 44.1 kHz mono Vorbis. Each sounds/events.json gives recommended volume, pitch range, cue ticks, durations and decoded peak estimates. Use on_detect and on_aggression at state entry. Trigger one variation per cue and avoid duplicating footsteps from contact metadata.

The editable .bbmodel files are free-format meshes with embedded base textures. Motion is authored separately. The generator builds both model formats, so preserve hand edits before rebuilding. Keep these files, scripts, manifests, guides and the single lineup outside runtime resources.

From ethereal_assets with Python 3, NumPy, SciPy, Pillow, FFmpeg with libvorbis and DejaVu Sans, a full rebuild uses the following commands.

```sh
for species in humanoid quadruped hunter heavy avian
do
    for step in build motion sound
    do
        python3 nilak/source/$step.py "$species"
    done
done
python3 shared/catalog.py
python3 nilak/source/verify.py
python3 shared/check_library.py
python3 nilak/source/lineup.py
```

Follow the [library verifier instructions](../README.md) using nilak/*/models/.. as arguments. The Nilak check compares staging and registration, clip windows, event mapping, timing gaps, recorded peaks, duplicate wave files and mesh triangles. Java sampling checks pose compatibility. In-game playback, attenuation, slope clearance, host transitions and Blockbench round trips remain unverified. The authored floor contacts assume level ground. Test wing and weapon clearance near walls.
