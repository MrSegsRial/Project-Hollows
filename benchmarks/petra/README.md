# Petra Humanoid · Reforged

![Same camera and light, triangle counts](comparison.png)

[Editable Blender 4.3.2 master](Petra.blend) · [Two full rotations](turntables.mp4) · [Pose test](movement.mp4) · [Pose gallery](poses.png)

The redesign concentrates the largest facets at the shoulders and wrists. Unequal crystal clusters leave the mask readable between them. A narrow articulated waist separates the chest from the hip guards. The forearm spurs sweep away from the fingers. The stepped core housing surrounds a rotating violet seed with a cyan slit. The violet ridges trace the ribs and the paired shin vents repeat the shape of the eyes.

The comparison uses the production Petra bind geometry, triangle tile UVs and glow masks reconstructed in Blender, then two new meshes in their first idle frame. Same camera, scale and studio lights. Original emissive response is approximate. All renders are offline Cycles studies. The smaller movies use fewer samples and have some visible grain. The turntable shows Obsidian left, Reserve right.

## Editing

Petra.blend contains both weighted meshes on the same 45-bone FK armature. Toggle both viewport and camera visibility on Obsidian and Reserve to switch. Select Petra in Pose Mode. Enable In Front for easier selection. Rings mark body pivots and kites mark digits and attachments. Body, hand, shell and leg collections support isolation. Plates use single weights. Soft transitions use up to two weights at hips, spine, neck and limb joints. Shoulder shells can rotate separately on the clavicles. The feet stay planted in these upper-body tests. No IK solve, corrective shapes or locomotion suite is included.

| Frames at 20 fps | Study |
|---|---|
| 1–41 | Breath and core turn, matching endpoints |
| 41–61 | Windup 48, reaching rake 52, follow-through 56 |
| 61–81 | Knockback 65, catch 71, settle 81 |

Use the shared boundary once. The GLBs contain one sampled sequence from 0.05 to 4.05 seconds. Subtract the first sample time when splitting. These are visual poses without attack authority.

## Geometry and materials

| Mesh | Height | Authoring vertices | GLB vertices | Triangles | Two-weight exported vertices |
|---|---:|---:|---:|---:|---:|
| [Obsidian](Obsidian.glb) | 2.532 | 4,984 | 17,600 | 9,500 | 1,410 |
| [Reserve](Reserve.glb) | 2.529 | 2,132 | 7,248 | 3,796 | 705 |

One Blender unit per block. Width including forearm spurs is about 2.08 blocks. Keep decorative reach separate from collision. Reserve reduces radial sections and the longitudinal crystal profiles. Use one mesh at a time and retain animation state across LOD changes. Both share names and bind transforms. Independent angle-based UV islands packed in 0–1 with margin .002. Each mesh has its own layout. Materials are solid Principled factors with geometric facets and luminous insets. There are no painted bitmap maps or normal maps in this benchmark.

| Surface | Linear RGB | Roughness | Metallic | Emission multiplier |
|---|---|---:|---:|---:|
| Sinew | .012 .006 .025 | .55 | .12 | 0 |
| Onyx | .024 .021 .049 | .29 | .56 | 0 |
| Slate | .085 .072 .138 | .31 | .69 | 0 |
| Amethyst | .26 .016 .52 | .21 | .44 | 0 |
| Flux | .34 .002 1 | .24 | .15 | 1.8 |
| Ion | .036 .85 1 | .25 | .18 | 4 |
| Pearl | .33 .31 .46 | .28 | .55 | 0 |

## Codex 1 integration

Compared against [the GeckoLib branch](https://github.com/MrSegsRial/Project-Hollows/blob/ccad362f4076c5ba55b7210afd66ee2d4732ffa1/GECKOLIB.md) and its hollow/EtherealMesh.java. Neither existing reader consumes the supplied GLBs.

* Native GeckoLib 3.0.31 path. Build a separate rigid cube approximation in Blockbench using Prism's geometry 1.12.0, animation 1.8.0 and box UVs on a power-of-two PNG at 16 units per block. Reconstruct pivot hierarchy and rebake rotations. Replace flexible joints with overlapping cuffs. Expect losses at the fingers, mask, ring, oblique blades and torso. Test a single arm before committing. Account for two blend ticks on one-shots. The verified branch contract provides no weighted Blender triangle import.
* Recommended fidelity path. Offline convert GLB 2.0 to a versioned binary alongside the existing loader. Preserve each primitive's indexed positions, normals, UV0, joint indices, weights, inverse binds and material ID. GLB is Y-up and faces +Z. Rotate 180 degrees around Y to reach local −Z, applying the same basis to joints and sockets. Validate handedness with the attacking .R hand. Evaluate parent-first local TRS, normalize interpolated quaternions and skin with inverse mesh world × joint world × inverse bind. Transform normals without translation and normalize. Retain authored normals and UVs instead of generating per-triangle tile coordinates. Start with CPU skinning into a reusable dynamic buffer. Test GL2 uniform capacity before considering GPU palettes.
* Use GeckoLib controllers only through an explicit adapter if required. Map root, thorax, mask and the selected socket_weapon.R, socket_core and socket_element.R to Prism semantics. The element socket is on the forearm blade. Preserve both sides internally. Carry attachments through the evaluated pose and emit visuals after buffer flush. Do not apply both GLB and GeckoLib animation transforms. Keep hitboxes, movement and timing server-side.
* Cost estimate per visible actor. Seven primitive batches plus up to two additive draws. About 19,010 or 7,953 nonzero weight contributions per frame for positions, plus normal work. At 48 packed bytes per vertex and 16-bit indices the geometry budgets are approximately 881 or 362 KiB before animation and driver overhead. CPU streaming positions and normals at 60 fps costs about 25 or 10 MiB/s per actor. No measured game performance. Compare one and ten actors at equal screen coverage, check clipping in tight turns, socket drift, first-load cost, frame-time percentiles and LOD popping. Preserve the production path until those tests pass.

## Rebuild

From this directory run Blender in background factory mode with forge.py, then open Petra.blend in background with controls.py. Run baseline.py and spin.py against that file. The latter writes 48 PNGs per tier to /tmp/highNNN.png and /tmp/lowNNN.png. Stack them with FFmpeg at 12 fps. Render the master frames 1–81 at 20 fps for the movement study. Run bash sheet.sh for captions and python verify.py with NumPy for the exported GLBs. Rebuilding replaces benchmark outputs. The original production assets are read only.
