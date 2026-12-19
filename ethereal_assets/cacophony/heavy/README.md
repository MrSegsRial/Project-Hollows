# cacophony_heavy

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `cacophony_heavy`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [5.442054, 4.679364, 2.077179]. Suggested body width and height are 2.2 and 3.55.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.004524, 2.91985, -1.238402] | [0.879371, 0.881458, 0.656443] |
| Suggested nucleus target | [0.0, 2.91985, -1.374171] | [0.560258, 0.684, 0.384904] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.91985, -1.25218]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Cacophony handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 72 | yes | — | — | — | idle @ 0 |
| walk | 32 | yes | — | — | — | walk @ 0, walk @ 16.0 |
| run | 20 | yes | — | — | — | run @ 0, run @ 10.0 |
| attack | 26 | no | 6 | 14 | 20 | attack_wind @ 0, attack @ 14, recovery @ 20 |
| heavy_attack | 40 | no | 16 | 24 | 30 | heavy_attack_wind @ 0, heavy_attack @ 24, recovery @ 30 |
| slam | 50 | no | 22 | 30 | 36 | slam_wind @ 0, slam @ 30, recovery @ 36 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 56 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| sprint | 18 | yes | — | — | — | sprint @ 0, sprint @ 9 |
| charge | 14 | yes | — | — | — | charge @ 0, charge_step @ 0, charge_step @ 7 |
| walk_to_sprint | 24 | no | — | — | — | sprint @ 0, sprint @ 12 |
| sprint_stop | 24 | no | — | — | — | sprint @ 0, brake @ 8, sprint @ 8, sprint @ 20 |
| sprint_to_charge | 16 | no | — | — | — | sprint @ 0, sprint @ 8.5 |
| charge_to_sprint | 16 | no | — | — | — | sprint @ 0, sprint @ 7.5 |
| resonance_idle | 72 | yes | — | — | — | idle @ 0 |
| acoustic_buildup | 36 | no | — | — | — | buildup @ 0 |
| chamber_expansion | 30 | no | — | — | — | expand @ 0 |
| acoustic_recovery | 34 | no | — | — | — | recovery @ 0 |
| sonic_pulse | 41 | no | 18 | 26 | 32 | sonic_pulse_wind @ 0, sonic_pulse @ 26, recovery @ 32 |
| sustained | 62 | no | 18, 27, 35 | 26, 34, 42 | 48 | sustained_wind @ 0, sustained @ 26, sustained @ 34, sustained @ 42, recovery @ 48 |
| resonance_overload | 57 | no | 27 | 35 | 41 | resonance_overload_wind @ 0, resonance_overload @ 35, recovery @ 41 |
| shockwave | 64 | no | 26 | 34 | 40 | shockwave_wind @ 0, shockwave @ 34, recovery @ 40 |
| seismic_chord | 78 | no | 30, 44 | 38, 52 | 58 | seismic_chord_wind @ 0, seismic_chord @ 38, seismic_chord @ 52, recovery @ 58 |
| pursuit | 20 | yes | — | — | — | run @ 0, run @ 10 |
| parry | 22 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
