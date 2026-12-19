# The Death Judge

Back up config/projecthollow.cfg and edit while stopped. The server controls combat and generation. On the first upgrade, migration.judge changes each matching legacy value individually (10 → 40, 96 → 32, 16 → 4 respectively for corruptionInterval, globalAttempts and hollowAttempts). Other values survive. If you intentionally used an old default, reset that value after migration. Local spread has a separate clock.

| Setting | Default | Effect |
|---|---|---|
| crystalMinSeconds | 0, 300, 1200, 3600, 10800 | Minimum Hollow age for natural seeds, then minimum formation ages in world seconds. Variable growth and final size still apply. Old formations keep their stage and start their age clock on eligible processing. |
| guardChance / guardCooldown | 16 / 120 | Ordinary AI defensive chance in percent and cooldown in ticks |
| defenseHud | true | Local dash and parry feedback |
| palaceColumns / palaceRarity | 96 / 100000 | Columns per pass per tick and one success per N eligible hook calls on average |
| judgeHealth | 1200 | Annaza-specific maximum HP |
| judgeWalk / judgePursuit / judgeSprint | 3 / 6 / 12 | Blocks per second on open level ground |
| judgeDetect / judgeLeash | 28 / 40 | Acquisition and disengagement distances in blocks |
| judgeDefense / judgeRageDefense | 0.25 / 0.6 | Base protection and fraction of protection retained in Phase II |
| judgeRageSpeed / judgeRageAttack | 1.5 / 2 | Phase II multipliers |
| judgeResistance | 0.8 | Chance to resist extra stagger recovery |
| judgeDamage | See below | Ordered nonfatal raw damage values. Preserve all fourteen entries |

| Attack | HP | Attack | HP |
|---|---:|---|---:|
| right_draw | 18 | alternating_pair | 16 |
| left_return | 16 | rejection_counter | 34 |
| overhead | 36 | deaths_embrace | 34 |
| needle | 18 | false_judgement | 24 |
| flank_left | 20 | crimson_pursuit | 22 |
| flank_right | 20 | phase_two_rend | 20 |
| low_reap | 24 | final_verdict | 32 |

Read down the left column, then down the right. Fatal contacts use a separate lethal hit. Keep successRecovery below the eleven-tick spacing of Verdict contacts.

# Dash and time dilation

Edit the generated lists and scalar values in config/projecthollow.cfg while stopped. Gameplay settings are server-side. The key is a local Minecraft control. All tick counts assume 20 TPS.

| Key | Default | Meaning |
|---|---:|---|
| dashDistance | 4 | Horizontal blocks in open space |
| dashSpeed | 20 | Average blocks per second. Duration rounds 20 × distance / speed to at least one tick. A smooth acceleration curve sets individual steps |
| dashCooldown | 10 | Ticks from activation. An active dash cannot restart |
| dashProtection | 4 | First moving ticks with direct attack protection, capped by dash duration |
| dilationRadius | 100 | Spherical radius in blocks |
| dilationTicks | 40 | Field lifetime |
| dilationRate | 0.15 | Fraction of normal entity updates retained. 0.15 gives an 85% reduction |
| dilationCooldown | 80 | Starts at field activation. Dodging still works during cooldown |

## Ascension

On first load, migration.ascension updates individual values matching the 0.0.4.3 defaults. Values differing from those defaults are preserved. Values deliberately set to exactly an old default cannot be distinguished. Back up your config before upgrading.

| Setting | Default | Use |
|---|---:|---|
| parryWindow | 3 | Active ticks from key press |
| failedCooldown | 12 | Wait after the window closes |
| successRecovery | 3 | Wait from a successful deflection |
| parryArc | 120 | Total horizontal protection angle in degrees |
| signatureRange | 14 | Maximum distance for starting a signature and reaching with discharges |
| signatureCooldown | 110 | Local ticks between signature starts |
| waveRadius | 7 | Radial attacks in blocks |
| dischargeTicks | 45 | Duration of Miasma poison I and Nilak slowness II |
| huntRange, huntInterval | 32, 10 | High-level acquisition box radius and local tick interval |

