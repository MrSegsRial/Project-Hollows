# Hollowborn bosses
![Roster](lineup.png)

[Combat reel](showcase.mp4) · [Verification](VERIFICATION.md) · [Manifest](index.json)

Use index.json for paths. Rank describes the monster only. Merge only assets/projecthollow into the matching resource tree for Forge 1.12.2 and GeckoLib 3.0.31. Bind nearest filtered RGBA. Use animation.ID.KEY from the matching ID.json server data. Each Bedrock bbmodel embeds its atlas and editable rig. Import the corresponding animation JSON separately. Python build.py ID rebuilds from the authored Python design, overwriting local edits. Keep edited projects separately.

Local socket pivots use sixteenths of a block, Y up and forward −Z. Resolve parent transforms and animated root scale once. Use a two tick controller transition then sample one-shots at max(0,age−2)/20 seconds. Loops use age/20. Play death once and hold. Move the entity in the host. Server data uses 20 ticks/sec, half-open windows and single-fire events. Telegraph is anticipation, physical is first contact, windows specify shaft-to-tip swept capsules with radii in blocks. Evaluate using authoritative poses and deduplicate per target and strike. Recovery locks the next action. Use separate event times for releases. Do not infer extra hits from visual effects.

Gravekeeper has a shovel shaft from socket_weapon to socket_edge. Burial emits a terrain-projected expanding ring at socket_ground after impact. Use a 16-segment strip and a few directional dirt chips. Ring radius in the sidecar is a visual suggestion.

Executioner advances toward the locked target during ticks 6–18 of advance. Sentence steps at 15. Sweep a short rust-colored edge ribbon over the last three samples and stop emission at recovery.

Commander uses the shield center socket_bash for left-hand windows (use a 0.55 block shield radius). Guard and parry close at release. Advance on each march anticipation. Draw a brief procedural spark fan at the shield boss.

Marrow charges a procedural staff helix from cast through channel and releases once. Lance uses a swept projectile sphere. Barrier uses a hemispherical mesh at the caster facing the offhand. Blight projects a disk at the locked ground point. Summon marks an unoccupied placement disk only. Repel is a caster-centered sphere. Radii are in spells. All durations and effects after release belong to the host.

Warden charge travels only during rush to stop. Seize tests the offhand and releases at 31. Rupture spawns two expanding ground annuli, wave and echo, projected below the mace at impact. Suggested thickness 0.35 blocks. Scale 1.91 on a 34-unit standing rig gives roughly four blocks.

King uses phase1 until the host requests phase_transition once. Kneel at 12, ignite socket_rune at 26, burst from socket_crown at 33, switch pool at 46 and finish at 54. Phase II uses a cyan tapered strip between rune and tip over four trajectory samples. Fade over six ticks. Flare emits a radial spoke fan. Last oath ring expands from the ground below the tip. These cues carry no additional physical hits. Lunge or pursue on the opening thrust. Parry closes at release.

## Rebuild and deployment checks

From dungeon_assets/undead_bosses run python build.py ID, python verify.py and python render.py ID for each ID in index.json. Rendering uses the sibling Ashjaw preview module from the repository, Pillow, NumPy, SciPy, FFmpeg and DejaVu Sans. Run python release.py after all six renders. Compile test/*.java at Java 8 level with GeckoLib Forge 1.12.2 3.0.31, Gson 2.8.0 and Guava 21. Run Check with the six IDs as separate arguments. Never distribute the test exception stub in the mod.

Cache model data, isolate animation state by entity and cull distant effects. One atlas per type consumes 64 KiB decoded without mipmaps. For low settings use two trajectory samples, eight ring segments and no secondary debris. Retain anticipation geometry and timing on every setting. No custom boss bar, rank-to-Gate mapping, gameplay or VFX renderer ships here.
