# inverto_hunter

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `inverto_hunter`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [3.277618, 2.976408, 3.064266]. Suggested body width and height are 0.84 and 2.45.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.004386, 2.04036, -0.553594] | [0.333321, 0.32455, 0.186631] |
| Suggested nucleus target | [0.0, 2.04036, -0.553594] | [0.200374, 0.200374, 0.186631] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.04036, -0.55169]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
