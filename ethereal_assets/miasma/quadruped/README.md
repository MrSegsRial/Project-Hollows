# miasma_quadruped

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `miasma_quadruped`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [1.546588, 1.875967, 3.682319]. Suggested body width and height are 1.25 and 1.4.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 1.098145, -1.266156] | [0.403846, 0.444642, 0.306011] |
| Suggested nucleus target | [-0.002728, 1.116596, -1.302219] | [0.231845, 0.338669, 0.233884] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.1056, -1.25976]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Miasma handoff](../README.md) · [Sound definitions](sounds/events.json)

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
| death | 38 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| growth | 20 | no | — | — | — | growth @ 0 |
| contraction | 16 | no | — | — | — | contraction @ 0 |
| ether_buildup | 21 | no | — | — | — | buildup @ 0 |
| recovery | 18 | no | — | — | — | recovery @ 0 |
| convulsion | 24 | no | — | — | — | convulsion @ 0 |
| discharge | 33 | no | 10 | 16 | 19 | discharge_wind @ 0, discharge @ 16, recovery @ 19 |
| pounce | 30 | no | 11 | 17 | 20 | pounce_wind @ 0, pounce @ 17, recovery @ 20 |
| jaw_lunge | 23 | no | 6 | 12 | 15 | jaw_lunge_wind @ 0, jaw_lunge @ 12, recovery @ 15 |
| parry | 14 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
