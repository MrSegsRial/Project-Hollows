# Ashjaw Fighter · native benchmark

![Fighter](views.png)

[Motion study](fighter.mp4) · [Local ticks](timing.json)

The F+ sword and shield Fighter uses 25 solid boxes (150 quads, 300 equivalent triangles), 13 bones including sockets and a single 64×64 nearest-filter RGBA atlas (16 KiB decoded without mipmaps). Sixteenths of a block, feet Y=0, crown Y=22, forward −Z. The projection in the stills and video is an external reconstruction of these JSON boxes, UVs and animation channels. Lighting, handedness and interpolation need confirmation in Forge.

Copy only assets/projecthollow into the corresponding src/main/resources/assets tree. Use goblin_fighter with the existing GeckoLib 3.0.31 model provider. No Blender, GLB or custom shader is required. Keep the prior GLB and its combat.json for reference only. Use timing.json as the new controller configuration. The equipped sword is under socket_weapon, its point is socket_element, the torso marker is socket_core and the buckler has a shield bone. Do not attach duplicate gear.

Prism’s provider names are present. move aliases walk and phase_transition aliases emergence. Its fixed six-state controller and three-bit pose ID cannot select every action here. Codex 1 should provide a dungeon-specific controller with at least four state bits, per-action durations from timing.json, and a two-tick blend. Do not reuse Prism’s fixed 20-tick attack or death duration. Use (age−2)/20 seconds clamped at zero for one-shots and loop age/20 for cycles. Trigger damage only from server timing, never from visual playback. Attack lands at tick 10, combo at 8 and 16, guard at 4. Keep block through 10. The original physical, event, recovery, telegraph and duration fields are preserved. Blender timeline offsets no longer apply.

Rebuild with python fighter.py then python preview.py (Pillow, NumPy, SciPy, DejaVu Sans and FFmpeg). Test on a Java classpath containing the pinned Forge geckolib-forge-1.12.2-3.0.31.jar, Gson 2.8.0 and Guava 21. Compile test/*.java to a temporary classes directory with Java 8 language level and run Check from here. JsonException is an isolated stand-in for the Minecraft exception type only. Never package test sources. Both the actual Converter and JsonAnimationUtils parsed the export, including all 13 animation entries. This test does not launch Forge. Check shield alignment, culling, blended transitions and the hit window in game before release.
