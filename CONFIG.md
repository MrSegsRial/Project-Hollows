# Crystalline Expansion settings

Stop Minecraft or the dedicated server before editing `config/projecthollow.cfg`. Start once to generate defaults. Gameplay values are server-side. Each client chooses its own visuals. Values are provisional. An old futureCorruptionBudget entry is ignored.

| Setting | Default | Meaning |
|---|---:|---|
| corruptionInterval | 10 | Game ticks per automatic processing batch (1–1200) |
| globalAttempts | 96 | Total candidate samples per batch (0–4096). Zero disables distributed conversions and distributed command steps |
| hollowAttempts | 16 | Per-Hollow batch limit (1–512). A step also respects the global limit |
| orePermille | 35 | Chance in 1,000 for a successful stone conversion to produce ore |
| formationPermille | 18 | Seed roll in 1,000 at eligible solid conversions and local samples. Tries exposed faces in cyclic order from a random start |
| depthMin, depthMax | 15, 20 | Percent of initial radius subtracted from the height map. Both accept 0–100 |
| exclusions | bedrock, command block, barrier | Exact namespaced source IDs, one per line. Add minecraft:log and minecraft:log2 to protect vanilla logs |
| atmosphere | 55 | Local fog strength (0–100) |
| particles | 3 | Local floating mote density (0–100). Zero disables particles |

At 20 ticks per second the defaults allow up to 32 distributed samples per Hollow per second and 192 globally. A sample can fail or grow an extra crystal. Each manual step is an additional batch. Set both globalAttempts and localBudget to zero to stop conversion. Set growthBudget to zero to pause existing crystals as well. Ordinary fluid movement continues. Only listed vanilla materials are candidates. Air, tile entities and modded blocks are excluded. Growth replaces only air and its own former cells.

## Local spread and crystals

| Setting | Default | Effect |
|---|---:|---|
| localInterval | 10 | Ticks between local batches, 1–1200 |
| localBudget | 64 | Local attempts per batch across all Hollows, 0–2048. Each Hollow also has the hollowAttempts ceiling |
| localRadius | 2 | Maximum axial step, 1–8. Three out of four samples use one block, the rest choose 1 through the radius |
| mineralBonusPermille | 40 | Chance per ordinary mineral harvest of one extra Ether crystal, 0–1000 |
| growthBudget | 48 | Growth opportunities per second or crystal command step, 0–1024 |
| anchorsPerChunk | 5 | Natural seed density cap, 0–64. Test spawns bypass the cap but count toward it |
| maxHeight | 15 | Length cap along the growth axis, 1–15 blocks |
| maxWidth | 6 | Transverse envelope cap, 1–6 blocks |
| growthSeconds | 45, 115, 260, 550 | Baseline time for stages 1→2 through 4→5. Minimum one opportunity at nominal speed |
| potentialWeights | 15, 40, 28, 13, 4 | Relative weights for stopping at stages 1–5. All zero means seeds stay at stage 1 |
| stageReward | 8, 15, 40, 95, 210 | EPC paid once upon genuinely reaching stages 1–5, including natural seeding |
| stageRate | 12, 40, 60, 80, 100 | mEPC/s per loaded occupied cell by stage. Multiply by cell count for full potential |
| crystalDistance | 112 | Client draw distance to anchor in blocks, 16–192 |
| crystalDetail | 3 | Client maximum detail, 1–3. Capped at 2 beyond 32 blocks and 1 beyond 64 |

Each opportunity adds 75–125 progress units according to the saved speed, multiplied by 1% extra for every three indexed cells in the anchor chunk, capped at +100%. The threshold is 100 times the configured duration. Waiting for loaded chunks, space or a processing slot can extend real growth time. Potential, speed and size caps apply to new formations. Duration and emission edits also affect existing formations. Rates use 1,000 mEPC per EPC and preserve fractional carry. No growth or emission backpay accrues offline.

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

## Expanded material lists

Use the following order for `expandedChance`, `expandedReward` and `expandedRate`. Preserve all 53 entries. Chance is the percent to succeed on a valid attempt, so 0 gives full resistance and 100 guarantees success. Initial rewards are per converted cell, including both halves of a double plant. Fluid movement only updates the emission index.

