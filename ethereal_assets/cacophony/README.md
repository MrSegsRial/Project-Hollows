# Cacophony Soundscapes

[Watch the synchronized performance](previews/performance.mp4) · [Listen to the audio mix](previews/cacophony.mp3) · [View the full lineup](previews/lineup.png)

![Humanoid, Quadruped, Hunter, Heavy and Avian](previews/lineup.png)

The five normal species use separate close-up framing. See the linked species guides for actual bind bounds, proposed hitboxes and all animation timings. The demonstration plays at normal speed. White ticks on its timeline mark the authored impacts. No gameplay effects are included.

| Species guide | Demo start | Performance | Named clips | Events | OGG takes |
| --- | ---: | --- | ---: | ---: | ---: |
| [Humanoid](humanoid/README.md) | 0.00 s | [Rib chorus and pulse](humanoid/previews/performance.gif) | 16 | 23 | 56 |
| [Quadruped](quadruped/README.md) | 6.30 s | [Howl and pounce](quadruped/previews/performance.gif) | 18 | 27 | 64 |
| [Hunter](hunter/README.md) | 12.40 s | [Fork lunge and blade trill](hunter/previews/performance.gif) | 19 | 29 | 70 |
| [Heavy](heavy/README.md) | 16.45 s | [Sprint, shockwave and seismic chord](heavy/previews/performance.gif) | 25 | 31 | 77 |
| [Avian](avian/README.md) | 28.05 s | [Scream and dive](avian/previews/performance.gif) | 20 | 28 | 68 |

The 98 clip names include idle and resonance_idle pointing to the same movement on each rig. The default idle therefore works with existing action selection. Each model retains the corresponding Petra joint layout. Cacophony adds a movable throat, jaw, membrane and paired rib hinges. The Quadruped has five staggered dorsal pipes, the Hunter four oscillating tines, the Heavy two shoulder bellows and the Avian eight independently driven reed groups. Editable free-format Blockbench projects contain the bind mesh and embedded skin. Motion JSON and emission maps remain separate.

## Integrating into Forge 1.12.2

Retrieve the library on the asset branch independently of the gameplay checkout. From ethereal_assets use Python 3 and a fresh destination.

```sh
python3 shared/stage.py /tmp/cacophony-stage cacophony_humanoid cacophony_quadruped cacophony_hunter cacophony_heavy cacophony_avian
```

1. Copy the staged src/main/resources/assets/projecthollow/ethereal_assets/cacophony folder into the corresponding resource tree. Keep the existing Java 8 hollow.Skeleton and hollow.EtherealMesh when using the v0.0.4 client. The staged Java file is a standalone example. Do not ship the source projects, demo files, scripts or whole library.
2. Copy the staged sounds/ethereals/cacophony_* directories and merge sounds.json by key. The [Forge example](../shared/audio/SoundRegistration.java) includes five acoustic rows and a shared cue list. Register each ResourceLocation once on both sides, such as projecthollow:cacophony_heavy.shockwave. Use the HOSTILE sound category, mono positioning and one randomly selected take per trigger. Add --audio-only before the destination for an audio-only export.
3. Use the established 192 × 128 textures with the base, body light and nucleus light passes. The core ring and chest hinges are geometry. The nucleus moves with breath, and its dedicated map uses the existing 32-tick pulse. No shader or external animation dependency is required. Optional ripple rings, refraction, bloom and attack-synchronized changes in light intensity require host rendering support. The offline previews use bloom.
4. Read each species manifest at integration time or generate a small cue table from it. The asset stager leaves the manifest out of the JAR. The pose sampler reads ticks, keys and impacts and ignores extra marker metadata. Feed it local animation time. Playback of sounds, blue cues and any world effects belongs to the host.

## Attack clock and dodge indicators

