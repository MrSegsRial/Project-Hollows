# inverto_heavy

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `inverto_heavy`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [6.377217, 4.810273, 2.242909]. Suggested body width and height are 2.2 and 3.55.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.013311, 2.91985, -1.25796] | [1.01162, 0.984998, 0.56642] |
| Suggested nucleus target | [0.0, 2.91985, -1.25796] | [0.60813, 0.60813, 0.56642] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.91985, -1.25218]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