| Slot | Material | Chance % | Initial EPC | mEPC/s |
|---:|---|---:|---:|---:|
| 1 | granite | 25 | 5 | 4 |
| 2 | polished_granite | 25 | 5 | 4 |
| 3 | diorite | 25 | 5 | 4 |
| 4 | polished_diorite | 25 | 5 | 4 |
| 5 | andesite | 25 | 5 | 4 |
| 6 | polished_andesite | 25 | 5 | 4 |
| 7 | sandstone | 25 | 5 | 4 |
| 8 | red_sandstone | 25 | 5 | 4 |
| 9 | mossy_cobblestone | 25 | 5 | 4 |
| 10 | gravel | 60 | 2 | 2 |
| 11 | clay | 60 | 2 | 2 |
| 12 | coarse_dirt | 60 | 2 | 2 |
| 13 | podzol | 60 | 2 | 2 |
| 14 | mycelium | 60 | 2 | 2 |
| 15 | red_sand | 60 | 2 | 2 |
| 16 | tall_grass | 80 | 1 | 1 |
| 17 | flower | 80 | 1 | 1 |
| 18 | vine | 80 | 1 | 1 |
| 19 | mushroom | 80 | 1 | 1 |
| 20 | fern | 80 | 1 | 1 |
| 21 | double_plant | 80 | 1 | 1 |
| 22 | spruce_log | 40 | 4 | 4 |
| 23 | birch_log | 40 | 4 | 4 |
| 24 | jungle_log | 40 | 4 | 4 |
| 25 | acacia_log | 40 | 4 | 4 |
| 26 | dark_oak_log | 40 | 4 | 4 |
| 27 | spruce_leaves | 75 | 1 | 1 |
| 28 | birch_leaves | 75 | 1 | 1 |
| 29 | jungle_leaves | 75 | 1 | 1 |
| 30 | acacia_leaves | 75 | 1 | 1 |
| 31 | dark_oak_leaves | 75 | 1 | 1 |
| 32 | oak_planks | 40 | 4 | 4 |
| 33 | spruce_planks | 40 | 4 | 4 |
| 34 | birch_planks | 40 | 4 | 4 |
| 35 | jungle_planks | 40 | 4 | 4 |
| 36 | acacia_planks | 40 | 4 | 4 |
| 37 | dark_oak_planks | 40 | 4 | 4 |
| 38 | stone_bricks | 25 | 5 | 4 |
| 39 | mossy_stone_bricks | 25 | 5 | 4 |
| 40 | cracked_stone_bricks | 25 | 5 | 4 |
| 41 | chiseled_stone_bricks | 25 | 5 | 4 |
| 42 | bricks | 25 | 5 | 4 |
| 43 | concrete | 25 | 5 | 4 |
| 44 | terracotta | 25 | 5 | 4 |
| 45 | hardened_clay | 25 | 5 | 4 |
| 46 | coal_ore | 15 | 9 | 8 |
| 47 | iron_ore | 15 | 9 | 8 |
| 48 | gold_ore | 15 | 9 | 8 |
| 49 | diamond_ore | 15 | 9 | 8 |
| 50 | redstone_ore | 15 | 9 | 8 |
| 51 | lapis_ore | 15 | 9 | 8 |
| 52 | emerald_ore | 15 | 9 | 8 |
| 53 | water | 14 | 1 | 1 |

## Art

Block models under `assets/projecthollow/models/block` reference the individual override names. Log ends use `_top`. Dyes use suffixes `_0` through `_15` in vanilla metadata order from white to black. Double plants use the species number and an additional `_top` for the upper half. Generated sprites sample the first square frame of the active texture. Supply a dedicated PNG and .mcmeta to animate one. Crystal bundle colors are procedural. The legacy formation OBJ, crystal item PNG and still and flowing water sprites can also be replaced in a pack.

## Existing systems

| Setting | Default | Effect |
|---|---:|---|
| intervalTicks | 20 | Ticks between lifecycle calculations, 1–200 |
| passivePerSecond | 10 | Nonnegative passive EPC per game second |
| zenlessLimit | 1000000 | Reproduction threshold for new Hollows, minimum 100 |
| depletion | 0 | Nonnegative EPC threshold for collapse |
| collapseSeconds | 30 | Shrink duration, 1–3600 seconds |
| minLimitRadius, maxLimitRadius | 200, 1000 | Companion radius range at the limit, each 1–10000 |
| segments | 48 | Client sphere detail, 8–96 |
| visibility | 192 | Surface visibility in blocks, 32–512 |
| cooldownTicks | 100 | Fissure travel delay, 1–1200 ticks. Leave the volume before returning |
| fissureSpacing | 48 | Fissure target is 3 plus the squared radius-to-spacing ratio rounded down, spacing 1–512 |
| maxFissures | 256 | Per-Hollow generation cap, 0–2048 |
| generationAttempts | 8 | Placement attempt budget per eligible Hollow each second, 1–100 |
| fractureDistance | 80 | Client fissure draw distance in blocks, 8–128 |
