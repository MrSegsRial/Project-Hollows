# cacophony_humanoid

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `cacophony_humanoid`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [2.064614, 2.632997, 1.050705]. Suggested body width and height are 0.95 and 2.35.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.001787, 1.85057, -0.457199] | [0.347249, 0.348072, 0.259218] |
| Suggested nucleus target | [0.0, 1.85057, -0.510812] | [0.221236, 0.2701, 0.151992] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.85057, -0.46264]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Cacophony handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 52 | yes | — | — | — | idle @ 0 |
| walk | 22 | yes | — | — | — | walk @ 0, walk @ 11.0 |
| run | 14 | yes | — | — | — | run @ 0, run @ 7.0 |
| attack | 14 | no | 2 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 11 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 38 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| resonance_idle | 52 | yes | — | — | — | idle @ 0 |
| acoustic_buildup | 22 | no | — | — | — | buildup @ 0 |
| chamber_expansion | 18 | no | — | — | — | expand @ 0 |
| acoustic_recovery | 20 | no | — | — | — | recovery @ 0 |
| sonic_pulse | 30 | no | 10 | 15 | 18 | sonic_pulse_wind @ 0, sonic_pulse @ 15, recovery @ 18 |
| sustained | 51 | no | 10, 18, 26 | 15, 23, 31 | 34 | sustained_wind @ 0, sustained @ 15, sustained @ 23, sustained @ 31, recovery @ 34 |
| resonance_overload | 46 | no | 19 | 24 | 27 | resonance_overload_wind @ 0, resonance_overload @ 24, recovery @ 27 |
| rib_chorus | 44 | no | 13, 21 | 18, 26 | 29 | rib_chorus_wind @ 0, rib_chorus @ 18, rib_chorus @ 26, recovery @ 29 |
| parry | 15 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
