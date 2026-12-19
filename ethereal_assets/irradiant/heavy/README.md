# irradiant_heavy

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `irradiant_heavy`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [5.101572, 5.235934, 2.163222]. Suggested body width and height are 2.2 and 3.55.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 2.91985, -1.113242] | [0.98521, 0.98521, 0.907725] |
| Suggested nucleus target | [-0.015434, 2.91985, -1.337896] | [0.390302, 0.5928, 0.458417] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.91985, -1.25218]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
