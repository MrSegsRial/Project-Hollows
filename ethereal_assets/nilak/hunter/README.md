# nilak_hunter

![Nilak roster](../previews/lineup.png)

Follow the [Forge import guide](../../README.md) using `nilak_hunter`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [2.456397, 2.805099, 1.92051]. Suggested body width and height are 0.84 and 2.45.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 2.04036, -0.524649] | [0.309162, 0.309162, 0.27139] |
| Suggested nucleus target | [0.004668, 2.04036, -0.601503] | [0.118035, 0.20511, 0.117682] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.04036, -0.55169]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Nilak handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 48 | yes | — | — | — | idle @ 0 |
| walk | 16 | yes | — | — | — | walk @ 0, walk @ 8.0 |
| run | 10 | yes | — | — | — | run @ 0, run @ 5.0 |
| attack | 14 | no | 4 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 13 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| lunge | 18 | no | 7 | 10 | 13 | lunge_wind @ 0, lunge @ 10, recovery @ 13 |
| rapid | 16 | no | 2, 8 | 5, 11 | 14 | rapid_wind @ 0, rapid @ 5, rapid @ 11, recovery @ 14 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 38 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| expansion | 16 | no | — | — | — | expansion @ 0 |
| compression | 12 | no | — | — | — | compression @ 0 |
| frost_buildup | 18 | no | — | — | — | buildup @ 0 |
| recovery | 13 | no | — | — | — | recovery @ 0 |
| thermal_fracture | 17 | no | — | — | — | thermal_fracture @ 0 |
| glacial_discharge | 29 | no | 10 | 13 | 16 | glacial_discharge_wind @ 0, glacial_discharge @ 13, recovery @ 16 |
| edge_flurry | 26 | no | 7, 12, 17 | 10, 15, 20 | 23 | edge_flurry_wind @ 0, edge_flurry @ 10, edge_flurry @ 15, edge_flurry @ 20, recovery @ 23 |
| lance_dash | 20 | no | 7 | 10 | 13 | lance_dash_wind @ 0, lance_dash @ 10, recovery @ 13 |
| parry | 11 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
