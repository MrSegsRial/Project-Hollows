# petra_heavy

![Bind-style idle view](previews/preview.png)
![32 tick core pulse](previews/core.gif)

Follow the [Forge import guide](../../README.md) using `petra_heavy`. See [manifest.json](manifest.json) for relative runtime paths, exact hierarchy and timing. Edit the free-format project in models. The runtime uses rig.json and animations/motion.json.

All triples are XYZ in blocks at rest. The model spans [5.35321, 4.15, 2.43236]. Suggested body width and height are 2.2 and 3.55.

| Part | Center | Dimensions |
| --- | --- | --- |
| Complete guarded core | [0.0, 2.91985, -1.213335] | [1.03976, 1.0456, 0.66223] |
| Suggested nucleus target | [0.005265, 2.91818, -1.307675] | [0.44781, 0.45138, 0.47355] |

The torso carries core and its child nucleus. Both pivot at [0.0, 2.91985, -1.25218]. The target excludes the surrounding guards. Apply the animated bone chain before world placement. These measurements carry no combat behavior.

[Heavy sprint, charge, transitions and footfall timing](animations/LOCOMOTION.md)
