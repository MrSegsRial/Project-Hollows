# Miasma · Forge 1.12.2 asset handoff

![Five Miasma silhouettes](previews/lineup.png)

[Watch the performance](previews/performance.mp4) · [Play the mix](previews/miasma.mp3) · [Asset index](../asset_index.json)

Black carapaces open along bright radiation-green ribs, exposed tendons and asymmetric growths. Bone tips pick out the silhouette. The torso carries a guarded core with an independently animated nucleus. Each species guide gives rest bounds, suggested body and nucleus targets, joint hierarchy in the linked manifest and a local timing table.

| Guide | GIF | Reel start (s) | Clips | Events / takes | Sound and movement |
| --- | --- | ---: | ---: | ---: | --- |
| [Humanoid](humanoid/) | [Play](humanoid/previews/performance.gif) | 0 | 16 | 23 / 55 | Paired breaths and a skipping pulse break into tendon snaps and a double rake. |
| [Quadruped](quadruped/) | [Play](quadruped/previews/performance.gif) | 7.85 | 17 | 25 / 58 | A broken bark precedes the pounce and the enlarged jaw clacks shut. |
| [Hunter](hunter/) | [Play](hunter/previews/performance.gif) | 12.90 | 18 | 27 / 65 | A short dry hiss follows the serrated blades through a cross and hook thrust. |
| [Heavy](heavy/) | [Play](heavy/previews/performance.gif) | 16.75 | 24 | 29 / 72 | Subharmonic growls and fracturing shell accompany the sprint, crush and two-stage heave. |
| [Avian](avian/) | [Play](avian/previews/performance.gif) | 26.80 | 19 | 26 / 63 | A falling two-tone scream cuts through the flutter of torn membranes during dives. |

## Import into the gameplay workspace

Run from ethereal_assets on the asset branch, choosing a fresh output directory.

```sh
python3 shared/stage.py /tmp/miasma-stage miasma_humanoid miasma_quadruped miasma_hunter miasma_heavy miasma_avian
```

1. Under the staged src/main/resources/assets/projecthollow directory, copy ethereal_assets/miasma and sounds/ethereals/miasma_* into the matching resource paths. Merge the staged sounds.json keys into the current object, preserving existing keys. Use the organic group and five rows in [SoundRegistration.java](../shared/audio/SoundRegistration.java) with its common prefix list and helper in the existing Forge registry subscriber. Register each ID once.
2. Reuse the v0.0.4 mesh loader with the resource prefix `projecthollow:ethereal_assets/miasma/heavy/` or substitute another species folder. Keep the existing client loader if present. The stager includes a reference Java implementation. The two JSON files are models/rig.json and animations/motion.json. Draw textures/skin.png with normal lighting, textures/light.png full-bright and textures/core_emissive.png on the nucleus with the established pulse. Growth uses joint offsets and rotations. No extra shader, animation library or scaling channel is required.
3. Use each manifest's animated parent chain when transforming its rest-space target. Model units are blocks. Body bounds exclude decorative reach. Spawn starts below the floor. Allow airborne clearance for pounces, wings and dives. Test wall clearance, interpolation and slopes in the client. Collapse poses use a flat floor without terrain IK.
4. Import marker and sound cue data into the host controller at build time if it cannot read the additional motion fields. The stager excludes manifests, sounds/events.json, previews, source scripts and editable Blockbench projects. Keep these in the library. The Java pose sampler handles motion only.

## Synchronization

At normal speed 20 local ticks equal one second. Advance a single fractional clip clock with the host time scale. Fire each marker once when the clock crosses it, including tick zero on entry. Split intervals at loop boundaries, suspend during a freeze and discard pending cues on interruption. Already playing Vorbis samples run independently. For slow motion, schedule new sounds from the local clock and decide separately how to fade existing tails.

All attack behaviors here are suggestions. For example, the Hunter's saw_cross could signal two separate dodges. Read markers.anticipation at entry, pair blue_cue and impact by array index and use recovery for the release. The reel shows blue cue marks and white contacts. The host draws the dodge indicator. The standalone recovery clip is available for longer resets. A buildup can lead into discharge, and growth can return through contraction. No damage, AI, particles or debuff logic is supplied.

Use sounds/events.json for take durations, pitch, gain and cues_ticks. Dispatch on_* entries from external events. Choose a take through the registered sound event and avoid triggering a duplicate from both contact and audio metadata. The 313 positional mono Vorbis takes use original synthesized reeds, turbulent breath, pulse pairs and shell transients. Check simultaneous voices and attenuation in Minecraft.

Suggested Heavy speeds in blocks per second are 2.1 walking, 4.1 in pursuit, 6.2 sprinting and 8.4 charging. Use walk_to_sprint, sprint_to_charge, charge_to_sprint and sprint_stop for changes of pace. Retain fractional contact times. The [Heavy table](heavy/README.md) lists the braking sound and footfalls.

## Editing and verification

The editable free-format .bbmodel is a mesh project. The Python geometry source generates both exports. Port manual mesh changes back to the generator before rebuilding. Motion lives in separate JSON. From ethereal_assets with Python 3, NumPy, SciPy, Pillow, FFmpeg with Vorbis and H.264 support, and DejaVu Sans installed, run the following for a full rebuild.

```sh
for species in humanoid quadruped hunter heavy avian
do
    for step in build motion sound preview_species
    do
        python3 miasma/source/$step.py "$species"
    done
done
python3 shared/catalog.py
python3 miasma/source/verify.py
python3 shared/check_library.py
python3 miasma/source/reel.py
```

Follow the [Java verifier instructions](../README.md) with miasma/*/models/.. as the species arguments. The Miasma verifier checks registration parity, duplicate files, peak metadata, triangle area and timing relationships. The reel samples every two ticks plus impacts and uses offline lighting and bloom. Static previews and the reel do not establish in-game appearance. Live Forge playback and Blockbench round trips remain unverified.
