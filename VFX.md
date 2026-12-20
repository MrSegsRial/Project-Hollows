# Legion effects in 0.0.8

LegionRender uses the action clock and baked trajectories to evaluate legion_fx.json. LegionPass batches triangles in a reusable 4,096-vertex buffer. AdditivePass uses GLSL 1.20 when available and fixed-function geometry when shaders are disabled. A foreign shader already bound can cause the additive pass to skip. [Measured geometry](TESTS.md) · [Graphics](INSTALL.md#graphics)

# Crimson Ascension effects in 0.0.7

[Client setup and fallback](INSTALL.md#graphics) · [Flow implementation and measurements](UNIFIED.md)

JudgeRender installs the Flow layer automatically. No command is needed. LOW, HIGH and ULTRA cap subdivisions at 16, 48 and 96 respectively. Only successfully rendered replacement trails suppress corresponding legacy effects. The diagnostic command and probe shaders were removed for release.

---

# Historical rendering foundation notes

The following notes describe the earlier development branch. Its diagnostic commands require the old checkout.

# Crimson Ascension rendering handoff

This branch starts at Death Judge 745fc75. It adds a client diagnostic and an empty optional integration point. All authored assets, sprite effects, attacks, parry contracts, damage and packets are unchanged. The existing downloads are the earlier gameplay release. Build this branch with Java 8 and the existing Gradle wrapper.

## Reproduce the diagnostic

In a loaded world, look into clear space in first person. Run `/phvfx on`. An additive, gently deforming strip and small triangular sparks appear three blocks ahead at a fixed world position. The action bar and log show SHADER, FIXED or SKIPPED. Move around it to check depth. Run `/phvfx fixed` to bypass compilation, F3+T to reload resources, then `/phvfx on` again. Run `/phvfx off` to release it. World unload also resets it. No server permission or packet is involved.

In config/projecthollow.cfg, vfxQuality selects LOW (16 segments and 4 sparks), HIGH (48 and 12, default) or ULTRA (96 and 24). vfxSegments and vfxParticles cap those counts. Zero sparks disables them. These limits currently apply only to the probe. Existing atmosphere particles keep their own settings. vfxShaders disables custom program binding when false. Advanced lighting and post-processing have no implementation or user settings yet.

## Architecture audit

* HollowRenderer is the client proxy and registers entity renderers and the diagnostic. RenderWorldLastEvent already handles skies, sphere shells, fissures, crystals and contamination. Atmosphere adjusts fog and emits vanilla particles. DodgeClient owns screen feedback. These remain separate from the new pass.
* EtherealRender blends ordinary species poses. JudgeRender samples EtherealMesh separately per phase and renders the skin, additive body/core maps, authored sprites, blade strips and attack warnings. Existing code uses LWJGL 2 compatibility GL, matrix/attribute stacks and explicit lightmap restoration. No new rendering dependencies.
* HighEthereal synchronizes action, phase and local tick. Annaza can temporarily substitute a bind pose without restarting an attack. JudgeRig loads motion, trajectories and combat data from the classpath. F3+T refreshes the new shaders through Minecraft resources. Rebuild and restart for existing classpath animation assets.
* Forge HollowConfig holds the client preferences. VFX classes live under hollow.client.vfx. Keep them out of common entity initializers and server handlers.

## Integration contract for Codex 2

1. Supply paired GLSL 1.20 resources in `assets/projecthollow/shaders/<name>.vert` and `.frag`, plus the desired coordinate space, uniforms, quality bounds, fallbacks and any textures. The probe shader is disposable test content. VfxProgram(name) resolves the pair through the resource manager. Create one instance per pair on the client, register it once with IReloadableResourceManager as in VfxProbe.install, and close on teardown. Compilation is lazy. Errors log the path and driver message once per reload cycle. Uniform locations are cached until close. Set scalar, integer or vector uniforms before emitting vertices.
2. Supply visual marker names and intervals keyed to the revised clip IDs, including which clock each uses. Keep visual markers separate from gameplay metadata. Install one client layer via `JudgeVfx.install(program, layer)`. With no layer there is no new Annaza draw. Remove with `JudgeVfx.install(null,null)` and close the owned program. A null active program means fixed-function geometry or leave the original effect intact.
3. The layer runs in model space after the emissive core, before sprites and warning rings. Frame.socket transforms a rig-space rest point through the sampled bone chain. Frame.blades returns the current pose's optional read-only track indexed by half-tick, side (left 0, right 1), point (base, middle, tip), component. Clamp to the supplied track length. DynamicStrip.draw emits two vertices per station including both endpoints. Keep GL state changes outside its callback.
4. For continuous ignition, ribbons and recovery use pose and poseTime, which follow visual overrides and respect frozen interpolation. For physical strikes, iterate frame.clip.strikes and check frame.crossed(hit.impact) against the underlying action. Use the same crossing test for authored projectile release or ground impact markers. Use frame.second for the displayed phase. Never trigger server damage, sounds already emitted by combat, or projectile spawning from rendering.
5. The cursor suppresses repeated renders of one local tick and covers intervening ticks within the same action. First observation, clip changes and rewinds consider only the current tick. Hidden or culled actors do not render. This is a visual aid, with no guarantee of delivery across invisibility, action changes or multiple render passes. Keep per-frame drawing independent of one-shot marker handling.
6. Only after a successful replacement draw may a future layer call frame.replace with the exact active JudgeRig.Fx instance from the displayed pose. This suppresses that one sprite for that frame. No production layer is installed. Retain supporting textures, emissive maps, secondary particles and fallback sprites.

## Compatibility and limits

AdditivePass uses a depth-tested scene's existing depth test, disables depth writes, selects smooth shading and additive blending, and temporarily disables lighting, alpha test, culling and 2D texturing on the default and lightmap units. It restores its attribute groups, model-view stack, matrix mode, active texture and program in finally. Use only raw compatibility GL inside the scope. Avoid GlStateManager cache mutations, unbalanced glBegin, other matrix stacks, framebuffer changes, viewport changes and texture rebinding. The current pass is untextured. Add a scoped sampler/binding policy when the actual texture requirements arrive.

GL 2.1 is the conservative shader gate. Missing resources, compile/link errors or an explicit disable use fixed shading on compatible contexts. A nonzero current program skips the whole new pass, as do ambiguous ARB-only shader contexts or missing multitexture. Existing sprites remain eligible. OptiFine is optional. No internal APIs are called. A zero program cannot prove that a pack is inactive. Shadow, reflection and deferred passes can reuse render callbacks, write multiple buffers, or process additive emission and fog differently. Disable the custom shader or leave the optional layer uninstalled if artifacts occur. Emission is additive color, with no guaranteed bloom or world illumination. Test actual packs, integrated GPUs and multipass behavior before enabling production effects.

## Validation on the foundation branch

Java 8 and Forge 14.23.5.2860 clean build and reobfuscation passed with 33 tests, including cursor repeats, skipped frames, rewinds and transitions. The built JAR started on a dedicated server and answered /hollow profile.

A temporary automated controller launched Minecraft 1.12.2 on a software-rendered virtual display. [GLSL capture](docs/vfx/shader.png) · [Fixed capture](docs/vfx/fixed.png) · [Log excerpts](docs/vfx/checks.txt)

Both paths drew the animated ring. The initial fixed pass inherited flat shading. The final run confirmed a continuous gradient after scoping smooth shading. A deliberately invalid fragment shader in the test copy logged the driver error and selected FIXED. A resource refresh followed by reactivation linked the good pair again. Separate before/after calls checked current program, texture unit, matrix mode, blend enable, depth write mask, 2D texturing, culling, lighting and shade model. Those values matched. This is a subset of GL state. The temporary controller and invalid resource are absent from the distribution. The development Gradle daemon reported a disconnect after Minecraft stopped. The clean build completed separately.

Unverified cases include OptiFine, active packs, unsupported hardware, real GPU performance and a production layer with the revised animations. Next, obtain the new clip IDs, marker units, socket conventions, shader inputs and geometry specs. Validate one effect and its fallback before extending the pass.

## Failure isolation

A skipped pass leaves the animation cursor untouched. If a layer throws a RuntimeException, the pass unwinds, its replacement requests are discarded, and the optional layer is disabled until explicitly installed again. Its owner still handles program cleanup. Pixels already drawn cannot be rolled back. Keep glBegin and glEnd balanced by using DynamicStrip.draw.

The [isolated client harness](verification/vfx/README.md) passed [ten additional checks](docs/vfx/recovery.txt) with an unspawned Annaza. They exercise mismatched shader linking, nested program rejection, marker delivery, selective replacement, an exception during triangle emission and a subsequent shader draw. The snapshot includes model-view contents, current color, blend factors and stack depths. A nested program approximates one conflict with external renderers. Actual OptiFine and shader packs remain untested.
