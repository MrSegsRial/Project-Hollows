# irradiant_quadruped

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `irradiant_quadruped`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [1.48826, 2.081212, 3.725382]. Suggested body width and height are 1.25 and 1.4.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 1.1056, -1.211498] | [0.34223, 0.34223, 0.315315] |
| Suggested nucleus target | [-0.005361, 1.1056, -1.289535] | [0.135579, 0.20592, 0.15924] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.1056, -1.25976]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
