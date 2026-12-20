# Project Hollow Ethereals

![Rest poses](shared/previews/lineup.png)
![Action poses](shared/previews/actions.png)

Left to right, the second row shows attack, charge, lunge, slam and flight. Each panel is framed independently. These offline renders use directional lighting and bloom.

## Parry animations

[Integration and timings](PARRY.md) · [Normal roster](shared/previews/parry.gif) · [Annaza](black_death/annaza/previews/parry.gif)

## Black Death · Annaza, The Death Judge

![Annaza](black_death/annaza/previews/phases.png)

[Boss import guide](black_death/annaza/) · [Combat timing](black_death/annaza/TIMING.md)
[Crimson Ascension preview](black_death/annaza/previews/ascension.mp4) · [Gameplay migration](black_death/annaza/MIGRATION.md)

## Nilak

![Nilak lineup](nilak/previews/lineup.png)

[Import and timing guide](nilak/README.md)

## Miasma

![Miasma lineup](miasma/previews/lineup.png)

[Watch the performance](miasma/previews/performance.mp4) · [Hear the mix](miasma/previews/miasma.mp3) · [Import and cue guide](miasma/README.md)

## Cacophony Soundscapes

![Cacophony lineup](cacophony/previews/lineup.png)

[Watch the synchronized performances](cacophony/previews/performance.mp4) · [Hear the sound mix](cacophony/previews/cacophony.mp3) · [Import, animation timings and dodge cues](cacophony/README.md)

## Inverto

![Inverto roster](inverto/previews/lineup.png)

[Import instructions, animation reels and visibility timing](inverto/README.md) · [Audio sampler](inverto/previews/inverto.mp3)

The table below covers Petra and Irradiant. Inverto dimensions and timing are in the linked guide and individual manifests. The renderer must honor hide_ticks to fully hide collapsed geometry.

## Petra audio

[Listen to the 20-second mix](shared/previews/petra.mp3) or [read the registration guide](shared/audio/README.md). Humanoid starts at 0 s, Quadruped at 3 s, Hunter at 6 s, Avian at 9 s and Heavy at 12 s. The final section layers a bellow, approaching charge contacts and a ground slam. The preview mix is excluded from runtime staging.

## Irradiant Phenomenon

![Petra and Irradiant Humanoid](shared/previews/phenomena.png)
![Irradiant lineup](shared/previews/irradiant.png)
![Radiance sequence](shared/previews/radiance.gif)

Each species retains the homologous Petra pivots and attack timing. The floating aureole follows the torso. The Hunter uses a suspended spear cluster instead of a circular crown. The Heavy retains its sprint and shoulder charge. Each rig adds a non-looping 36-tick radiance gesture with a dip at tick 12 and crest at tick 21. It has no gameplay effect. The constant ivory base, luminous seams and pulsing white-gold nucleus use the existing three draw passes. [Listen to the Irradiant mix](shared/previews/irradiant.mp3). It follows the Petra species order and ends with Radiance at 20 seconds. See the [v0.4 audio handoff](shared/audio/README.md) for the audio-only import and Forge example.

Rebuild from the library root with Python 3, NumPy, Pillow, SciPy and DejaVu Sans. Replace humanoid with the desired species. Rebuild the Petra inputs first if you change their skeletons or motion. Manual .bbmodel edits must be backed up before regeneration.

```sh
python3 shared/skeletons/irradiant.py humanoid
python3 shared/solar_preview.py humanoid
python3 shared/catalog.py
python3 shared/solar_reel.py
python3 shared/check_library.py
```

The catalog check stages 30 normal species and one boss into a temporary directory. The Java verifier accepts species folders from all six normal rosters and Annaza. Test armor overlap and the clearance of the new crowns and wings in game. Suggested body hitboxes exclude decorative extensions. The timing table below applies to both rosters except for the additional Irradiant radiance clip.

## Dimensions

Bind bounds include spikes, tails and outstretched wings. Suggested collision sizes cover the central mass and need playtesting. Units are blocks.

