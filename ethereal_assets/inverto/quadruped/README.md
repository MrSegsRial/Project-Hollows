# inverto_quadruped

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `inverto_quadruped`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [1.963643, 2.045861, 3.60067]. Suggested body width and height are 1.25 and 1.4.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.005569, 1.1056, -1.262178] | [0.423189, 0.412052, 0.236949] |
| Suggested nucleus target | [0.0, 1.1056, -1.262178] | [0.254398, 0.254398, 0.236949] |

The torso carries core and its child nucleus. Both pivot at [0.0, 1.1056, -1.25976]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.
