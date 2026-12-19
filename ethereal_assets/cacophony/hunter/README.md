# cacophony_hunter

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `cacophony_hunter`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [3.1529, 2.767693, 2.434855]. Suggested body width and height are 0.84 and 2.45.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.001688, 2.04036, -0.546547] | [0.328221, 0.329, 0.245014] |
| Suggested nucleus target | [0.0, 2.04036, -0.597222] | [0.209114, 0.2553, 0.143663] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.04036, -0.55169]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Cacophony handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 32 | yes | — | — | — | idle @ 0 |
| walk | 16 | yes | — | — | — | walk @ 0, walk @ 8.0 |
| run | 10 | yes | — | — | — | run @ 0, run @ 5.0 |
| attack | 14 | no | 3 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 12 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| lunge | 18 | no | 6 | 10 | 13 | lunge_wind @ 0, lunge @ 10, recovery @ 13 |
| rapid | 16 | no | 1, 7 | 5, 11 | 14 | rapid_wind @ 0, rapid @ 5, rapid @ 11, recovery @ 14 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 28 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| resonance_idle | 32 | yes | — | — | — | idle @ 0 |
| acoustic_buildup | 14 | no | — | — | — | buildup @ 0 |
| chamber_expansion | 12 | no | — | — | — | expand @ 0 |
| acoustic_recovery | 14 | no | — | — | — | recovery @ 0 |
| sonic_pulse | 25 | no | 6 | 10 | 13 | sonic_pulse_wind @ 0, sonic_pulse @ 10, recovery @ 13 |
| sustained | 46 | no | 6, 14, 22 | 10, 18, 26 | 29 | sustained_wind @ 0, sustained @ 10, sustained @ 18, sustained @ 26, recovery @ 29 |
| resonance_overload | 41 | no | 15 | 19 | 22 | resonance_overload_wind @ 0, resonance_overload @ 19, recovery @ 22 |
| fork_lunge | 21 | no | 7 | 11 | 14 | fork_lunge_wind @ 0, fork_lunge @ 11, recovery @ 14 |
| blade_trill | 28 | no | 6, 11, 15 | 10, 14, 18 | 21 | blade_trill_wind @ 0, blade_trill @ 10, blade_trill @ 14, blade_trill @ 18, recovery @ 21 |
| parry | 11 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