| Variant and rig | Width × height × depth | Suggested width × height |
|---|---|---|
| [petra_humanoid](petra/humanoid/manifest.json) | 2.33 × 2.55 × 1.30 | 0.95 × 2.35 |
| [petra_quadruped](petra/quadruped/manifest.json) | 1.30 × 1.85 × 3.70 | 1.25 × 1.4 |
| [petra_hunter](petra/hunter/manifest.json) | 2.21 × 2.90 × 1.71 | 0.84 × 2.45 |
| [petra_heavy](petra/heavy/manifest.json) | 5.35 × 4.15 × 2.43 | 2.2 × 3.55 |
| [petra_avian](petra/avian/manifest.json) | 4.34 × 1.25 × 2.41 | 0.65 × 0.95 |
| [irradiant_humanoid](irradiant/humanoid/manifest.json) | 2.05 × 2.92 × 1.11 | 0.95 × 2.35 |
| [irradiant_quadruped](irradiant/quadruped/manifest.json) | 1.49 × 2.08 × 3.73 | 1.25 × 1.4 |
| [irradiant_hunter](irradiant/hunter/manifest.json) | 2.10 × 3.18 × 2.85 | 0.84 × 2.45 |
| [irradiant_heavy](irradiant/heavy/manifest.json) | 5.10 × 5.24 × 2.16 | 2.2 × 3.55 |
| [irradiant_avian](irradiant/avian/manifest.json) | 4.48 × 1.77 × 2.73 | 0.65 × 0.95 |

## Library and import

[asset_index.json](asset_index.json) lists stable IDs and paths relative to this directory. Manifest file references are relative to the species folder. Petra, Irradiant, Inverto, Cacophony, Miasma and Nilak each contain five species. Black Death contains Annaza alone. Exclude entries with normal_roster set to false from normal enemy selection. Use lowercase snake case and variant_species IDs. For additions follow the Petra manifest structure and retain the runtime filenames. Include models, animations, textures, sounds and a README in each species directory. Nilak uses one shared roster preview. Refresh the index with shared/catalog.py after adding a manifest. This regenerates metadata for all six rosters from the source rigs.

From the primary repository root fetch the library without switching development branches. Review any local changes first. Use a fresh destination for staging.

```sh
mkdir /tmp/project-hollow-import
git fetch origin ethereal-asset-development
git archive FETCH_HEAD ethereal_assets | tar -x -C /tmp/project-hollow-import
```

From the same repository root run

```sh
python3 /tmp/project-hollow-import/ethereal_assets/shared/stage.py /tmp/petra-stage petra_humanoid
# Merge any existing sounds.json into the staged one first.
cp -R /tmp/petra-stage/src/main/. src/main/
```

Omit the species ID for all species, or supply multiple space-separated IDs. Review existing destinations before copying. The staging script uses Python 3 standard libraries. It includes the client renderer, five common visual resources per species, additional Annaza sidecars and effects and any catalogued OGG files and sound definitions. See the [audio guide](shared/audio/README.md) before merging resources. Never add the library itself as a resource root. Keep .bbmodel, Python generators, Verify.java, manifests, docs, GIFs and previews outside the JAR. After the usual ForgeGradle build inspect the packaged paths with jar tf on the reobfuscated JAR.

## Forge 1.12.2 client

Use Java 8, Forge's Gson and LWJGL 2. Load projecthollow.client.ethereal.EtherealMesh only on the client. Sound registration is a separate example. No gameplay systems are installed. Resolve the lowercase path using the manifest folder, e.g. the following in a client method declaring IOException, with Minecraft 1.12.2 MCP names.

```java
String root = "ethereal_assets/petra/humanoid/";
IResourceManager rm = Minecraft.getMinecraft().getResourceManager();
EtherealMesh mesh;
try (IResource model = rm.getResource(new ResourceLocation("projecthollow", root+"models/rig.json"));
     IResource motion = rm.getResource(new ResourceLocation("projecthollow", root+"animations/motion.json"));
     Reader r = new InputStreamReader(model.getInputStream(), StandardCharsets.UTF_8);
     Reader m = new InputStreamReader(motion.getInputStream(), StandardCharsets.UTF_8)) {
    mesh = new EtherealMesh(r,m);
}
ResourceLocation skin = new ResourceLocation("projecthollow",root+"textures/skin.png");
ResourceLocation light = new ResourceLocation("projecthollow",root+"textures/light.png");
ResourceLocation core = new ResourceLocation("projecthollow",root+"textures/core_emissive.png");
```