All timestamps are in local animation ticks at a nominal 20 Hz. In motion.json, impact is the existing integer array. Each marked clip also carries markers with anticipation, blue_cue, impact and recovery. The manifest mirrors these arrays. Each blue_cue entry corresponds to the impact at the same index, including every repeated strike. On action entry handle tick zero once. On later frames dispatch markers in the interval after the previous local tick through the new tick, including fractional foot contacts. Split the interval on loop wrap. Discard pending cues on interruption.

Use the same time-dilated animation clock for the pose, the existing blue indicator, the discharge and recovery. Avoid scheduling the impact from audio duration or wall time. Each windup and discharge is an independent event. Start the windup once, fade it if the action is interrupted and leave a quiet interval before the first impact. One-shots already playing do not stretch automatically with the sampler. To retain exact timing during slow motion the host needs to adjust, stop or fade those voices. A discharge still triggers at its impact marker. No time-scale code is included.

For Heavy shockwave, start the intake at 0, cue blue at 26, finish the intake at 31, strike at 34, vent at 40 and end at 64. The first strike follows three quiet ticks (150 ms normally). Seismic chord cues at 30 and 44, strikes at 38 and 52 and vents at 58. The Heavy's ordinary walk takes 32 ticks, pursuit 20, sprint 18 and charge 14. Pursuit suggests 4.1 blocks/s. Keep the [inherited sprint, braking and transition sequence](../petra/heavy/animations/LOCOMOTION.md). Play charge once on entry and charge_step at each contact. Use acoustic_recovery for the separate 34-tick chamber release. The sprint_stop clip handles braking.

## Suggested uses for the gameplay team

- Use the Humanoid's opening ribs to telegraph a directional double pulse. The brighter membrane is visible between pulses.
- The Quadruped's dorsal sequence can lead a howl ring, with pounce as a separate follow-up.
- The Hunter's fast tine vibration can telegraph a narrow lunge or three distinct blade contacts. Preserve the short pauses between them.
- The Heavy's shoulder compression can feed a radial ground wave. Its second seismic strike has a separate indicator time.
- The Avian's throat lift can precede an aerial cone. Aerial dive has its own strike marker.
- Use acoustic_buildup, chamber_expansion and acoustic_recovery for staged resonance. Full attack clips already include anticipation and release. Avoid playing the standalone buildup on top of an attack windup.

These are visual and sound cues only. The library contains no AI, damage, status logic, player audio changes or boss content.

## Sound workshop and tests

The original synthesis uses a turbulent reed, resonant filters, detuned oscillators, struck shell modes, shaped pressure bursts and delayed reflections. No third-party audio enters the synthesis. sounds/events.json documents descriptions, recommended linear gain, pitch ranges, local event ticks, lengths and measured peaks. seconds uses the final Vorbis granule. decoded_seconds includes decoder padding where present. Do not repeat idle on every loop without a cooldown. Limit simultaneous voices and audition at conservative levels. Per-take measurements cannot predict loudness after distance attenuation, simultaneous playback or device processing.

Run from ethereal_assets with Python 3, NumPy, SciPy, Pillow, DejaVu Sans and FFmpeg with libvorbis, libx264 and MP3 support. Back up manual edits first. Regeneration overwrites exported assets. The model and motion generators reuse Petra bind pivots and foundation actions. The sound generator uses no Petra recordings. Rebuild without --reuse when changing synthesis or timing.

```sh
for species in humanoid quadruped hunter heavy avian; do
  python3 cacophony/source/build.py "$species"
  python3 cacophony/source/motion.py "$species"
  python3 cacophony/source/sound.py "$species"
  python3 cacophony/source/preview_species.py "$species"
done
python3 shared/catalog.py
python3 cacophony/source/reel.py
python3 shared/check_library.py
python3 cacophony/source/verify.py
```

The standalone Java verifier accepts the five species directories as arguments. Local checks cover mesh triangles, pose sampling, tick order, sound file staging, attack markers, pitch-independent authored gaps and event registration names. The GIFs use selected samples and the video holds frames between samples. In-game blending, Blockbench round trips, simultaneous sound mixing, collision fit and rendering cost still require live testing. Rigid structures may intersect during collapse or extreme turns.
