# cacophony_quadruped

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `cacophony_quadruped`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [1.42321, 1.87752, 3.72247]. Suggested body width and height are 1.25 and 1.4.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.001909, 1.1056, -1.253946] | [0.371032, 0.371914, 0.276973] |
| Suggested nucleus target | [0.0, 1.1056, -1.311231] | [0.23639, 0.2886, 0.162403] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.1056, -1.25976]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Cacophony handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 48 | yes | — | — | — | idle @ 0 |
| walk | 22 | yes | — | — | — | walk @ 0, walk @ 11.0 |
| run | 14 | yes | — | — | — | run @ 0, run @ 7.0 |
| attack | 14 | no | 1 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 10 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| charge | 24 | no | 8 | 14 | 17 | charge @ 0, charge_hit @ 14, recovery @ 17 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 40 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| resonance_idle | 48 | yes | — | — | — | idle @ 0 |
| acoustic_buildup | 24 | no | — | — | — | buildup @ 0 |
| chamber_expansion | 20 | no | — | — | — | expand @ 0 |
| acoustic_recovery | 22 | no | — | — | — | recovery @ 0 |
| sonic_pulse | 32 | no | 11 | 17 | 20 | sonic_pulse_wind @ 0, sonic_pulse @ 17, recovery @ 20 |
| sustained | 53 | no | 11, 19, 27 | 17, 25, 33 | 36 | sustained_wind @ 0, sustained @ 17, sustained @ 25, sustained @ 33, recovery @ 36 |
| resonance_overload | 48 | no | 20 | 26 | 29 | resonance_overload_wind @ 0, resonance_overload @ 26, recovery @ 29 |
| howl | 48 | no | 14, 22 | 20, 28 | 31 | howl_wind @ 0, howl @ 20, howl @ 28, recovery @ 31 |
| pounce | 26 | no | 8 | 14 | 17 | pounce_wind @ 0, pounce @ 14, recovery @ 17 |
| parry | 14 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
