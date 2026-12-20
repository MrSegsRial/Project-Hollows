# Hollowborn procedural effects • Codex 1 handoff

[Combat reel](showcase.mp4) · [Selected frames](contact.jpg) · [Visual cues](legion_fx.json)

## Client install

1. Bring the existing crimson-vfx-foundation AdditivePass and VfxProgram into the client build if absent. Copy LegionFx.java and LegionPass.java into src/main/java/hollow/client/vfx. Merge assets/ into src/main/resources/assets/. Place legion_fx.json at assets/projecthollow/vfx/legion_fx.json. No effect images, texture units, postprocess, new packet or external animation library are needed. Never ship the probe or preview tools.
2. Construct one VfxProgram("legion") on the client, register once as a resource reload listener like VfxProbe and close on teardown. Use a separate reload listener for the cue map. Read UTF-8 via Minecraft's resource manager. Atomically replace a validated map and retain the last good copy on parse errors. Example Java 8 bindings follow.

```java
Type type = new TypeToken<Map<String, LegionFx.Cue[]>>() {}.getType();
Map<String, LegionFx.Cue[]> bank = new Gson().fromJson(reader, type);
// One reusable instance on the client render thread
LegionPass pass = new LegionPass();
// During the world pass, after sampling each visible actor
LegionFx.Cue[] score = bank.get(speciesId + "/" + actionKey);
pass.draw(program, shadersEnabled, quality.ordinal(), score,
          localTick, pose, camera);
```

3. Use a dedicated undead queue in RenderWorldLastEvent with depth testing already enabled, after opaque geometry, outside any glBegin or entity matrix. The view must expect camera-relative vertices. Supply interpolated render origin in world blocks as camera. Do not translate twice. Never install via JudgeVfx or replace the Judge layer. Cull distant actors. Catch RuntimeException per actor outside draw, log once, disable that layer until reload. AdditivePass handles state rollback, existing active shader skips and fixed fallback. No GL calls during pose sampling. No server-side references to LWJGL.
4. Use synchronized action age plus partial ticks. A cue is active on [start,end). Keep visual time frozen when paused. Use the existing two-tick transition in the pose sampler only. Do not subtract it from cue time. Match exact lowercase IDs and clip keys from the parent index and sidecars. Keep actor UUID, sequence and dimension in cache keys. Drop on interruption, rewind, teleport, unload and sequence changes. This drawing code is stateless and cannot award hits, release spells or trigger sounds.

## Required LegionFx.Pose bridge

All returns are absolute double precision world blocks. Use GeckoLib final bone transformations including entity yaw, root scale and translation exactly once. Socket bones are empty. Transform each bind pivot from the parent JSON through its sampled chain using the same conventions as the entity renderer (sixteenths per block). Verify the grip and tip visually before enabling emission.

- at(name,tick) must support fractional samples. Record socket_weapon, socket_edge and all cue nodes every half tick. Interpolate adjacent samples for the four-tick trailing window, including actual entity motion. For lock >= 0 cache the world position at that exact action tick until sequence end, including during recovery. A rolling buffer covering the full clip also works. On missed history reconstruct from animation plus recorded entity transforms or skip affected cues. Never bridge discontinuities. Do not query only the current tip for the entire ribbon.
- ground(point) returns a surface below the supplied point. Use a cached downward collision query restricted to loaded terrain. The pass projects the center onto a local horizontal plane. On cliffs suppress rings or extend the ring sampler with cached per-station heights. 
- target(tick) returns the confirmed ground designation, stable from cast through release. Return null if unknown. projectile(tick) returns the matching live visual projectile or null. Lance covers the release sequence only. For longer travel continue drawing the gem with a projectile-owned clock after the clip ends. Only the gameplay host can decide persistent barrier or field lifetime.
- For disabled effects bypass the call. LOW/HIGH/ULTRA map explicitly to 0/1/2. The sample ordinal assumes that order. Shader pair legion.vert/frag uses GLSL 1.20 compatibility built-ins gl_Vertex (camera-relative blocks), gl_Color (straight RGBA), MVP and one float ticks (fractional action ticks). The optional ripple uses camera-relative coordinates. Fixed mode keeps mesh motion and color gradients. Blend SRC_ALPHA, ONE, depth writes off. No bloom or dynamic lighting is assumed.

## Art and tuning

Gravekeeper burial throws acid-green splinters and a rising grave-earth rim. Executioner uses hot iron trails and a foot pulse. Commander blocks with a ribbed shield and emits turquoise contact shards. Marrow winds a double helix into a staff crystal before lance, ribbed barrier, blight spikes, rising summon shards or repel. Warden wraps the charge in rotating coils and breaks the floor with two amber waves. King ignites the rune, bursts through the crown and carries spectral blade facets through phase-specific attacks. Shared parry and counter keep a gold guard in both phases.

Radius uses blocks except trail where it is a fraction of weapon length. Lock -1 follows the live pose. RGB is packed 0xRRGGBB. Edit score.py and regenerate to retime without editing combat data. Newly added cues should stay below 4096 vertices per actor. The reference arithmetic allocates temporary vectors. Profile before scaling to crowds.

## Evidence and reproduction

33 action keys and 155 visual cues. Probe exercised all keys at half-tick intervals over 90 ticks on each tier with synthetic sockets, checking finite coordinates, alpha range and complete triangles. Peak emitted triangles per sampled action were 208/400/656. No frame-time benchmark. Java 8 language-level compile passed. LegionPass compiled separately against LWJGL 2.9.3 and the foundation AdditivePass with OpenGlHelper and VfxProgram API stand-ins. GLSL linked on Mesa 4.5 compatibility. No Forge launch, live client or shader-pack verification.

From this directory run python score.py, export ECJ and GSON as absolute jar paths, then bash probe.sh, python demo.py and python sheet.py. The external reel uses actual HIGH Java triangle output, skeletal poses and a software additive depth test, without the optional shader. The target, projectile travel and flat floor are simulated. Shorter panels repeat independently. Requires the sibling Ashjaw preview module in this repository, Python with Pillow/NumPy/SciPy, GCC, FFmpeg and DejaVu Sans.

Before release check a moving actor against terrain, two simultaneous bosses, missed frames, phase change, reload, fixed mode and an active external shader. Verify state restoration and that action events still occur exactly once with VFX off.
