# Ashjaw tribe · dungeon encounter assets
Use the [native GeckoLib roster](native/README.md) for Minecraft. The earlier Blender and GLB studies below remain available for reference.

![Roster under simulated skylight](tribe.png)

[Movement and attacks](motions.mp4) · [Export statistics](index.json) · [Fighter studio](fighter/view0.png) · [Sky](fighter/sky.png) · [Torch](fighter/torch.png)

Dungeon-exclusive art benchmark. Square profiles, narrow amber eyes, protruding lower canines, blunt fists and uneven leather strips give each character a common lineage. The Fighter's battered shield and iron cap distinguish it from the Scout's ochre headband, Archer's quiver, Assassin's purple cowl, Shaman's bone headdress and Chieftain's horns. Gallery cameras normalize character size. The Chieftain is the introductory boss for both D and E+ gates.

| Role | Rank | Triangles | Bones | Clips | Special cues in local ticks |
|---|---|---:|---:|---:|---|
| [Scout](scout/) | F | 1232 | 23 | 10 | Stab 6, disengage step 6 |
| [Fighter](fighter/) | F+ | 1488 | 23 | 11 | Sword 10, block 4–10, combo 8 and 16 |
| [Archer](archer/) | F+ | 1364 | 23 | 10 | Aim 7, draw 15, release 19, reposition 7 |
| [Assassin](assassin/) | E | 1340 | 24 | 11 | Dash 6, stab 9, flurry 6/11/16, evade 5 |
| [Shaman](shaman/) | E+ | 1328 | 23 | 10 | Projectile 20, ward 22 |
| [Chieftain](chieftain/) | D–E+ | 1504 | 23 | 11 | Ground slam 22, cleave 15/29, rally 17 |

## Review

Each folder holds master.blend, model.glb, hide.png, combat.json, three studio angles (view0/1/2), sky and torch comparisons and a reel. The reels show idle, walk, run and each role action at 10 fps sampled from 20 Hz clips. Views are external Cycles renders. Studio shots use area lights. Light studies use Minecraft-style two-direction diffuse shading with 0.4 ambient, 0.6 diffuse, nearest sampling and unlit eyes. Torch uses an estimated warm tint. The reels recalculate light from moving normals. These do not reproduce the game lightmap or prove Forge playback.

Fighter first pass 2950 triangles, feral revision 3464, square revision 1488. The compact head and brow retain a visible eye slit in shadow. Squaring the jaw initially buried the teeth, so the canines now extend ahead of the lip. The shield carries through the forearm swing. The Archer has an animated nock tracking the pulling hand during draw. The Chieftain’s axe lower edge reaches the floor at frame 214 (attack tick 22). Plate, skirt and weapon overlap in extreme poses remains possible. This is an FK rig with blended joint loops and overlapping articulated sections, not a single watertight skin. Foot placement on slopes, hit fairness and crowd performance need in-game testing.

## Codex 1 · Java 8 / Forge 1.12.2

The [GeckoLib integration](https://github.com/MrSegsRial/Project-Hollows/blob/ccad362f4076c5ba55b7210afd66ee2d4732ffa1/GECKOLIB.md) targets GeckoLib 3.0.31, Bedrock geometry 1.12.0, animation 1.8.0 and box UVs. Even these squared forms include skewed profiles, per-corner UVs and blended joints. A native port would require rebuilding them as rigid cubes and baking parent-relative rotations. Do not rename GLB to geo.json. The existing triangle-tile Ethereal renderer also cannot read these files directly.

Use a custom skinned mesh adapter for the supplied exports. Stage only model.glb and combat.json per role under assets/projecthollow/dungeon/goblins/ROLE/. The PNG is already embedded in the GLB. Load client geometry separately from common timing data. Do not include authoring files, preview art or scripts in the JAR.

1. Read glTF 2 binary with little-endian JSON and BIN chunks. Use primitive indices, POSITION, NORMAL, TEXCOORD_0, JOINTS_0 and WEIGHTS_0. Respect accessor offsets, strides and component types. Skin with inverse mesh world × posed joint world × inverse bind. Blend up to four influences, renormalize normals, preserve hard edges. Use sRGB base color with nearest filtering. Hide material is matte (roughness .71), hammered metal .34 and metallic .65, flame uses the same atlas with emission strength 1.64. Optional second full-bright pass for flame. Keep binding and draw state client-only.
2. One unit equals one block. Scale is baked into the model and pivots. Blender +Z up, facing −Y converts to GLB +Y up, facing +Z. Rotate around Y by 180° for local −Z. Apply once to mesh and sockets together. The common rig branches at pelvis into legs and body. Head carries jaw and articulated ears. Each upper arm carries elbow, hand and weapon socket. Use names, never hardcoded indices. The suffix r is positive Blender X in the bind pose.
3. Split the single sampled animation using combat.json. Frame one is time .05 s. Evaluate (first + localAge) / 20 seconds with inclusive endpoints. Loop modulo ticks, clamp one-shots. Use local parent translation, quaternion interpolation and scale. Keep clip age authoritative even while blending. Never interpolate over a clip boundary. All roles include idle, walk, run, combat, attack, stagger, heavy_stagger, death and spawn. Local displacement is a pose offset. The host owns world travel, dash length and navigation.
4. Physical arrays mark contact instants. Telegraph is the initial anticipation interval and recovery spans settling to exit. After a combo hit warn again from the next tick through two ticks before the next contact. Emit zero once, then markers in (previous,current]. Do not double count a ground event and physical contact. Guard, step and rally events are presentation anchors. Determine damage and defense server-side.
5. Sample socket_weapon_r/l for grips, socket_core for torso effects, tip_r for primary edge or focus, tip_l for second dagger. Archer socket_string carries the nock. Draw a host arrow from nock toward left grip during aim and detach on release using the locked target direction. Shaman support and projectile visuals originate at the staff tip. Chieftain ground effects should project the edge to terrain. Projectile entities, spells, damage, dungeon generation, navigation and sounds are outside this asset set.

## Resource estimates and rebuild

Three primitive groups per model. index.json records exact exported vertex and triangle counts, GLB bytes and estimated geometry bytes (48 bytes per packed vertex plus 16-bit indices). Geometry costs about 123–150 KiB per mesh excluding animation and driver overhead. Each unique 512² RGBA8 base texture costs 1 MiB without mipmaps. Share meshes and textures per species, keep pose palettes per instance. Triangle savings do not imply measured FPS gains.

Use Blender 4.3.2, system Python 3 with Pillow and NumPy, and FFmpeg. From this directory run bash make.sh fighter, inspect the three views and lighting, then repeat with other lowercase IDs. forge.py creates the rig and body, kits.py and feral.py add equipment and shape edits, paint.py builds mottled hide, oxide, cloth and scratch layers on smart-unwrapped UV islands. rig.py and moves.py key the action and export. Rebuilds overwrite outputs. For manual edits save a copy of master.blend and export mesh and armature together as GLB with Scene animation and per-frame sampling. Preserve clip ranges or update combat.json. Run bash preview.sh fighter scout archer assassin shaman chieftain then python check.py and python gallery.py. inspect_pose.py can be run against a master with Blender -b and -P. batch.sh is a maintainer convenience that also commits and pushes individual builds.