New species use separate 20-entry arrays. For ascHealth, ascBasic, ascSpecial and ascSpeed the five-role groups begin at 0 Inverto, 5 Cacophony, 10 Miasma and 15 Nilak. Within each group use Humanoid, Quadruped, Hunter, Heavy, Avian. Add ten to get the saved entity index. New species reuse Petra's walking and Heavy pursuit and sprint settings. Keep the original ten-entry lists unchanged.

At close range new variants can select a role attack. At range, Inverto attempts a loaded, clear landing behind the target. Cacophony builds an overload every third ranged sequence. Miasma and Nilak alternate windups before discharge. These statuses do not change Ether tolerance. Direct melee gets a gold cue, waves and Heavy charges get red, ranged discharges stay blue. Successful parries give 35% extra damage on the next direct counter within 10 ticks. Standard sword checks can be extended through Parry.Weapon.

### Controller API

Call `Dilation.activate(source, radius, ticks, rate, mask, Dilation.Stack.STRONGEST)` on the server thread. Combine MOB, ETHEREAL and PROJECTILE flags with bitwise OR. The returned Field supports expire(). STRONGEST takes the lowest rate. FIRST leaves an existing selection unchanged. Players, mounts and passengers are always exempt. A field excludes its own source and ends when its source dies, disconnects or leaves the dimension. Fields and player cooldowns are transient. No cyberware items are included.

# Ethereal Awakening settings

Edit `config/projecthollow.cfg` while stopped. The server owns gameplay. Each client sets camera shake locally. Use the row indices below for ten-entry lists. The two Heavy-only lists use Petra first, then Irradiant. Speed is a cap in blocks per second, converted to travel per tick at 20 TPS. Armor and status effects can modify final damage.

| Index and species | health | basicDamage | specialDamage | speed |
|---|---:|---:|---:|---:|
| 0 petra_humanoid |40|6|10|4.5|
| 1 petra_quadruped |50|7|12|7|
| 2 petra_hunter |35|8|14|8|
| 3 petra_heavy |160|14|24|9|
| 4 petra_avian |25|5|8|9|
| 5 irradiant_humanoid |35|6|12|5|
| 6 irradiant_quadruped |45|7|14|7.5|
| 7 irradiant_hunter |30|9|16|9|
| 8 irradiant_heavy |130|12|26|8|
| 9 irradiant_avian |25|5|10|10|

### Ground speeds in blocks per second

| Config key | Entries in order | Use |
|---|---|---|
| `walkSpeed` | 1.8, 2.4, 2.4, 1.5, 1.6, 1.8, 2.4, 2.4, 1.5, 1.6 | Wandering |
| `heavyPursuit` | 2.8, 3 | Approach on foot |
| `heavySprint` | 7, 6.5 | Sprint target |
| `speed` | Keep the ten entries above | Charge speed at indices 3 and 8, existing caps for the other roles |

Existing `speed` overrides still apply. Enter values on separate lines in Forge's generated lists. Speeds are bounded to 0.1–24. Sprint cannot exceed charge and pursuit cannot exceed sprint. Wandering is independent. Extreme settings can exceed the animation rate limit of 1.5 clip ticks per server tick.


