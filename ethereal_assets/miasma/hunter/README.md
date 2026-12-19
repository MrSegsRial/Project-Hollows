# miasma_hunter

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `miasma_hunter`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [3.071051, 2.837565, 2.697285]. Suggested body width and height are 0.84 and 2.45.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 2.034957, -0.556325] | [0.292698, 0.322268, 0.22179] |
| Suggested nucleus target | [-0.001976, 2.04833, -0.582463] | [0.168037, 0.245461, 0.169514] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.04036, -0.55169]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Miasma handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 35 | yes | — | — | — | idle @ 0 |
| walk | 16 | yes | — | — | — | walk @ 0, walk @ 8.0 |
| run | 10 | yes | — | — | — | run @ 0, run @ 5.0 |
| attack | 14 | no | 3 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 12 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| lunge | 18 | no | 6 | 10 | 13 | lunge_wind @ 0, lunge @ 10, recovery @ 13 |
| rapid | 16 | no | 1, 7 | 5, 11 | 14 | rapid_wind @ 0, rapid @ 5, rapid @ 11, recovery @ 14 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 32 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| growth | 14 | no | — | — | — | growth @ 0 |
| contraction | 11 | no | — | — | — | contraction @ 0 |
| ether_buildup | 16 | no | — | — | — | buildup @ 0 |
| recovery | 13 | no | — | — | — | recovery @ 0 |
| convulsion | 19 | no | — | — | — | convulsion @ 0 |
| discharge | 29 | no | 8 | 12 | 15 | discharge_wind @ 0, discharge @ 12, recovery @ 15 |
| saw_cross | 24 | no | 5, 10 | 9, 14 | 17 | saw_cross_wind @ 0, saw_cross @ 9, saw_cross @ 14, recovery @ 17 |
| hook_thrust | 18 | no | 4 | 8 | 11 | hook_thrust_wind @ 0, hook_thrust @ 8, recovery @ 11 |
| parry | 11 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
