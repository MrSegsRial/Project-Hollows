# Project: Ascension 0.0.8

**The Age of Ascension** · Minecraft 1.12.2 · Forge 14.23.5.2860 · Java 8

[Install](INSTALL.md) · [Settings](CONFIG.md) · [System](SYSTEM.md) · [Annaza](ENCOUNTER.md) · [Verification and limitations](TESTS.md) · [Changes](CHANGELOG.md)

![D+ Undead Gate and two boss bars on LOW](docs/age/gate-low.png)

## Play a Gate

Explore newly generated Overworld chunks on Easy or harder. A blue Gate leads to the Undead, an amber Gate to the Ashjaw. Read the rank above the portal. Each entrance leads to a single persistent dungeon shared by everyone on the server. Have the party enter before killing the boss.

1. Right-click the portal. Follow the corridor straight ahead. The entrance portal behind you lets you retreat.
2. Defeat the first group to open the iron bars. Search the side rooms for a possible treasure chest.
3. Enter the far chamber. Defeat the boss and any summoned reinforcements. Collect the shared diamond drop and use the exit at the far end. A cleared Gate closes to new entrants.
4. Awakened players who contribute damage share System XP. The System awakens on your first death and respawn. Press **K** to open it, aim and left-click to select while attacking, or right-click to go back. Close it before interacting with a portal.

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

Stages are 0 waiting, 1 pack active, 2 pack cleared, 3 boss active and 4 completed. A retreat preserves progress. Nearby players activate encounters. There are no permanent dungeon chunk tickets.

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

![Two bosses on ULTRA](docs/age/bosses-ultra.png)
