# Ether Corruption settings

Stop Minecraft or the dedicated server before editing `config/projecthollow.cfg`. Start once to generate defaults. Gameplay values are server-side. Each client chooses its own visuals. Values are provisional. An old futureCorruptionBudget entry is ignored.

| Setting | Default | Meaning |
|---|---:|---|
| corruptionInterval | 10 | Game ticks per automatic processing batch (1–1200) |
| globalAttempts | 96 | Total candidate samples per batch (0–4096). Zero disables new conversions including command steps |
| hollowAttempts | 16 | Per-Hollow batch limit (1–512). A step also respects the global limit |
| orePermille | 35 | Chance in 1,000 for a successful stone conversion to produce ore |
| formationPermille | 18 | Chance in 1,000 to grow a crystal over a conversion other than leaves, when the space is air, clear and under the same ownership |
| depthMin, depthMax | 15, 20 | Percent of initial radius subtracted from the height map. Both accept 0–100 |
| exclusions | bedrock, command block, barrier | Exact namespaced source IDs, one per line. Add minecraft:log and minecraft:log2 to protect vanilla logs |
| atmosphere | 55 | Local fog strength (0–100) |
| particles | 3 | Local floating mote density (0–100). Zero disables particles |

At 20 ticks per second the defaults allow up to 32 samples per Hollow per second and 192 globally. A sample can fail or grow an extra crystal. Each manual step is an additional batch. Only vanilla dirt, grass, stone, cobblestone, sand, logs and leaves are eligible, including metadata variants. Air is never a conversion source. A formation is a new deposit placed on top of a transformed block. Bedrock, administrative blocks, modded blocks and tile entities are outside the source list.

## Material lists

Use the row order below for `chancePercent`, `reward` and `milliEpcPerSecond`. Keep nine integers in each Forge list. Missing entries count as zero. Rates and rewards are clamped to 0–1,000,000. A higher chance means less resistance. Ore and formations use the dedicated frequency controls above, so their chance slots are reserved.

| Result | Chance % | Initial EPC | mEPC/s | Hardness | Preferred tool | Normal drop |
|---|---:|---:|---:|---:|---|---|
| Dirt | 65 | 2 | 2 | 0.8 | Shovel | Self |
| Grass | 75 | 3 | 3 | 0.9 | Shovel | Self |
| Stone | 24 | 5 | 4 | 2.5 | Stone pickaxe | Contaminated cobblestone |
| Cobblestone | 32 | 4 | 3 | 2.8 | Stone pickaxe | Self |
| Sand | 60 | 2 | 2 | 0.7 | Shovel | Self |
| Log | 40 | 4 | 4 | 2.6 | Axe | Self |
| Leaves | 75 | 1 | 1 | 0.35 | Shears | Self |
| Ore | 24 | 12 | 25 | 4 | Iron pickaxe | 2–4 Ether crystals |
| Formation | 100 | 8 | 40 | 1.2 | Pickaxe | 1 Ether crystal |

Changing the rates affects already placed blocks when the world next starts. Previously granted EPC is retained. Registry names use the projecthollow namespace with ether_ followed by the lower-case row name. Replace artwork under assets/projecthollow/textures without changing registration or accounting. Existing growth and fissure controls are documented in README.md.
