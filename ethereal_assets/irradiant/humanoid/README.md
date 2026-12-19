# irradiant_humanoid

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `irradiant_humanoid`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [2.051968, 2.916148, 1.110533]. Suggested body width and height are 0.95 and 2.35.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 1.85057, -0.409259] | [0.378528, 0.378528, 0.348758] |
| Suggested nucleus target | [-0.00593, 1.85057, -0.495574] | [0.149958, 0.22776, 0.176129] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.85057, -0.46264]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