| Setting | Default | Meaning |
|---|---|---|
| armorScale, bodyScale, coreScale | 0.5, 1, 2 | Alternative direct damage multipliers for Heavy exterior, ordinary body or animated nucleus. These never stack |
| radianceDamage, radianceRange, radianceCooldown | 9, 16, 160 | Irradiant cast damage, range in blocks and cooldown in ticks. Impact at tick 21 of 36. Cooldown minimum 40 |
| cameraShake | 0.32 | Local peak camera roll in degrees at a Heavy impact, attenuated over 18 blocks. Zero disables |
| toleranceMin, toleranceMax | 90, 220 | Inclusive innate range sampled once, bounded between 1 and 1,000,000 |
| exposure | 1 | Dose factor per game second. Zero stops accumulation |
| playerThreshold, effectTicks | 0.65, 60 | Fraction triggering weakness and potion duration in ticks. Slowness starts at saturation. Zero duration disables both |
| populationLimit | 96 | Maximum members per Hollow, including unloaded ones |
| spawnBudget | 12 | Global column attempts per second, up to 128. Zero pauses natural spawning |
| firstDelay, spawnSeconds | 20, 75 | Initial delay and recurring delay after successful natural allocation, in game seconds |
| deathLoss | 250, 300, 400, 1200, 180 | EPC lost for Humanoid, Quadruped, Hunter, Heavy and Avian respectively, across both variants |
| universalChance, universalReward, universalRate | 15, 4, 3 | Conversion success percent, one-time EPC and continuous mEPC/s per additional marked block |
| blockedMods | projecthollow | Namespace blacklist for additional markers. Use exclusions below for specific source IDs |

The capacity formula starts at six and adds one per twelve blocks of radius, one per 100,000 EPC up to twenty, and one per five minutes of processed age up to sixteen, before the configured cap. Biological conversion uses free slots but never consumes the outstanding initial allocation. An unavailable position or a full population leaves the allocation pending. Existing supported Hollows start their age at upgrade.

Dose per second equals exposure × (0.5 + min(2, EPC / limit) + min(1, local Hollow mEPC/s / 100000)) × 120 / tolerance. In overlaps, the existing deterministic owner controls dose and species. Unsupported variants can saturate dose without producing placeholders. No automatic player conversion or equipment modifiers are installed.

Each `mappings` entry is one namespaced entity ID followed by an equals sign and a role index from 0 through 4. Example `examplemod:heron=4`. Unlisted species are protected. Named, mounted, ridden and tamed mobs, bosses and Ethereals are excluded. The additional `protectedEntities` list defaults to minecraft:armor_stand, minecraft:ender_dragon and minecraft:wither. Protect modded entities with inventories unless their removal behavior is known.

| Role | Default Minecraft IDs without namespace |
|---|---|
| 0 | villager, zombie, husk, skeleton |
| 1 | cow, pig, sheep, mooshroom, donkey |
| 2 | wolf, ocelot, rabbit, horse |
| 3 | polar_bear, villager_golem |
| 4 | chicken, parrot |

# Crystalline Expansion settings

Stop Minecraft or the dedicated server before editing `config/projecthollow.cfg`. Start once to generate defaults. Gameplay values are server-side. Each client chooses its own visuals. Values are provisional. An old futureCorruptionBudget entry is ignored.

| Setting | Default | Meaning |
|---|---:|---|
| corruptionInterval | 40 | Game ticks per automatic processing batch (1–1200) |
| globalAttempts | 32 | Total candidate samples per batch (0–4096). Zero disables distributed conversions and distributed command steps |
| hollowAttempts | 4 | Per-Hollow batch limit (1–512). A step also respects the global limit |
| orePermille | 35 | Chance in 1,000 for a successful stone conversion to produce ore |
| formationPermille | 18 | Seed roll in 1,000 at eligible solid conversions and local samples. Tries exposed faces in cyclic order from a random start |
| depthMin, depthMax | 15, 20 | Percent of initial radius subtracted from the height map. Both accept 0–100 |
| exclusions | bedrock, command block, barrier | Exact namespaced source IDs, one per line. Add minecraft:log and minecraft:log2 to protect vanilla logs |
| atmosphere | 55 | Local fog strength (0–100) |
| particles | 3 | Local floating mote density (0–100). Zero disables particles |

At 20 ticks per second the defaults allow up to 2 distributed samples per Hollow per second and 16 globally. A sample can fail or grow an extra crystal. Each manual step is an additional batch. Set both globalAttempts and localBudget to zero to stop conversion. Set growthBudget to zero to pause existing crystals as well. Ordinary fluid movement continues. The replacement roster excludes air, tile entities and modded blocks. Other eligible blocks can receive independent markers. Growth replaces only air and its own former cells.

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
