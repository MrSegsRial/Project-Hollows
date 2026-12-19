# Inverto • Project Hollow

![Five Inverto rigs](previews/lineup.png)

The renders use separate framing. Dimensions in each manifest include floating parts in bind pose. The body boxes are starting points for integration. The narrow nucleus box excludes the mobile orbit. The dark center, turquoise rim and rotating debris follow torso → core → nucleus and torso → core → orbit. The orbit uses the body light pass. The rim uses the pulsing nucleus pass.

| Species and bind data | Motion reel | Distinctive movement | Clips | Sound events | Takes |
| --- | --- | --- | ---: | ---: | ---: |
| [Humanoid](humanoid/manifest.json) | [View](humanoid/previews/spatial.gif) | Split wrists and suspended shoulders | 14 | 16 | 40 |
| [Quadruped](quadruped/manifest.json) | [View](quadruped/previews/spatial.gif) | Five offset vertebrae ripple during the gait | 15 | 17 | 42 |
| [Hunter](hunter/manifest.json) | [View](hunter/previews/spatial.gif) | Unequal blades and a short lunge out of the fold | 16 | 18 | 45 |
| [Heavy](heavy/manifest.json) | [View](heavy/previews/spatial.gif) | Hanging fists, long compression and slam exit | 21 | 22 | 56 |
| [Avian](avian/manifest.json) | [View](avian/previews/spatial.gif) | Fourteen lagging feather segments | 17 | 19 | 48 |

The reels show idle, fragment, reassemble, disappear, reappear, teleport_attack and death. Each core.gif is a lighting study in a held pose. See the motion reels for orbital movement.

## Import into the v0.0.4 client

Fetch the asset branch separately from the gameplay worktree. From ethereal_assets run the following with a fresh staging directory.

```sh
python3 shared/stage.py /tmp/inverto-export inverto_humanoid inverto_quadruped inverto_hunter inverto_heavy inverto_avian
```

1. Merge only the exported resources into the existing project. Retain the v0.0.4 hollow.Skeleton and hollow.EtherealMesh classes. The staged Java example is for standalone clients. Keep source projects, scripts, documentation and previews outside the mod JAR.
2. Preserve the resource prefix assets/projecthollow/ethereal_assets/inverto/SPECIES/. EtherealRender maps inverto_heavy to inverto/heavy. Its existing 192 × 128 atlas layout, three draw passes and nucleus name are preserved. The base game integrator must make the new species IDs and action names available.
3. Merge the staged sounds.json by key. Copy the sounds/ethereals/inverto_SPECIES folders. The [registration example](../shared/audio/SoundRegistration.java) supplies five new rows and a spatial cue list. Reuse existing common events and avoid duplicate registrations. No new dependency is required.
4. Pass local clip ticks including partial ticks to the sampler. Each clip uses XYZ Euler degrees and parent-relative offsets in blocks. Play fragment then reassemble, or disappear then reappear. The teleport_attack clip contains its own anticipation and return. Use distortion_windup as an independent anticipation pose for future effects. Ordinary walk and run remain separate from the Heavy sprint and charge. See [Heavy timing](../petra/heavy/animations/LOCOMOTION.md) for the inherited locomotion clips.

## Visibility and timing

The v0.0.4 pose sampler ignores extra JSON fields. The new hide_ticks pairs in motion.json and manifest.json are **renderer hints**. Suppress all three mesh passes and the shadow for the inclusive local tick interval. Clamp elapsed time to duration for a held final pose. Keep the model hidden at the end of disappear or death until the host changes action or removes it. Reappear starts folded. Avoid blending a visible prior pose through the hidden interval. Without this host support the geometry still folds into the core but remains visible. The GIFs illustrate the visibility gate. No world movement, combat, targeting changes or screen refraction are included. Bloom is offline only.

All times use 20 ticks per second. Span is the duration of each of fragment, reassemble, disappear, reappear and distortion_windup. Reappear is hidden through tick 2. Attack is the teleport_attack clip.

| Species | Span | Disappear hidden | Attack duration | Attack hidden | Attack impact | Death hidden |
| --- | ---: | --- | ---: | --- | ---: | --- |
| Humanoid | 16 | 14–16 | 38 | 14–17 | 22 | 29–32 |
| Quadruped | 15 | 13–15 | 36 | 13–16 | 21 | 26–29 |
| Hunter | 12 | 10–12 | 30 | 10–13 | 18 | 20–23 |
| Heavy | 22 | 20–22 | 50 | 20–23 | 28 | 42–45 |
| Avian | 13 | 11–13 | 32 | 11–14 | 19 | 23–26 |

## Audio

[Play the 28-second sampler](previews/inverto.mp3). Humanoid starts at 0 s, Quadruped at 4 s, Hunter at 8 s, Avian at 12 s and Heavy at 16 s. At 23.6 s the Humanoid demonstrates disappearance, return and the teleport strike.

Each sounds/events.json includes recommended gain, pitch, cue ticks and per-take duration and peak estimates. Select one take per trigger. Detection and aggression are state-entry cues. The spatial sounds start at tick zero and include their own sweeps. The strike transient in teleport_attack aligns with the impact marker at pitch 1. Play Heavy charge once on entry and charge_step at ticks 0 and 7 each cycle. Allow for overlapping tails. Test simultaneous voices with conservative gain. The mono OGG files carry no positional panning.

## Rebuild and limits

From ethereal_assets, use Python 3 with NumPy, SciPy, Pillow, DejaVu Sans and FFmpeg with libvorbis. These commands overwrite generated files. Preserve any manual Blockbench edits first. Petra provides pivots, foundation motion and cue metadata. Inverto builds fresh geometry and synthesizes its own waveforms.

```sh
for species in humanoid quadruped hunter heavy avian; do
  python3 inverto/source/build.py "$species"
  python3 inverto/source/motion.py "$species"
  python3 inverto/source/preview_species.py "$species"
  python3 inverto/source/sound.py "$species"
done
python3 shared/catalog.py
python3 inverto/source/reel.py
python3 inverto/source/listen.py
python3 shared/check_library.py
```

The Java sampler and resource staging were tested offline. Blockbench round trips, in-game blending, terrain clearance, performance and simultaneous audio levels still need testing. Detached meshes may intersect as they collapse. The original editor project contains the bind rig and embedded skin. Keyframes and emissive maps are separate.
