# nilak_heavy

![Nilak roster](../previews/lineup.png)

Follow the [Forge import guide](../../README.md) using `nilak_heavy`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [5.434201, 4.271928, 2.686307]. Suggested body width and height are 2.2 and 3.55.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 2.91985, -1.159815] | [1.056016, 1.056016, 0.926998] |
| Suggested nucleus target | [0.015943, 2.91985, -1.422328] | [0.403176, 0.700598, 0.401971] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.91985, -1.25218]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Nilak handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 84 | yes | — | — | — | idle @ 0 |
| walk | 32 | yes | — | — | — | walk @ 0, walk @ 16.0 |
| run | 20 | yes | — | — | — | run @ 0, run @ 10.0 |
| attack | 26 | no | 11 | 14 | 21 | attack_wind @ 0, attack @ 14, recovery @ 21 |
| heavy_attack | 40 | no | 21 | 24 | 31 | heavy_attack_wind @ 0, heavy_attack @ 24, recovery @ 31 |
| slam | 50 | no | 27 | 30 | 37 | slam_wind @ 0, slam @ 30, recovery @ 37 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 65 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| sprint | 18 | yes | — | — | — | sprint @ 0, sprint @ 9 |
| charge | 14 | yes | — | — | — | charge @ 0, charge_step @ 0, charge_step @ 7 |
| walk_to_sprint | 24 | no | — | — | — | sprint @ 0, sprint @ 12 |
| sprint_stop | 24 | no | — | — | — | sprint @ 0, brake @ 8, sprint @ 8, sprint @ 20 |
| sprint_to_charge | 16 | no | — | — | — | sprint @ 0, sprint @ 8.5 |
| charge_to_sprint | 16 | no | — | — | — | sprint @ 0, sprint @ 7.5 |
| expansion | 34 | no | — | — | — | expansion @ 0 |
| compression | 28 | no | — | — | — | compression @ 0 |
| frost_buildup | 42 | no | — | — | — | buildup @ 0 |
| recovery | 36 | no | — | — | — | recovery @ 0 |
| thermal_fracture | 39 | no | — | — | — | thermal_fracture @ 0 |
| glacial_discharge | 49 | no | 30 | 33 | 40 | glacial_discharge_wind @ 0, glacial_discharge @ 33, recovery @ 40 |
| shelf_crush | 62 | no | 32 | 35 | 42 | shelf_crush_wind @ 0, shelf_crush @ 35, recovery @ 42 |
| fault_slam | 68 | no | 31, 45 | 34, 48 | 55 | fault_slam_wind @ 0, fault_slam @ 34, fault_slam @ 48, recovery @ 55 |
| pursuit | 20 | yes | — | — | — | run @ 0, run @ 10 |
| parry | 22 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
