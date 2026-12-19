# miasma_humanoid

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `miasma_humanoid`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [2.293004, 2.703874, 1.027044]. Suggested body width and height are 0.95 and 2.35.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 1.843443, -0.468754] | [0.386078, 0.42508, 0.292548] |
| Suggested nucleus target | [-0.002607, 1.861082, -0.503231] | [0.221645, 0.32377, 0.223594] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.85057, -0.46264]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Performance GIF](previews/performance.gif) · [Miasma handoff](../README.md) · [Sound definitions](sounds/events.json)

## Local animation ticks

Use 20 ticks per second at normal speed. An em dash means no marker. Cue names map to event suffixes. Contact lists include foot cues. Attack anticipation starts at tick zero. Repeated strikes use the blue cue and impact columns in matching order.

| Clip | Duration | Loop | Blue cue | Impact | Recovery | Audio event and tick |
| --- | ---: | --- | --- | --- | --- | --- |
| idle | 57 | yes | — | — | — | idle @ 0 |
| walk | 22 | yes | — | — | — | walk @ 0, walk @ 11.0 |
| run | 14 | yes | — | — | — | run @ 0, run @ 7.0 |
| attack | 14 | no | 2 | 7 | 10 | attack_wind @ 0, attack @ 7, recovery @ 10 |
| heavy_attack | 26 | no | 11 | 16 | 19 | heavy_attack_wind @ 0, heavy_attack @ 16, recovery @ 19 |
| hurt | 12 | no | — | — | — | hurt @ 0 |
| death | 43 | no | — | — | — | death @ 0 |
| spawn | 34 | no | — | — | — | spawn @ 0 |
| growth | 23 | no | — | — | — | growth @ 0 |
| contraction | 16 | no | — | — | — | contraction @ 0 |
| ether_buildup | 24 | no | — | — | — | buildup @ 0 |
| recovery | 21 | no | — | — | — | recovery @ 0 |
| convulsion | 28 | no | — | — | — | convulsion @ 0 |
| discharge | 35 | no | 13 | 18 | 21 | discharge_wind @ 0, discharge @ 18, recovery @ 21 |
| tendon_snap | 29 | no | 8 | 13 | 16 | tendon_snap_wind @ 0, tendon_snap @ 13, recovery @ 16 |
| raking_frenzy | 36 | no | 10, 16 | 15, 21 | 24 | raking_frenzy_wind @ 0, raking_frenzy @ 15, raking_frenzy @ 21, recovery @ 24 |
| parry | 15 | no | — | — | — | — |
| parried | 7 | no | — | — | — | — |

Detection and aggression are separate state-entry cues. All gains, pitch ranges, lengths and decoded peaks appear in the sound definitions.
