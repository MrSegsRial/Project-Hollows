# Project Hollow 0.0.2

Independent Overworld anomaly mod for Minecraft 1.12.2, Forge 14.23.5.2860 and Java 8. Mod ID `projecthollow`.

## First Hollow

Install Forge and put `projecthollow-0.0.2.jar` in the mods folder on the client and dedicated server. Start an Overworld with cheats or operator access. Stand in an open area, look horizontally and run `/hollow spawn irradiant 20`. The center is 32 blocks ahead at foot height. Allow half a second for synchronization. Walk toward the black sphere and cross its iridescent edge. The interior uses a faint translucent shell to keep the landscape visible. Save, reopen and compare the UUID using `/hollow list`.

## Build

Set JAVA_HOME and PATH to a Java 8 JDK. Run `./gradlew clean build` on Linux or macOS, or `gradlew.bat clean build` on Windows. Use `chmod +x gradlew` if needed. The wrapper downloads Gradle 4.9. The first build requires network access to Gradle, Forge, Maven and Mojang repositories. ForgeGradle 3.0.197 uses stable 39 mappings. The reobfuscated mod is in `build/libs/`. Run `./gradlew test` to run just the automated checks. The build heap setting is independent of game memory.

## Operator commands

Permission level 2. Use the full UUID from list. The dedicated console omits the leading slash and spawns relative to its command origin, facing +Z.

| Command | Effect |
|---|---|
| `/hollow spawn <variant> <radius>` | Set the nearest edge 12 blocks ahead. Radius accepts 1 through 10,000 blocks. |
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
* A continuous 6,000 to 12,000 ticks strictly above the limit triggers reproduction at the next lifecycle check. Returning to or below the limit clears progress. The child inherits the variant and receives floor(EPC / 5). The parent keeps the remainder, including rounding residue. This follows the brief's 20% rule. The conflicting numerical example would transfer 30%. The new center lies on the resized parent's horizontal perimeter.
* At or below depletion (0), radius shrinks linearly over collapseSeconds (30). No player moves. A sweep along X filters candidates before exact sphere tests. Positive-volume overlaps form pairwise Anomaly records rebuilt on load. Tangency alone does not count.
* Every ten ticks the server compares nearby geometry with each player's last snapshot. Only changed snapshots are sent. The visibility setting measures distance to the surface in blocks (192). The smaller client or server range applies. Client segments (48) controls detail, halved at long distances. No terrain scans, chunk tickets, placed blocks, external shaders or block entities are needed.

## Spatial Distortion

Back up the world before upgrading. Replace the old JAR on both the server and clients. Existing Hollow records load with an initially empty fissure list. No additional dependencies are needed.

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

## Verification and limitations

The Java 8 build includes nine JUnit tests for lifecycle, persistence, overlap, membership, random peer selection, cooldowns, cleanup and geometry synchronization. A temporary simulated player on a local Forge 2860 flat-world server exercised generation, overlapping membership, free exit, blocked travel, spatial travel, arrival lockout and extraction. The simulation harness is excluded from the distribution. The release JAR loaded saved fissures and accepted console commands.

Client rendering and live network delivery need an in-game check. Verify both camera modes, joining and leaving the server, walking away from a destination, crossing a boundary and reconnecting. Vanilla far clipping can truncate large shells. Dense groups may incur quadratic overlap work. Reproduction has no population cap.

This version adds no Ethereals, physical terrain corruption, machinery, combat equipment or natural Hollow spawning. Forge MDK license files accompany the build tooling.
