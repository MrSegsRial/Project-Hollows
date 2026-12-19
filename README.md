# Project Hollow 0.0.1

Independent Overworld anomaly mod for Minecraft 1.12.2, Forge 14.23.5.2860 and Java 8. Mod ID `projecthollow`.

## First Hollow

Install Forge and put `projecthollow-0.0.1.jar` in the mods folder on the client and dedicated server. Start an Overworld with cheats or operator access. Stand in an open area, look horizontally and run `/hollow spawn irradiant 20`. The center is 32 blocks ahead at foot height. Allow half a second for synchronization. Walk toward the black sphere and cross its iridescent edge. The interior uses a faint translucent shell to keep the landscape visible. Save, reopen and compare the UUID using `/hollow list`.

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

## Verification and limits

Five JUnit tests cover command logic, growth and resizing, compressed NBT, reproduction reset and conservation, overlap, collapse, removal, visibility and packet encoding. A Java 8 dedicated Forge server also spawned a Nilak Hollow, saved and reloaded its UUID and EPC, resized it to 1,000 blocks, detected a Petra overlap started collapse, resumed shrinkage after restart and removed Petra.

Client visuals, live multiplayer packet delivery and low-end frame rates still need in-game verification. Check first and third person, crossing both ways, terrain occlusion, reconnects and changing dimensions. Vanilla far clipping can truncate very large shells. Snapshots contain geometry only. Dense clusters can cause quadratic overlap work, and reproduction has no population cap. Use a test world.

This milestone has no natural spawning, exit restrictions, fissures, entities, combat, physical corruption, resources, machinery or player effects. futureCorruptionBudget is reserved and currently unused. The included Forge MDK license files accompany the build tooling.
