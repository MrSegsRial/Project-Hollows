# miasma_heavy

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `miasma_heavy`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [6.246958, 4.578071, 2.598526]. Suggested body width and height are 2.2 and 3.55.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 2.900604, -1.26869] | [1.042544, 1.147863, 0.78998] |
| Suggested nucleus target | [-0.007041, 2.948236, -1.361789] | [0.598519, 0.874288, 0.603782] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.91985, -1.25218]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Miasma handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 64 | yes | — | — | — | idle @ 0 |
| walk | 32 | yes | — | — | — | walk @ 0, walk @ 16.0 |
| run | 20 | yes | — | — | — | run @ 0, run @ 10.0 |
| attack | 26 | no | 5 | 14 | 20 | attack_wind @ 0, attack @ 14, recovery @ 20 |
| heavy_attack | 40 | no | 15 | 24 | 30 | heavy_attack_wind @ 0, heavy_attack @ 24, recovery @ 30 |
| slam | 50 | no | 21 | 30 | 36 | slam_wind @ 0, slam @ 30, recovery @ 36 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 58 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| sprint | 18 | yes | — | — | — | sprint @ 0, sprint @ 9 |
| charge | 14 | yes | — | — | — | charge @ 0, charge_step @ 0, charge_step @ 7 |
| walk_to_sprint | 24 | no | — | — | — | sprint @ 0, sprint @ 12 |
| sprint_stop | 24 | no | — | — | — | sprint @ 0, brake @ 8, sprint @ 8, sprint @ 20 |
| sprint_to_charge | 16 | no | — | — | — | sprint @ 0, sprint @ 8.5 |
| charge_to_sprint | 16 | no | — | — | — | sprint @ 0, sprint @ 7.5 |
| growth | 33 | no | — | — | — | growth @ 0 |
| contraction | 24 | no | — | — | — | contraction @ 0 |
| ether_buildup | 38 | no | — | — | — | buildup @ 0 |
| recovery | 34 | no | — | — | — | recovery @ 0 |
| convulsion | 36 | no | — | — | — | convulsion @ 0 |
| discharge | 46 | no | 20 | 29 | 35 | discharge_wind @ 0, discharge @ 29, recovery @ 35 |
| carapace_crush | 58 | no | 23 | 32 | 38 | carapace_crush_wind @ 0, carapace_crush @ 32, recovery @ 38 |
| brood_heave | 61 | no | 18, 32 | 27, 41 | 47 | brood_heave_wind @ 0, brood_heave @ 27, brood_heave @ 41, recovery @ 47 |
| pursuit | 20 | yes | — | — | — | run @ 0, run @ 10 |
| parry | 22 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
