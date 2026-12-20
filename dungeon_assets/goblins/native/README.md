# Ashjaw tribe · native GeckoLib 3.0.31 / Forge 1.12.2
[Gate boss expansion and current ranks](BOSSES.md) · [Boss combat reel](court.mp4)

![Six native goblins](lineup.png)

[Motion reel](tribe.mp4) · [Attack poses](strikes.png) · [Resource paths, file sizes, sockets and timings](roster.json)

| Role | Rank | Equivalent triangles | Bones | Combat actions |
|---|---|---:|---:|---|
| Scout | F | 312 | 12 | jab, withdraw |
| Fighter | F+ | 300 | 13 | sword strike, block, combo |
| Archer | F+ | 384 | 15 | draw and release, reposition |
| Assassin | E | 396 | 13 | lunge, flurry, evade |
| Shaman | E+ | 348 | 12 | cast, ward |
| Chieftain | E+ gate boss | 480 | 12 | hammer slam, cleave, command |

### Integration for Codex 1

Copy only assets/projecthollow into src/main/resources/assets/. Read roster.json at build time to locate the timing sidecars and generate the controller tables. Use animation.goblin_ROLE.ACTION with the exact action keys in each sidecar. All six share idle, walk, run, combat, stagger, heavy_stagger, death and spawn. There are 63 authored timelines plus 12 compatibility aliases. Follow the Fighter controller guidance below for every role, substituting the corresponding timing file. Keep the Chieftain's 1.46 root scale in playback and avoid applying it again in the renderer.

Use one nearest-filter cutout atlas per type. Six 64×64 RGBA textures occupy 96 KiB decoded before mipmaps. Share model resources across instances and isolate animation state per entity. CPU pose evaluation, driver allocations and crowd performance have not been benchmarked.

Weapons are modeled. Use socket_weapon for the grip, socket_element for effects, socket_core for body effects and socket_offhand for the Assassin's second weapon. For the Archer draw a dynamic line from string_top through nock to string_bottom during draw, returning to a direct line at release. The string and arrow are client additions and absent from these previews. Check handedness, nock alignment, staff clearance, hammer contact, boss bounds and server event synchronization in Forge. The external reel plays clips consecutively without the host controller's crossfade, particles or projectiles.

### Rebuild and checks

Run python fighter.py ROLE for each lowercase role, then python verify.py, python gallery.py and python reel.py from here. Verification requires the preserved sibling combat.json files in the repository. It checks timing equality excluding Blender offsets, UV bounds, bone references, cycle endpoints and ordinary triangle limits. The Java checker below now covers all six exports and 75 animation entries.

# Ashjaw Fighter · native benchmark

![Fighter](views.png)

[Motion study](fighter.mp4) · [Local ticks](timing.json)

The F+ sword and shield Fighter uses 25 solid boxes (150 quads, 300 equivalent triangles), 13 bones including sockets and a single 64×64 nearest-filter RGBA atlas (16 KiB decoded without mipmaps). Sixteenths of a block, feet Y=0, crown Y=22, forward −Z. The projection in the stills and video is an external reconstruction of these JSON boxes, UVs and animation channels. Lighting, handedness and interpolation need confirmation in Forge.

Copy only assets/projecthollow into the corresponding src/main/resources/assets tree. Use goblin_fighter with the existing GeckoLib 3.0.31 model provider. No Blender, GLB or custom shader is required. Keep the prior GLB and its combat.json for reference only. Use timing.json as the new controller configuration. The equipped sword is under socket_weapon, its point is socket_element, the torso marker is socket_core and the buckler has a shield bone. Do not attach duplicate gear.

Prism’s provider names are present. move aliases walk and phase_transition aliases emergence. Its fixed six-state controller and three-bit pose ID cannot select every action here. Codex 1 should provide a dungeon-specific controller with at least four state bits, per-action durations from timing.json, and a two-tick blend. Do not reuse Prism’s fixed 20-tick attack or death duration. Use (age−2)/20 seconds clamped at zero for one-shots and loop age/20 for cycles. Trigger damage only from server timing, never from visual playback. Attack lands at tick 10, combo at 8 and 16, guard at 4. Keep block through 10. The original physical, event, recovery, telegraph and duration fields are preserved. Blender timeline offsets no longer apply.

Rebuild with python fighter.py then python preview.py (Pillow, NumPy, SciPy, DejaVu Sans and FFmpeg). Test on a Java classpath containing the pinned Forge geckolib-forge-1.12.2-3.0.31.jar, Gson 2.8.0 and Guava 21. Compile test/*.java to a temporary classes directory with Java 8 language level and run Check from here. JsonException is an isolated stand-in for the Minecraft exception type only. Never package test sources. Both the actual Converter and JsonAnimationUtils parsed the export, including all 13 animation entries. This test does not launch Forge. Check shield alignment, culling, blended transitions and the hit window in game before release.
