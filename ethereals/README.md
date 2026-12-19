# Project Hollow Ethereals

![Rest poses](lineup.png)
![Action poses](actions.png)

Left to right, the second row shows attack, charge, lunge, slam and flight. Each panel is framed independently. These offline renders use directional lighting and bloom.

## Dimensions

Bind bounds include spikes, tails and outstretched wings. Suggested collision sizes cover the central mass and need playtesting. Units are blocks.

| Rig | Width × height × depth | Suggested width × height |
|---|---|---|
| Humanoid | 2.33 × 2.55 × 1.30 | 0.95 × 2.35 |
| Quadruped | 1.30 × 1.85 × 3.70 | 1.25 × 1.40 |
| Hunter | 2.21 × 2.90 × 1.71 | 0.84 × 2.45 |
| Heavy | 5.35 × 4.15 × 2.16 | 2.20 × 3.55 |
| Avian | 4.34 × 1.25 × 2.41 | 0.65 × 0.95 |

## Forge 1.12.2 client integration

This folder is isolated from the build. Copy EtherealMesh.java into the client source package projecthollow.client.ethereal when integrating. Copy each lowercase rig folder's rig.json, motion.json, skin.png and light.png into assets/projecthollow/ethereals/<rig>/ in resources. Use the Forge client resource manager with ResourceLocation and UTF-8 readers. Close readers after construction. Cache one mesh per rig and reload on resource changes. Keep LWJGL 2 and Gson on the client side. No animation library is required.

In a client Render subclass, push the modelview at the interpolated foot position, orient local negative Z toward the target and use positive Y up. One unit is one block. Avoid ModelBase's pixel scaling. Pass elapsed ticks including partial ticks and head offsets in local degrees.

```java
float[][] pose = mesh.sample("idle", ageTicks, pitch, yaw);
Minecraft.getMinecraft().getTextureManager().bindTexture(skin);
mesh.draw(pose);
```

For emission bind light.png and draw the same pose again with white color, lighting off, lightmap 240/240 via OpenGlHelper, alpha testing enabled, depth writes off and GL_LEQUAL. Restore saved lightmap, lighting, texture, depth state, color and matrix. The 192 × 128 maps use six shared 64 px tiles with two pixel margins and nearest filtering. Each triangle maps to upper left, upper right and lower left inside its tile. The core has separate nested facets. Individual armor and spikes are separate parts, rigidly attached to their parent. Use part indices to swap meshes before drawing.

## Skeleton and editing

Root carries emergence and collapse. Its child pelvis owns torso and legL/R. Torso owns head, core and the paired armL/R, frontL/R or wingL/R roots. Arms continue through armLJoint to handL and mirror on R. Wings end at wingLJoint and wingRJoint. Legs and quadruped forelegs append Knee then Foot to the side name. Quadruped and avian tails chain tail0 through tail2 from torso. See rig.json for exact parent names and absolute pivots. Vertex positions use bind space. Apply local X, Y, Z rotations about each pivot, then translation and ancestor transforms.

Open the free-format .bbmodel to edit meshes at 16 units per block. It embeds the skin. Motion and light maps are separate. Python sources are authoritative for regeneration. Manual Blockbench edits require porting back to source or a custom exporter. Back up edits before rebuilding. With Python 3, NumPy, Pillow and SciPy installed, run from this directory.

```sh
python build.py hunter
python motion.py hunter
python preview.py
python action.py
```

Compile Verify.java alongside EtherealMesh.java with Gson and LWJGL 2. Run projecthollow.client.ethereal.Verify with all five lowercase folder names to check hierarchy, channels and pose sampling. Tested with ECJ targeting Java 8 and a Java 21 test VM. Forge drawing, Blockbench import and live performance remain unverified. Immediate mode favors simplicity. Profile and batch geometry before rendering crowds. The rigs use forward kinematics with no ground correction. Feet, wings and spikes can slide or clip, particularly during collapse. Blend between clips in the host. Spawn starts underground and flight includes a vertical offset. Account for those offsets when positioning the entity.

## Timing

Times are ticks at 20 per second. Each cell gives duration followed by optional impact ticks after @. Watch for elapsed time crossing each impact, including skipped frames. Idle, walk, run and flight loop. Other clips hold their last pose. Motion keys store degrees XYZ then block offsets XYZ, defaulting to zero. Sampling uses smoothstep between poses. Impacts are visual cues only.

|Clip|humanoid|quadruped|hunter|heavy|avian|
|---|---|---|---|---|---|
|idle|44|44|44|66|44|
|walk|22|22|16|32|16|
|run|14|14|10|20|10|
|attack|14 @ 7|14 @ 7|14 @ 7|26 @ 14|14 @ 7|
|heavy_attack|26 @ 16|26 @ 16|26 @ 16|40 @ 24|26 @ 16|
|hurt|12|12|12|12|12|
|death|24|24|24|38|24|
|spawn|34|34|34|34|34|
|charge|—|24 @ 14|—|—|—|
|lunge|—|—|18 @ 10|—|—|
|rapid|—|—|16 @ 5,11|—|—|
|slam|—|—|—|50 @ 30|—|
|flight|—|—|—|—|14|
|takeoff|—|—|—|—|18|
|landing|—|—|—|—|22|
