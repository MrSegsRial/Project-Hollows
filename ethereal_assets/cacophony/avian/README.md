# cacophony_avian

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `cacophony_avian`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [4.85025, 1.781795, 2.89314]. Suggested body width and height are 0.65 and 0.95.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.001248, 0.596, -0.457148] | [0.242675, 0.243252, 0.181155] |
| Suggested nucleus target | [0.0, 0.596, -0.494615] | [0.154612, 0.18876, 0.10622] |

The torso carries core and its child nucleus. Both pivot at [0.0, 0.596, -0.46095]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
