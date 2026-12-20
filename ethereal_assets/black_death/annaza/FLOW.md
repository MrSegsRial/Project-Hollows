# Flow · Annaza client handoff

Target [crimson-vfx-foundation 11b191e](https://github.com/MrSegsRial/Project-Hollows/blob/11b191e9b37e2588b576caf517f9476aeade10e4/VFX.md). Read alongside [combat migration](MIGRATION.md). Flow supersedes the earlier primary flame instructions. Keep the old assets for secondary effects and recovery. No gameplay hooks or foundation files are changed here.

[Burning Judgement](previews/ignition.mp4) · [Twin Crimson, Dominion and Verdict](previews/encounter.mp4) · [Close view](previews/ignition1.jpg) · [Daylight](previews/ignition2.jpg)

## Install in the existing client

1. Stage black_death_annaza following README. Also copy the staged assets/projecthollow/shaders directory. The two files flow.vert and flow.frag must be resource-manager visible. The boss folder contains [materials](effects/flow/materials.json), source mirrors and optional post shaders. Use the complete matching animation sidecars. The foundation snapshot alone has older actions.
2. Port [flow.py](source/flow.py) as the station generator for a single JudgeVfx.Layer. Python and ModernGL are offline tools only. Register one VfxProgram("flow") as a reload listener using VfxProbe.install as precedent. Install via JudgeVfx.install(program, layer). On teardown uninstall with null,null then close the owned program. Keep the existing AdditivePass, state protection, reload path and quality config. No separate renderer, texture binding, additional packets or server effects.
3. In draw(frame,active), use the posed model coordinate system, +Y up and −Z forward, units in blocks. Each yielded array is one triangle strip. Row i holds two vertices in emission order. Pass row count minus one to DynamicStrip.draw. Precompute rows before glBegin. The callback reads the pair at Math.round(fraction * segments), calls glColor4f then glVertex3d for each point. Avoid allocations and state changes in the callback.
4. The shader consumes gl_Vertex, gl_Color and the compatibility model-view-projection matrix. Color carries heat, flex, noise seed and opacity clamped to 0–1. The material layers table is a tuning guide. The exact per-vertex channels are in strip calls. Set active.scalar("clock",frame.poseTime), scalar("gain",1), scalar("erosion",0), integer("quality",0/1/2) before drawing. Clock is fractional local ticks, 20 per nominal second. Gain multiplies RGB. Erosion subtracts from heat, optionally ramp 0 to 1.4 over a detached surface’s last two ticks. Shader emits straight RGB for SRC_ALPHA, ONE. No textures. Keep depth testing and warning order intact.
5. If active is null, draw reduced CPU-deformed strips with literal color. Use deep red (.39,.002,.025) below heat .3, scarlet (1,.025,.045) at .55, orange (1,.31,.045) at .8 and ivory (1,.93,.7) at 1. Interpolate linearly, retain alpha. Never send packed channels as fixed RGB. Leave sprites eligible if there is no suitable replacement. After successful drawing call frame.replace only on each exact active Fx from JudgeRig.clips.get(frame.pose).effects replaced this frame, e.g. trail for its matching sword, cross for a rendered cross, sweep for a drawn ring. Keep unrelated smoke, warnings and sparks. Disable the older primary flipbook emitters only for successful corresponding procedural draws. A skipped pass leaves everything eligible. Let exceptions reach the foundation isolation boundary. Drain per-actor history on removal or reload.

## Motion and presentation

The reference takes clip ID, fractional age, quality index and optional displayed phase. Use frame.second for shared actions. Never advance on wall time. Read frame.blades() as immutable [half tick][L=0/R=1][base/middle/tip][xyz]. Clamp and interpolate adjacent samples. For the live leading edge favor frame.socket with swordL or swordR and the absolute bind point from combat.weapons pivot plus blade_local offset. The track already includes the wrist. Do not rotate twice.

The curve through a,b,c is a + (c−a)u + 4u(1−u)(b−(a+c)/2). Build radial ridges around this curve and loft them into height-varying tongues. Their backward drag uses the last half tick’s displacement divided by .34 plus its magnitude. Four-tick history at peak and three otherwise gives a tapered wake after a stop. Keep shared strip boundaries identical. For continuous world history Codex 1 should expose interpolated actor origin and yaw at each pose sample or provide an equivalent client transform cache. Convert prior samples through inverse current transform times historical transform. The supplied reference demonstrates local blade motion. Never bridge hidden frames, reanchors, clip resets, rewinds or teleports.

Use pose and poseTime for all continuous edge effects. Use frame.action, frame.clip.strikes and frame.crossed for one-shot contacts. During binds use override history and sparks only on the bound hand. Suppress that parent flash and keep subsequent parent warnings. Key visual caches by frame.id, action instance and hand. Repeated draws sample existing state. Cull and release expired effects even if a marker was missed. Never replay damage or audio. Preserve legacy death ash and turn off continuous ignition on death.

| Clip | Local visual schedule |
|---|---|
| burning_judgement | Interpolate the envelope at 0,2,3,6,10. Burst on both midpoints at 3. Sustain from 6 into second-phase idle. No blade contact. |
| twin_crimson | Coordinated ignition 6, separate wakes on the backstep and lunge, blade flash 18, braided mass at 19. The X has two independent diagonals with helical offsets. |
| hellfire_dominion | Ignite 7. Ground contact 15, retain fractures 16. Mark safe footprints at 16/21/26. Jets rise at 28/33/38 for 14 ticks each. Project onto validated ground. Wave at 38 grows to ten blocks over ten ticks. Preserve gaps and keep indicators above emission. |
| final_verdict | Peaks .69/.76/.86/.96/1.04/1.18/1.25/1.54 at 12/18/24/30/36/46/67/86. Hold silence and hide 54–59, clear history. Reignite 75. Finisher wave 86–94 and denser cross at 87. The 1.32 multiplier changes visual thickness only. |
| Other clips | Read each blade’s style and impact from combat.json. Sample power at offsets −6,−2,0,+1,+5 with weights 0,.54,1,.92,0. Use max across overlaps. Crescent follows release hand and roll. Use the same expanding wave on Death’s Embrace. Keep existing Ashen pose echoes and Execution smoke. |

The exact visual event lists remain in combat.clips[id].vfx, projectiles, pillars and waves. Port projectile, pillar, wave and burst from the reference. For production detach at the release transform. Replace local straight-line preview travel with the authoritative projectile pose, range and termination. The foundation needs a read-only projectile transform and lifetime feed plus world anchors for detached ground effects. If unavailable keep host visuals for those events. The render cursor cannot guarantee delivery after culling. Use existing world effects for smoke, dark shards and secondary embers. TRUE dark occlusion needs a separate alpha pass outside AdditivePass.

## Presets and cost

| Quality | Stations as segments / flanks / history rows | Sparks per blade | Noise evaluations | Ignition 4 | Twin 20 | Dominion 39 | Verdict 88 |
|---|---|---:|---:|---:|---:|---:|---:|
| Low | 16 / 2 / 6 | 4 | 1 | 712 | 1528 | 6588 | 1724 |
| High | 48 / 4 / 12 | 12 | 5 | 4016 | 8168 | 33026 | 8894 |
| Ultra | 96 / 6 / 20 | 24 | 6 | 12608 | 25120 | 98920 | 26664 |

Last four columns count submitted vertices at representative ages, without indexing. Each noise evaluation uses eight scalar hashes. Each active jet site gets 2/4/6 initial spark wedges. Suggested global secondary budgets per actor are 32/96/192 with priority for confirmed impacts. Respect zero particles. The diagnostic caps apply to the probe today. If extended to production, cap secondary sparks first and keep paired edge sampling intact. Pool arrays and cull whole off-camera sites before subdivision. No FPS or hardware throughput claims.

### Optional post work

No post effect is required or active. Only if Codex 1 adds an isolated framebuffer stage outside AdditivePass, copy opaque scene color, accumulate emission into a separate depth-tested linear color target with shared scene depth, then use distort.vert and distort.frag on a fullscreen triangle with corner in clip XY. Bind scene and energy as separate clamp-to-edge 2D samplers and texel as vec2(1/width,1/height). Use a third destination, matching viewport at origin zero, blending disabled. The shader offsets by up to two pixels per axis and adds energy once. Composite before warnings. Restore framebuffer, viewport, textures and program on exit. Skip under foreign programs or missing FBO support. Bloom, environmental lighting and refraction are absent from the demonstrated base path.

## Evidence and reproduction

The films use the actual GLSL 1.20 pair and station arrays on an external Mesa compatibility context. The body is rasterized separately without shared depth. Views use a tracking camera, synthetic backgrounds and no sound. The close view isolates the flame mesh. The old comparison reconstructs eight wick stamps per edge. No Minecraft, pack or live projectile validation is implied.

From the boss directory use Python with NumPy, SciPy, Pillow, ModernGL and glcontext, EGL Mesa, g++, DejaVu Sans and FFmpeg. Set MESA_GL_VERSION_OVERRIDE=3.3COMPAT for this Mesa harness. Run python source/check_flow.py, python source/flow_preview.py and python source/encounter.py. The checker samples both endpoints and every impact of all 89 clips, verifies 75 contacts and exercises all presets at four representative poses. Both programs linked. Only the primary pair was drawn.

Before enabling the host layer test each shader and fixed path in Forge, then F3+T, missing shaders, external program skip, interrupted strip, selective replacement, frozen clocks, late visibility, override rejoin and world unload. The foundation’s recovery log verifies its harness alone.
