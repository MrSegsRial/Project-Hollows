# cacophony_hunter

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `cacophony_hunter`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [3.1529, 2.767693, 2.434855]. Suggested body width and height are 0.84 and 2.45.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.001688, 2.04036, -0.546547] | [0.328221, 0.329, 0.245014] |
| Suggested nucleus target | [0.0, 2.04036, -0.597222] | [0.209114, 0.2553, 0.143663] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.04036, -0.55169]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
