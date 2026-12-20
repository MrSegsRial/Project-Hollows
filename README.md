# Project Hollow 0.0.6 — The Death Judge

[Crimson Ascension rendering foundation and client diagnostic](VFX.md)

Minecraft 1.12.2 · Forge 14.23.5.2860 · Java 8 · Overworld

[Mod JAR](downloads/projecthollow-0.0.6.jar) · [Source ZIP](downloads/projecthollow-0.0.6-source.zip) · [Configuration](CONFIG.md) · [Test results and limitations](TESTS.md) · [Heavy movement recording](docs/ethereals/heavy41.mp4) · [Original 0.0.4 combat recording](docs/ethereals/combat.mp4)

## The Death Judge

[Encounter, palace and sky guide](ENCOUNTER.md) · [Phase I](docs/judge/phase1.png) · [Phase II](docs/judge/phase2.png)

![Annaza at the shrine](docs/judge/phase1.png)

Try a fresh flat Overworld on Normal. Stand on open grass and run `/hollow encounter spawn annaza`. Fly up several blocks, keep the site loaded and follow `/hollow encounter status`. Switch to survival to engage. Back up existing worlds first.

The thirty ordinary Ethereals have new defensive and stagger poses. Terrain sampling is slower and massive crystals need at least three hours of world time. The [asset revision](https://github.com/MrSegsRial/Project-Hollows/tree/8e0e4bc9824c311890d728b2e1598b9dbf04f312/ethereal_assets) supplies the new motions and Annaza.

## Evasive maneuvers

Two short bars under the crosshair track dash on the left and sword parry on the right. White marks the active window. Blue and gold drain during recovery. They disappear when ready. Starting either move releases a raised shield. Dash checks collision in smaller steps. Set defenseHud to false to hide these cues.

The thin ring contracts before each impact. Act when it meets the bright inner ring. Individual hits in combinations get their own countdowns. Heavy charge timing is an estimate. Network latency can shift the cue.

| Tell | Response |
|---|---|
| Blue ring | Dodge a ranged attack |
| Gold double ring | Parry a direct strike or dodge |
| Red ring with a cross | Evade a slam, area attack or Heavy charge |

Hold a sword in your main hand, face the attacker and tap **R**. If R is taken, assign **Parry** in Controls. A clang and sparks confirm a successful parry. You have half a second for a stronger return strike. A Hunter can follow up even after a successful deflection. Tap again for the next contact.

[Watch the earlier 0.0.4.2 demonstration](docs/ethereals/dodge42.mp4)

Press **Left Alt** to dash. Rebind **Dash** under **Controls → Project Hollow**. Hold one or two movement keys for a camera-relative dodge. With no movement keys, you dash forward. The default travels 4 blocks over four ticks. You can dash again after 10 ticks.

Time the first four moving ticks to intercept a hostile strike or projectile. A high chime and pale sparks signal a perfect dodge. A faint gray wash fades as nearby mobs and projectiles return to normal speed. A lower chime marks the end. You and other players stay at full speed. The field follows you for two seconds and has a four-second cooldown from activation. Ordinary dodges still work during that cooldown.

Environmental damage, starvation and Ether corruption remain dangerous. A clean sidestep that avoids contact entirely does not trigger the field. The server must receive an eligible hit in the protection window. Close menus before dashing. Riding, sleeping, spectator mode and elytra flight disable dashing.

## Heavy movement

All six Heavies now wander at 1.5 blocks per second. A Petra Heavy pursues at 2.8, sprints at 7 and charges at 9. An Irradiant Heavy pursues at 3, sprints at 6.5 and charges at 8. See [the measured distances](verification/movement.txt) and [speed settings](CONFIG.md).

A Heavy needs a sustained clear approach starting at least 17 blocks away. Listen for its aggression call as it builds up to a sprint. It accelerates over 24 ticks and leans into a charge with limited steering. A sidestep late in the approach can leave it facing the wrong way. After braking, it pauses for 24 ticks and must spend another 120 ticks out of sprint before building up again.

All thirty Ethereals now have separate wandering speeds. Walking, Heavy sprint and Heavy charge playback and footstep timing follow horizontal travel. Existing world and entity IDs are unchanged. Update both sides together for the new animation data.

## Meet the Ethereals

Six Hollow variants can seed populations or transform exposed creatures. Each has a Humanoid, Quadruped, Hunter, Heavy and Avian. Black Death has no normal population. [Boss integration guide](BOSSES.md)

The four new lineups below come from the [asset library](https://github.com/MrSegsRial/Project-Hollows/tree/afbcf8536f89780e5b7acb06d81ae69608390181/ethereal_assets). They are artist previews. For an in-game test, use the matching Hollow or clear unowned terrain and run `/hollow ethereal spawn nilak_hunter ~ ~ ~5`.

| Inverto · Displacement behind the target and reassembly | Cacophony · Sonic volleys, resonance and radial shockwaves |
|---|---|
| ![Inverto](docs/ethereals/inverto.png) | ![Cacophony](docs/ethereals/cacophony.png) |
| **Miasma · Organic buildup, mutated limbs and temporary poison** | **Nilak · Thermal fracture, frost dives and double ground slams** |
| ![Miasma](docs/ethereals/miasma.png) | ![Nilak](docs/ethereals/nilak.png) |

| Role | Petra | Irradiant |
|---|---|---|
| Humanoid · melee and overhead attacks | ![Petra Humanoid](docs/ethereals/petra_humanoid.png) | ![Irradiant Humanoid](docs/ethereals/irradiant_humanoid.png) |
| Quadruped · rapid pursuit and charges | ![Petra Quadruped](docs/ethereals/petra_quadruped.png) | ![Irradiant Quadruped](docs/ethereals/irradiant_quadruped.png) |
| Hunter · reach, lunges and double strikes | ![Petra Hunter](docs/ethereals/petra_hunter.png) | ![Irradiant Hunter](docs/ethereals/irradiant_hunter.png) |
| Heavy · armored charges, punches and slams | ![Petra Heavy](docs/ethereals/petra_heavy.png) | ![Irradiant Heavy](docs/ethereals/irradiant_heavy.png) |
| Avian · takeoff, flight and aerial combat | ![Petra Avian](docs/ethereals/petra_avian.png) | ![Irradiant Avian](docs/ethereals/irradiant_avian.png) |

These are in-game captures. The runtime models, three texture passes, motion tracks and mono audio come from the [independent asset library at 7355a3b](https://github.com/MrSegsRial/Project-Hollows/tree/7355a3bdaebfa2c85beaaf92640d187247ca8e46/ethereal_assets). The game uses one registered entity type, `projecthollow:ethereal`, with a synchronized species index. The shared skeleton samples the same authored clips on both sides. The client blends poses over four ticks and draws separate body and pulsing nucleus emission. Each attack uses server timing. Heavy charges limit steering and brake before the next attack. Irradiant species also cast Radiance at range.

## Upgrade and play

1. Stop the game and server. Back up the whole world, including region files and `data/projecthollow.dat`, and the existing config. Use the same 0.0.6 JAR on server and clients. Remove previous Project Hollow JARs. No additional renderer or sound mod is required.
2. Review the new exposure settings and block exclusions before loading a valued world. Eligible Hollows without population data receive one pending group on first processing. Unloaded members still count. Restoring individual region files independently can invalidate ownership.
3. Use a difficulty above Peaceful. Try `/hollow spawn petra 32`, then move 44 blocks forward. Stand on open ground, wait about 20 seconds and inspect `/hollow ethereal population <uuid>`. A safe loaded column is required. Use survival mode for combat.
4. Watch the chest nucleus during attacks. A direct hit aimed through the animated nucleus deals double damage by default. The rest of the Heavy takes half damage. Killing an owned Ethereal reduces its Hollow's EPC once. Collapse or manual Hollow removal clears loaded creatures in staggered intervals. Unloaded creatures clear when they next tick.
5. To roll back, restore the entire backup. Older versions do not understand the new entities and contamination records.

Players acquire a saved dose and tolerance. Weakness begins at the configured fraction and slowness at saturation. Leaving active coverage stops accumulation and effect refresh. The dose remains, including across player deaths. Terminal player transformation and a cure are unresolved. No player becomes an Ethereal or occupies a population slot.

The original material system still handles its existing roster. Other eligible blocks keep their own registry ID, metadata, inventory and tile entity. The chunk stores an independent contamination marker. Visible baked models receive a translucent violet surface pass. Custom or tile-only renderers may retain their original appearance. Clearing the Hollow preserves markers. A different block ID clears a marker on the next audit. Configure exclusions before opening worlds with valuable machines.

## Operator tools

Use permission level 2. Replace `<entity>` with one entity UUID, player name or single-target selector. Use `@s` for yourself and `@e[type=projecthollow:ethereal,c=1]` for the nearest Ethereal. The server console omits the leading slash.

| Command | Result |
|---|---|
| `/hollow ethereal spawn petra_heavy ~5 ~ ~` | Spawn at a clear loaded position. Within a Hollow the species must match its owner and have a slot. Outside, it is an unowned test mob |
| `/hollow ethereal info <entity>` | Species, UUID, owner and current clip |
| `/hollow ethereal population <hollow_id>` | Saved count, capacity, initial allocation, age and next attempt |
| `/hollow ethereal bio <entity>` | Dose and innate tolerance |
| `/hollow ethereal set <entity> <dose>` | Set absolute dose from zero to tolerance |
| `/hollow ethereal animation <entity> sprint` | Preview a supported clip on a Heavy. Try flight on an Avian or radiance on an Irradiant |
| `/hollow ethereal sound <entity> aggression` | Play a positional cue. An unknown key lists available clips and events |
| `/hollow ethereal mark <x> <y> <z>` | Force the probability roll for an eligible additional block inside active coverage |
| `/hollow corruption chunk` | Includes the additional block emission potential separately from registered materials |

Use the species identifiers in [CONFIG.md](CONFIG.md). The staged runtime is self-contained. When updating assets, run the library staging tool in a fresh directory and merge resources. Keep the common skeleton separate from GL rendering. Refresh `ethereal.json` from manifest body, core, clip and cue metadata and keep the roster order stable for existing saves.

## Crystalline Expansion

![Five stages from seed to massive growth](docs/growth.png)

| Stage | Typical reach | Survival crystals per harvest |
|---|---|---|
| 1 · Seed | 0.32–0.46 blocks | 1 |
| 2 · Cluster | 0.78–0.99 | 3 |
| 3 · Medium | 2.25–3.90 | 7 |
| 4 · Large | 4.55–7.75 | 13 |
| 5 · Massive | 8.50–14.85 | 21 |

Distributed sampling starts independent patches. Local sampling revisits indexed contaminated positions, mostly trying one adjacent block. Only active Hollow coverage permits a change. The same mechanism reaches caves and exposed walls. Dense regions give growing crystals up to twice their ordinary progress per opportunity. Each formation has its own speed and maximum stage. A blocked advance waits until there is room. Existing crystals survive loss of their backing and need solid backing to expand again. A later Hollow can wake dormant growth.

![Floor, ceiling and wall crystals](docs/faces.png)

**Mining.** The physical cells follow the rotated, tapering spires. Selection and movement use small box slices. Breaking any cell removes the entire bundle. A successful survival harvest with a suitable pickaxe pays once at that cell. Creative destruction, explosions and command cleanup give no bundle loot. Unloaded cells have their cleanup queued in the save. Reconstruction, mining and manual placement never issue transformation EPC. Placed materials can still emit, and can support genuine new growth.

**Crystal commands** require operator permission level 2 in the Overworld.

| Command | Purpose |
|---|---|
| `/hollow corruption crystal stats` | Counts by stage, occupied cells and outstanding cleanup |
| `/hollow corruption crystal list` | Formations anchored within 128 blocks |
| `/hollow corruption crystal info <uuid>` | Stage and potential, origin, direction, dimension caps, growth, speed, total emission potential |
| `/hollow corruption crystal spawn <1-5> <face> [x y z]` | Place a test formation against a solid block in an active Hollow |
| `/hollow corruption crystal step` | Spend one bounded growth batch |
| `/hollow corruption crystal remove <uuid>` | Remove one test formation without loot |
| `/hollow corruption local` | Lifetime local samples and changes across the save |

Try `/hollow corruption crystal spawn 5 up` while looking at the floor several blocks away inside a large Hollow. Use up, down, north, south, east or west. The optional coordinates specify the first air cell, with the supporting block one step opposite the growth direction. Supply coordinates from the console. The entire shape must fit loaded, in-bounds air under active coverage and clear of entities. Test formations skip stage rewards and have normal residual emissions.

## Materials and resource packs

![Vanilla samples above their Ether counterparts in each pair of rows](docs/compare.png)

The client reads the current Minecraft textures when assembling its atlas. Corruption follows bark and board grain, preserves ore flecks and adds violet seams and cyan inclusions. This keeps ordinary blocks unchanged. The mod ships its own crystal art and animated contaminated water. For a pack override, place a PNG at the corresponding model texture path such as `assets/projecthollow/textures/blocks/ether_diamond_ore.png`. A direct override bypasses generation. See [CONFIG.md](CONFIG.md) for names and color indices.

![The full material roster and crystal item](docs/palette.png)

The display runs left to right from the bottom row up in the [configuration table](CONFIG.md) order. It includes one example per material, with the crystal item in a frame next to water. Species and log axes, polished stone, stone brick variants, flower types and all 16 concrete and stained clay colors are retained. The seven corrupted mineral ores use their vanilla mineral rewards, experience and pickaxe tiers with an optional Ether drop. Normal stone can still become the separate Ether crystal ore. Contaminated water flows into air, including beyond a boundary, without converting its neighbors. Fluid movement grants no transformation credit.

## After collapse

![Accelerated mature landscape](docs/landscape.png)
![The same landscape after collapse](docs/after.png)

These are in-game captures from a scripted test world. The landscape used accelerated processing with a high chance of massive growth. The two views share the same camera position. See [TESTS.md](TESTS.md) for the setup.

## Performance

Server work uses loaded chunks, rotating per-Hollow sampling and bounded growth opportunities. The global registry stores each bundle's seed, orientation, stage, potential, progress, speed, dimension caps and occupied offsets. Chunk indices find anchors and intersecting cells. There are no ticking shard tile entities. Per-stage EPC is issued once at the anchor. Emissions are counted per physical cell, with a single UUID-selected owner per cell. The total in the inspection command is informational.

Clients receive changed nearby snapshots at most twice per second. Each formation uses three longs for its anchor, seed and packed shape parameters. The renderer caches facets, culls out-of-view shapes and reduces distant detail. Dense overlapping regions increase accounting cost, and long-lived saves with many formations use more memory for collision geometry. Reduce budgets or client distance using [CONFIG.md](CONFIG.md) if needed.

## First Hollow

Install Forge and put `projecthollow-0.0.6.jar` in the mods folder on the client and dedicated server. Start an Overworld with cheats or operator access. Stand in an open area, look horizontally and run `/hollow spawn irradiant 20`. The center is 32 blocks ahead and 3–4 blocks below the local height map. Allow half a second for synchronization. Walk toward the black sphere and cross its iridescent edge. The interior uses a faint translucent shell to keep the landscape visible. Save, reopen and compare the UUID using `/hollow list`.

## Build

Set JAVA_HOME and PATH to a Java 8 JDK. Run `./gradlew clean build` on Linux or macOS, or `gradlew.bat clean build` on Windows. Use `chmod +x gradlew` if needed. The wrapper downloads Gradle 4.9. The first build requires network access to Gradle, Forge, Maven and Mojang repositories. ForgeGradle 3.0.197 uses stable 39 mappings. The reobfuscated mod is in `build/libs/`. Run `./gradlew test` to run just the automated checks. The build heap setting is independent of game memory.

## Operator commands

Permission level 2. Use the full UUID from list. The dedicated console omits the leading slash and spawns relative to its command origin, facing +Z.

| Command | Effect |
|---|---|
| `/hollow spawn <variant> <radius>` | Place the center radius + 12 blocks ahead. Radius accepts 1 through 10,000 blocks. |
| `/hollow list` | Show IDs and variants. |
| `/hollow info <id>` | Inspect position, EPC, limit, growth, timers and overlapping neighbors. |
| `/hollow epc <id> <amount>` | Set absolute EPC from 0 through 9223372036854775807. Zero starts collapse. |
| `/hollow radius <id> <radius>` | Recalibrate the individual growth coefficient at current EPC. |
| `/hollow collapse <id>` | Start irreversible shrinkage. |
| `/hollow remove <id>` | Delete immediately, including during collapse. |

Variants are case insensitive. Use irradiant, inverto, petra, cacophony, miasma, nilak or black_death.

## Mechanics and configuration

Edit `config/projecthollow.cfg` while stopped. Defaults are provisional.

* The Overworld manager saves NBT in `data/projecthollow.dat`. It updates every 20 ticks (intervalTicks), generating 10 EPC per game second (passivePerSecond) with fractional carry and saturation at the signed long maximum. Offline time does not count.
* Radius equals the individual coefficient times the cube root of EPC divided by the limit, capped at 10,000. Each new Hollow stores its zenlessLimit (default 1,000,000). Command spawns start at 10% of the limit or one above depletion, whichever is higher. Explicit radii determine their coefficients. Companions draw independent coefficients between minLimitRadius and maxLimitRadius (200 to 1,000).
* A continuous 6,000 to 12,000 ticks strictly above the limit triggers reproduction at the next lifecycle check. Returning to or below the limit clears progress. The child inherits the variant and receives floor(EPC / 5). The parent keeps the remainder, including rounding residue. The new center lies on the resized parent's horizontal perimeter.
* At or below depletion (0), radius shrinks linearly over collapseSeconds (30). No player moves. A sweep along X filters candidates before exact sphere tests. Positive-volume overlaps form pairwise Anomaly records rebuilt on load. Tangency alone does not count.
* Every ten ticks the server compares nearby geometry with each player's last snapshot. Only changed snapshots are sent. The visibility setting measures distance to the surface in blocks (192). The smaller client or server range applies. Client segments (48) controls detail, halved at long distances. The sphere itself uses client geometry without placed blocks or external shaders.

## Spatial Distortion

Back up the world before upgrading. Replace the old JAR on both the server and clients. Existing v0.0.2 Hollow positions and fissures are retained. No additional dependencies are needed.

Walk through the sphere in either direction. The server tracks every Hollow containing your feet each tick, including simultaneous memberships. Boundaries impose no movement restrictions. Fissures are optional. Look for a floating dark tear with cyan and violet edges and drifting shards. Both types look alike.

* Spatial fissures choose a random safe peer in the same Hollow. Extraction fissures can receive arrivals too. If none qualify, you stay put.
* Extraction samples up to 64 columns beyond the owner's horizontal radius, starting toward the nearest edge. It favors a landing outside every Hollow. It may land in another Hollow if no clear alternative is found. Up to two destination chunks can be requested explicitly. Spatial travel may load peer chunks for validation. Distant travel can briefly stall terrain generation.
* Landing checks require a full supporting block, two air blocks, collision clearance, world border containment and no adjacent liquid, fire, cactus or magma. Modded hazards and subsequent terrain changes cannot all be predicted. Failed attempts require leaving and reentering. Spectators and mounted players do not activate fissures.
* Walk out of the interaction area before trying again. The default cooldown is 100 ticks (five seconds). Remaining on a destination never counts as reentry during that session.

### Testing fissures

1. Run `/hollow spawn nilak 32` and walk inside. Use `/hollow list` for the full ID.
2. Run `/hollow fissure list <hollow_id>` for types, coordinates and fissure IDs.
3. Use `/hollow fissure spawn <hollow_id> spatial` or `/hollow fissure spawn <hollow_id> extraction`. The command searches nearby loaded terrain, or near the Hollow center from the console. Walk into the tear to travel.
4. Use `/hollow fissure remove <fissure_id>` to delete one. Automatic generation may replace it with a new ID. Set maxFissures to 0 before startup for fully manual testing.

Every second, generation tries generationAttempts columns per active Hollow (8 by default), sampling across its footprint and around players in loaded chunks. It searches for safe surfaces or underground ledges. The target is 3 plus the integer part of (radius / fissureSpacing) squared, limited by maxFissures. Defaults are 48 blocks and 256 fissures. A higher target after expansion allows more placements. The target can remain unmet in unloaded or unsuitable terrain. Shrinking past a fissure removes it. Deleting a Hollow removes all its fissures.

Fissures persist in the same NBT file as Hollows. The server sends changed nearby position lists to clients. fractureDistance controls client draw range (80 blocks by default). Membership and cooldowns are session state.

## Ether Corruption

[Earlier 0.0.3 view of overlapping Hollows](docs/anomaly.png)

**Back up your world before upgrading.** Corruption changes real blocks, including player-built structures. There is no automatic rollback. Do not downgrade a contaminated save. Check [CONFIG.md](CONFIG.md) before using this in an established world.

New commands and companions sample one local height-map column when born. They start 15–20% of their initial radius below that height, which may include tree canopies and water. The mathematical center can be below zero. Positions stay fixed through growth. Terrain work stays within Y 0–255.

### Try the milestone

1. Stand on open grass, run `/hollow spawn irradiant 20`, then walk about 32 blocks forward. Save the UUID printed in chat.
2. Watch the ground and nearby trees for dark purple veins. Some attempts affect buried material or fail a resistance roll. Crystals are rarer. Use `/hollow corruption step <id>` to accelerate one bounded batch.
3. Compare the reports below. Passive EPC and material income have separate counters. A rate of 1,000 mEPC/s adds one EPC per game second. Small emissions accumulate fractional credit.
4. Stand by a changed block. Run `/hollow collapse <id>`. The air clears, fissures disappear as the sphere shrinks and the altered landscape stays. Check the chunk again after saving and rejoining. Mine a changed block to see the local emission rate fall.

| Operator command | Result |
|---|---|
| `/hollow corruption info <id>` | Lifetime attempts, successful changes including formations, and most recently sampled emission rate |
| `/hollow corruption chunk` | Current chunk coordinates, counts by material and total residual emission potential, even outside Hollows |
| `/hollow corruption epc <id>` | Current balance and cumulative income from passive generation, transformations and emissions since upgrade |
| `/hollow corruption step <id>` | One batch capped at the smaller configured budget. No extra passive generation or emission tick |

The initial balance, manual EPC edits and reproduction transfers are excluded from income counters. All seven variants share the same material and atmosphere defaults. Anomalies double the target fog tint and particle density. Boundary transitions fade over roughly one second per level after the next membership update. Corrupted matter remains safe to handle and cannot spread on its own.

### Persistence and allocation

The server samples loaded columns in rounds, alternating probabilistically between the surface and points below it. It caches chunk intersections for each batch and persists the round-robin offset. Each eligible block center is assigned to the active containing Hollow with the smallest Java UUID (UUID.compareTo). This applies to both rewards and ongoing emissions. A conversion immediately replaces the source with an ineligible block. Placing a corrupted block grants emissions only. A future normal replacement can undergo a new transformation.

Each Overworld chunk saves a packed index of local positions and material types in ProjectHollowResidue. Counts are rebuilt on load. Block callbacks keep it current. Whole regions covered by the same owner use aggregate rates. Partial regions resolve membership per indexed position. Loaded emitting regions under active Hollows audit up to eight entries per second for bypassed removal callbacks. Unloaded chunks keep their rates on disk and resume contributing on load without backpay. No active Hollow means no EPC recipient. No individual particles or ticking block entities are used for accounting.

See [TESTS.md](TESTS.md) for verification and limits.
