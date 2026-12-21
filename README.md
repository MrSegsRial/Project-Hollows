# Project: Ascension 0.0.9.1

**Essence of Power** · Minecraft 1.12.2 · Forge 14.23.5.2860 · Java 8

[Install](INSTALL.md) · [Settings](CONFIG.md) · [System](SYSTEM.md) · [Annaza](ENCOUNTER.md) · [Verification and limitations](VERIFICATION-091.md) · [Changes](CHANGELOG.md)

![Hollowborn Legion](docs/depths/legion.png)

## Play a Gate

Explore newly generated Overworld chunks on Easy or harder. A blue Gate leads to the Undead, an amber Gate to the Ashjaw. Read the rank above the portal. Each entrance leads to a single persistent dungeon shared by everyone on the server. Have the party enter before killing the boss.

1. Right-click the Gate and stay within six blocks while the rooms form. Leaving pauses the build. Returning and interacting again resumes it. Party members can queue at the same entrance.
2. The Gate bar shows rank, family, Overworld coordinates and elapsed play time. Its progress tracks mandatory combat rooms and the boss. Time pauses while empty. Boss meters stack underneath. The portal behind you at the entrance lets you retreat.
3. Follow the connected chambers. Clear all mandatory packs to open the iron bars. Branches may contain optional elites or treasure. A shared chest appears once per cleared encounter or discovered cache. The dungeon is protected against ordinary block breaking and placement.
4. Clear the boss and its summoned reinforcements. Empty the boss chest and right-click the exit. Each player returns to their own saved entry position where safe. A cleared Gate closes to new entrants.
5. After your first death and respawn, open the inventory with **E** to equip up to six artifacts, three per hand. Press **K** for the world-space System. Select Status to inspect attributes, effects and allocations. You can still attack while browsing. Close the panel before using a portal.

![Six inventory sockets](docs/depths/inventory.png)

[Artifact catalog and rolls](ARTIFACTS.md) · [Attribute formulas and commands](ATTRIBUTES.md) · [Generation and tuning](CONFIG.md)

## Essence of Power

Awaken and open the System with K. Under Shop, select a stack of Essence Stones, review the amount and confirm the sale for Gold. Refresh the quote after changing your inventory. This version supports sales only. Boss stones carry their owner's engraving and actual rank. Clear XP goes once to each eligible participant still alive in the instance. The loot chest is shared, so divide its contents before leaving.

Use E in Survival for the six sockets. In Creative your rings stay equipped and the ordinary inventory keeps its vanilla layout. See [artifact rules](ARTIFACTS.md) and [migration](INSTALL.md) before updating.

## Operator reference

Use permission level 2. Choose an unobstructed site in the Overworld.

| Command | Result |
|---|---|
| `/ascension gate F ashjaw` | Place a Gate three blocks south and print its ID |
| `/ascension gate E+ undead ~ ~ ~3` | Set a position explicitly. Ranks are F, F+, E, E+, D and D+ |
| `/ascension inspect 1` | Show family, rank, position, boss, stage and remaining active enemies |
| `/summon projecthollow:gravekeeper ~ ~ ~4` | Summon a standalone creature without creating an instance |
| `/ascension encounter spawn annaza` | Begin the sanctuary survey. Read the site requirements first |
| `/ascension encounter status` | Show saved sanctuary progress |
| `/phsystem PlayerName inspect` | Inspect an individual System profile |

Stages are 0 waiting, 1 main route in progress, 2 main packs cleared, 3 boss active and 4 completed. A retreat preserves progress. Nearby players activate encounters. There are no permanent dungeon chunk tickets.

## Roster

Use the IDs below after `projecthollow:` in the summon command. Rank describes an individual creature. A Gate's threat budget determines the party of monsters separately from its boss.

| Monster rank | Ashjaw | Ashjaw boss | Undead | Undead boss |
|---|---|---|---|---|
| F | `goblin_scout` | `goblin_warrior` | `rotwalker` | `gravekeeper` |
| F+ | `goblin_archer`, `goblin_fighter` | `goblin_champion` | `skeleton_archer` | `forgotten_executioner` |
| E | `goblin_assassin` | `goblin_veteran` | `restless_soldier` | `dead_commander` |
| E+ | `goblin_shaman` | `goblin_chieftain` | `grave_stalker` | `mage_marrow` |
| D | — | `goblin_king` | `undead_knight` | `rotten_warden` |
| D+ | — | — | `bone_mage` | `unyielding_king` |

Annaza retains `projecthollow:annaza`, a custom rig, two combat phases and procedural Crimson effects. Use the sanctuary command for the full encounter.

![Ashjaw arena and Gate timer](docs/depths/ashjaw.png)
