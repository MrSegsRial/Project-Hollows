# nilak_humanoid

![Nilak roster](../previews/lineup.png)

Follow the [Forge import guide](../../README.md) using `nilak_humanoid`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [2.080662, 2.658722, 1.039925]. Suggested body width and height are 0.95 and 2.35.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 1.85057, -0.430496] | [0.367512, 0.367512, 0.322611] |
| Suggested nucleus target | [0.005548, 1.85057, -0.521854] | [0.140312, 0.24382, 0.139893] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.85057, -0.46264]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Nilak handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 72 | yes | — | — | — | idle @ 0 |
| walk | 22 | yes | — | — | — | walk @ 0, walk @ 11.0 |
| run | 14 | yes | — | — | — | run @ 0, run @ 7.0 |
| attack | 14 | no | 4 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 13 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 46 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| expansion | 22 | no | — | — | — | expansion @ 0 |
| compression | 18 | no | — | — | — | compression @ 0 |
| frost_buildup | 28 | no | — | — | — | buildup @ 0 |
| recovery | 21 | no | — | — | — | recovery @ 0 |
| thermal_fracture | 26 | no | — | — | — | thermal_fracture @ 0 |
| glacial_discharge | 35 | no | 16 | 19 | 22 | glacial_discharge_wind @ 0, glacial_discharge @ 19, recovery @ 22 |
| rime_rake | 30 | no | 13 | 16 | 19 | rime_rake_wind @ 0, rime_rake @ 16, recovery @ 19 |
| split_claw | 38 | no | 15, 21 | 18, 24 | 27 | split_claw_wind @ 0, split_claw @ 18, split_claw @ 24, recovery @ 27 |
| parry | 15 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
