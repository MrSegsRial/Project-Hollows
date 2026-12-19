# nilak_avian

![Nilak roster](../previews/lineup.png)

Follow the [Forge import guide](../../README.md) using `nilak_avian`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [4.29614, 1.576059, 2.299398]. Suggested body width and height are 0.65 and 0.95.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 0.596, -0.439708] | [0.24286, 0.24286, 0.213188] |
| Suggested nucleus target | [0.003666, 0.596, -0.50008] | [0.092721, 0.161122, 0.092444] |

The torso carries core and its child nucleus. Both pivot at [0.0, 0.596, -0.46095]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Nilak handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 52 | yes | — | — | — | idle @ 0 |
| walk | 16 | yes | — | — | — | walk @ 0, walk @ 8.0 |
| run | 10 | yes | — | — | — | run @ 0, run @ 5.0 |
| attack | 14 | no | 4 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 13 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 43 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| flight | 14 | yes | — | — | — | wing @ 0 |
| takeoff | 18 | no | — | — | — | takeoff @ 1 |
| landing | 22 | no | — | — | — | landing @ 16 |
| expansion | 18 | no | — | — | — | expansion @ 0 |
| compression | 16 | no | — | — | — | compression @ 0 |
| frost_buildup | 21 | no | — | — | — | buildup @ 0 |
| recovery | 20 | no | — | — | — | recovery @ 0 |
| thermal_fracture | 20 | no | — | — | — | thermal_fracture @ 0 |
| glacial_discharge | 33 | no | 14 | 17 | 20 | glacial_discharge_wind @ 0, glacial_discharge @ 17, recovery @ 20 |
| frost_dive | 36 | no | 19 | 22 | 25 | frost_dive_wind @ 0, frost_dive @ 22, recovery @ 25 |
| wing_cut | 30 | no | 10, 17 | 13, 20 | 23 | wing_cut_wind @ 0, wing_cut @ 13, wing_cut @ 20, recovery @ 23 |
| parry | 13 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
