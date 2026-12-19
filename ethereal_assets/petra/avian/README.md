# petra_avian

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `petra_avian`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [4.33908, 1.25, 2.41156]. Suggested body width and height are 0.65 and 0.95.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.00874, 0.60763, -0.451695] | [0.22804, 0.2201, 0.15787] |
| Suggested nucleus target | [0.001255, 0.5956, -0.474185] | [0.10675, 0.1076, 0.11289] |

The torso carries core and its child nucleus. Both pivot at [0.0, 0.596, -0.46095]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
