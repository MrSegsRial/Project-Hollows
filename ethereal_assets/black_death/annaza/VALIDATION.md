# Crimson Ascension verification

| Check | Result |
|---|---|
| Baseline | 60 existing IDs retained and 29 added. The two model files, editable rigs, base textures and all six normal rosters are unchanged from 8e0e4bc. |
| Geometry | Phase I has 16,492 triangles and Phase II has 20,564. Both share 33 ordered pivots. The two hand and sword records match. Dominion tips stay within 0.001 block of the authored −0.05 ground inset from 15 to 38. |
| Pose readers | Both rigs passed all 89 clips in the shared Java pose test and the isolated Skeleton reader. CheckBlades compared 26,982 base, midpoint and tip samples per rig. Maximum coordinate difference was 0.00000133 block. |
| Combat | All 75 physical contacts have valid warning order, sound cues and compatible defense flags. All ten boss parry clips and all 30 normal pairs passed. Every Verdict bind matches its source exactly at both endpoints. Hidden intervals exclude blade hits and scheduled audio tails. |
| Rendering data | Checked 31 profiles, 16 sheets of 16 distinct RGBA frames, four indexed meshes, both cross diagonals, 757 timed entries, socket matrices, track lengths and root ordering. Simulated event crossings at 0.25, 1, 1.5 and 2.25 local ticks per update. |
| Audio | 50 events, 85 mono 44.1 kHz Vorbis takes. Decoded durations and four-times oversampled peak estimates checked. Loudest single take −6.12 dBTP. The full staging check counted 31 species and 1,619 takes. |
| Preview | [Eight shots](previews/ascension.jpg) and [19.15 seconds with sound](previews/ascension.mp4). Offline software rasterization of both rigs with projected trails, sprite layers, projectile geometry and a tracking camera. |

Run the [rebuild checks](README.md#rebuild) for the Python tests. For the Java comparison compile source/CheckBlades.java with the shared Java 8 runtime verifier and Gson. Run projecthollow.client.ethereal.CheckBlades on this directory, then on a temporary copy with phase_two.json substituted for rig.json. The separate v0.0.6 smoke test used the gameplay JudgeRig reader with Minecraft-only imports and the Vec3d adapter omitted, loading staged resources from the classpath. This exercises deserialization and existing lookups. It does not exercise the old hardcoded bind mapping or implement the new renderer.

The offline film approximates particle density, ground projection and compositing. It has no player, collision simulation or Minecraft lighting. The camera follows Annaza, so long approaches are compressed visually. Live Forge playback, multiplayer timing, parry fairness, volume stacking, clipping against walls, resource reload behavior and performance still need host-side testing.
