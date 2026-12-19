# nilak_quadruped

![Nilak roster](../previews/lineup.png)

Follow the [Forge import guide](../../README.md) using `nilak_quadruped`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [1.399534, 2.089522, 3.8305]. Suggested body width and height are 1.25 and 1.4.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 1.1056, -1.225519] | [0.391476, 0.391476, 0.343647] |
| Suggested nucleus target | [0.00591, 1.1056, -1.322836] | [0.149461, 0.259718, 0.149014] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.1056, -1.25976]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Nilak handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 54 | yes | — | — | — | idle @ 0 |
| walk | 22 | yes | — | — | — | walk @ 0, walk @ 11.0 |
| run | 14 | yes | — | — | — | run @ 0, run @ 7.0 |
| attack | 14 | no | 4 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 13 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| charge | 24 | no | 11 | 14 | 17 | charge @ 0, charge_hit @ 14, recovery @ 17 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 42 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| expansion | 19 | no | — | — | — | expansion @ 0 |
| compression | 14 | no | — | — | — | compression @ 0 |
| frost_buildup | 24 | no | — | — | — | buildup @ 0 |
| recovery | 18 | no | — | — | — | recovery @ 0 |
| thermal_fracture | 23 | no | — | — | — | thermal_fracture @ 0 |
| glacial_discharge | 32 | no | 13 | 16 | 19 | glacial_discharge_wind @ 0, glacial_discharge @ 16, recovery @ 19 |
| ice_pounce | 32 | no | 15 | 18 | 21 | ice_pounce_wind @ 0, ice_pounce @ 18, recovery @ 21 |
| fang_lunge | 24 | no | 9 | 12 | 15 | fang_lunge_wind @ 0, fang_lunge @ 12, recovery @ 15 |
| parry | 14 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
