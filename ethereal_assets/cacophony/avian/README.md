# cacophony_avian

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `cacophony_avian`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [4.85025, 1.781795, 2.89314]. Suggested body width and height are 0.65 and 0.95.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.001248, 0.596, -0.457148] | [0.242675, 0.243252, 0.181155] |
| Suggested nucleus target | [0.0, 0.596, -0.494615] | [0.154612, 0.18876, 0.10622] |

The torso carries core and its child nucleus. Both pivot at [0.0, 0.596, -0.46095]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Cacophony handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 40 | yes | — | — | — | idle @ 0 |
| walk | 16 | yes | — | — | — | walk @ 0, walk @ 8.0 |
| run | 10 | yes | — | — | — | run @ 0, run @ 5.0 |
| attack | 14 | no | 2 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 11 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 32 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| flight | 14 | yes | — | — | — | wing @ 0 |
| takeoff | 18 | no | — | — | — | takeoff @ 1 |
| landing | 22 | no | — | — | — | landing @ 16 |
| resonance_idle | 40 | yes | — | — | — | idle @ 0 |
| acoustic_buildup | 18 | no | — | — | — | buildup @ 0 |
| chamber_expansion | 16 | no | — | — | — | expand @ 0 |
| acoustic_recovery | 18 | no | — | — | — | recovery @ 0 |
| sonic_pulse | 28 | no | 8 | 13 | 16 | sonic_pulse_wind @ 0, sonic_pulse @ 13, recovery @ 16 |
| sustained | 49 | no | 8, 16, 24 | 13, 21, 29 | 32 | sustained_wind @ 0, sustained @ 13, sustained @ 21, sustained @ 29, recovery @ 32 |
| resonance_overload | 44 | no | 17 | 22 | 25 | resonance_overload_wind @ 0, resonance_overload @ 22, recovery @ 25 |
| sonic_scream | 42 | no | 11, 19 | 16, 24 | 27 | sonic_scream_wind @ 0, sonic_scream @ 16, sonic_scream @ 24, recovery @ 27 |
| aerial_dive | 32 | no | 14 | 19 | 22 | aerial_dive_wind @ 0, aerial_dive @ 19, recovery @ 22 |
| parry | 13 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
