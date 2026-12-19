# inverto_avian

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `inverto_avian`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [4.875377, 1.67804, 2.44814]. Suggested body width and height are 0.65 and 0.95.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.00375, 0.596, -0.462578] | [0.284961, 0.277462, 0.159554] |
| Suggested nucleus target | [0.0, 0.596, -0.462578] | [0.171302, 0.171302, 0.159554] |

The torso carries core and its child nucleus. Both pivot at [0.0, 0.596, -0.46095]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
