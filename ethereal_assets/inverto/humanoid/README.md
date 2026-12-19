# inverto_humanoid

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `inverto_humanoid`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [2.37638, 2.803664, 0.93792]. Suggested body width and height are 0.95 and 2.35.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.005851, 1.85057, -0.46518] | [0.444639, 0.432938, 0.248959] |
| Suggested nucleus target | [0.0, 1.85057, -0.46518] | [0.267292, 0.267292, 0.248959] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.85057, -0.46264]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
