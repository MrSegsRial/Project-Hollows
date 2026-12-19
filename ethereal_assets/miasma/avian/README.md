# miasma_avian

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `miasma_avian`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [5.178708, 1.49612, 2.530388]. Suggested body width and height are 0.65 and 0.95.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 0.591434, -0.464866] | [0.247304, 0.272287, 0.187393] |
| Suggested nucleus target | [-0.00167, 0.602734, -0.486951] | [0.141976, 0.207391, 0.143224] |

The torso carries core and its child nucleus. Both pivot at [0.0, 0.596, -0.46095]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Miasma handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 43 | yes | — | — | — | idle @ 0 |
| walk | 16 | yes | — | — | — | walk @ 0, walk @ 8.0 |
| run | 10 | yes | — | — | — | run @ 0, run @ 5.0 |
| attack | 14 | no | 2 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 11 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 37 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| flight | 14 | yes | — | — | — | wing @ 0 |
| takeoff | 18 | no | — | — | — | takeoff @ 1 |
| landing | 22 | no | — | — | — | landing @ 16 |
| growth | 19 | no | — | — | — | growth @ 0 |
| contraction | 13 | no | — | — | — | contraction @ 0 |
| ether_buildup | 22 | no | — | — | — | buildup @ 0 |
| recovery | 20 | no | — | — | — | recovery @ 0 |
| convulsion | 23 | no | — | — | — | convulsion @ 0 |
| discharge | 32 | no | 10 | 15 | 18 | discharge_wind @ 0, discharge @ 15, recovery @ 18 |
| talon_dive | 34 | no | 15 | 20 | 23 | talon_dive_wind @ 0, talon_dive @ 20, recovery @ 23 |
| wing_shear | 27 | no | 7, 13 | 12, 18 | 21 | wing_shear_wind @ 0, wing_shear @ 12, wing_shear @ 18, recovery @ 21 |
| parry | 13 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
