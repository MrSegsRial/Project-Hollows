# petra_humanoid

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `petra_humanoid`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [2.33142, 2.55, 1.29686]. Suggested body width and height are 0.95 and 2.35.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 1.85057, -0.446965] | [0.42314, 0.42314, 0.26735] |
| Suggested nucleus target | [0.002125, 1.849895, -0.48505] | [0.18079, 0.18223, 0.19118] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.85057, -0.46264]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