Cache per species and rebuild on resource reload. In a client Render subclass push the modelview at the interpolated foot position. Orient local −Z forward and +Y up. One unit equals one block. Skip vanilla pixel scaling. Supply elapsed clip ticks including partial ticks and local head angles in degrees. Use continuous ageTicks for the pulse even when changing clips.

```java
float[][] pose = mesh.sample(clipName, clipTicks, pitch, yaw);
TextureManager tm = Minecraft.getMinecraft().getTextureManager();
GlStateManager.color(1,1,1,1);
tm.bindTexture(skin);
mesh.draw(pose);
```

Save the prior lightmap coordinates, texture, color, lighting, alpha, blend and depth states. For the two overlay draws use fullbright, lighting off, depth writes off, LEQUAL, alpha testing off and additive blending. The mask background is transparent black. In a try/finally block use the following calls and restore all saved state and modelview in finally through the same state manager.

```java
GlStateManager.disableLighting();
GlStateManager.depthMask(false);
GlStateManager.depthFunc(GL11.GL_LEQUAL);
GlStateManager.disableAlpha();
GlStateManager.enableBlend();
GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,240f,240f);
tm.bindTexture(light);
mesh.drawBodyLight(pose);
tm.bindTexture(core);
GlStateManager.color(1,1,1,EtherealMesh.pulse(ageTicks));
mesh.drawCoreLight(pose);
```

The guarded socket follows torso → core. Only core → nucleus receives the dedicated 32-tick brightness cycle. Body emission skips nucleus. Use nearest filtering for the six 64-pixel atlas tiles. The preview includes synthetic bloom.

## Geometry and future targeting

All vertices and pivots are absolute bind coordinates. Bounds use XYZ extents, with the center halfway between the vertex minima and maxima. The core assembly includes guards. The suggested target covers only nucleus triangles. Its center may differ from the pivot. Transform all eight bind-box corners through nucleus, core, torso, pelvis and root, then through entity orientation and position. Each bone applies translation to pivot-relative space, rotations X then Y then Z, pivot restoration and key translation. Recompute enclosing world bounds if needed. No damage or targeting code is present.

## Editing and checks

Blockbench free projects use 16 units per block with embedded skins. Edit shared/skeletons/build.py and shared/animations/motion.py for reproducible changes. Back up manual editor changes before regenerating. There is no automatic Blockbench round trip. From ethereal_assets with Python 3, NumPy, Pillow and SciPy run

```sh
python3 shared/skeletons/build.py hunter
python3 shared/animations/motion.py hunter
python3 shared/catalog.py
python3 shared/preview.py
python3 shared/action.py
```

Compile shared/runtime/*.java with Java 8, Gson and LWJGL 2 on the classpath. Run projecthollow.client.ethereal.Verify with petra/* as arguments. Offline tests cover pose sampling and hierarchy. Forge, live frame rate and Blockbench import remain unverified. Profile immediate mode before crowd use. Provide clip blending in the host. Rigid limbs may slide or intersect. Spawn begins underground and flight adds vertical displacement.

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
|charge|—|24 @ 14|—|14|—|
|sprint|—|—|—|18|—|
|walk_to_sprint|—|—|—|24|—|
|sprint_stop|—|—|—|24|—|
|sprint_to_charge|—|—|—|16|—|
|charge_to_sprint|—|—|—|16|—|
|lunge|—|—|18 @ 10|—|—|
|rapid|—|—|16 @ 5,11|—|—|
|slam|—|—|—|50 @ 30|—|
|flight|—|—|—|—|14|
|takeoff|—|—|—|—|18|
|landing|—|—|—|—|22|

Heavy sprint and charge loop. See the [Heavy movement guide](petra/heavy/animations/LOCOMOTION.md) for transition rules, speeds and foot contacts.
