# Hollowborn verification

| ID | Rank | Triangles | Bones | Clips |
|---|---|---:|---:|---:|
| gravekeeper | F | 456 | 14 | 11 |
| forgotten_executioner | F+ | 612 | 14 | 11 |
| dead_commander | E | 816 | 16 | 13 |
| mage_marrow | E+ | 924 | 21 | 12 |
| rotten_warden | D | 1164 | 15 | 12 |
| unyielding_king | D+ | 1524 | 18 | 16 |

All six exports and 75 animation entries parsed through the Forge GeckoLib 3.0.31 converter and animation deserializer. Static checks cover per-rank triangle limits, UV bounds, atlas dimensions, bone references, loop seams, clip durations, timing windows and sockets. Blockbench source checks compare embedded PNG bytes, group parentage, pivots, cube bounds and box UV offsets with the exported files.

Previews use external orthographic projection at individual framing scales. Movies sample at 10 fps and shorter panels repeat. No Forge client, in-game collision test, Blockbench UI round trip or hardware benchmark was run. Confirm weapon clearance, movement distance, sockets, client interpolation and culling before release. Combat volumes are initial tuning suggestions.
