# Project: Ascension changelog

## 0.0.9.1 — Essence of Power

* Separated Survival sockets from Creative slot numbering while preserving saved rings and modifiers.
* Added persistent pursuit, committed marker-based attacks, aimed archery and configurable knockback resistance across the dungeon roster. Annaza resists ordinary knockback.
* Increased encounter budgets, added integrated lighting and family details, and moved procedural rewards into shared chests.
* Integrated engraved stones, Gold, System sales, the level 200 curve, updated artifact ranges and once-per-run completion XP.
* Added positional combat and dungeon audio, nearby natural Gate chat and a longer configurable HUD range.
* See [upgrade steps](INSTALL.md) and [verification](VERIFICATION-091.md).

## 0.0.9 — Into the Depths

* Replaced the fixed plan for new Gates with saved, seeded room graphs, rising and descending connectors, optional elites and caches, and separate Ashjaw and Hollowborn architecture. Construction advances across ticks.
* Integrated the six-attribute framework and 142 original ring designs. Added equipment sockets to the survival inventory. The hologram retains allocation, modifier sources, derived values and timed effects.
* Added configurable, rank-limited room and completion drops, per-player return positions and idle layout retirement. Raised boss meters beneath the Gate's coordinates, rank, elapsed time and clear progress.
* Existing constructed 0.0.8 dungeons keep their prior encounter rules. Back up player data before the one-way stat migration.

## 0.0.8 — The Age of Ascension

* Replaced the Hollow ecosystem with six ranks of naturally generated Gates and persistent multiplayer encounters in a separate dimension. Removed ordinary Ethereals, Ether conversion, crystals and associated runtime systems.
* Added 11 ordinary dungeon creatures and 11 bosses with GeckoLib rigs, server combat markers, procedural Undead boss effects and data-driven boss bars. Annaza uses her existing custom rig and combat.
* Added Ashjaw and Undead room sets, budget-based pack selection, optional treasure, retreat portals and one completion drop per run. Retained System progression, damage participation, the world-space hologram and simultaneous attack input.
* Renamed the displayed project and archive. Preserved the projecthollow registry namespace. Both ends require [GeckoLib and the same 0.0.8 build](INSTALL.md). Read the [test report](TESTS.md) before using existing saves.

## 0.0.7 — Crimson Ascension

* The System now materializes in the world and stays where you opened it. Walk around it or look away. Press K to close and reopen it elsewhere. Settings offers Left, Center and Right. Left-click can select and attack at the same time.
* The System awakens on first death. K opens a side-mounted panel. Progress persists across sessions. Awakened contributors share monster-specific XP and receive three stat points per level. Vanilla orb conversion defaults to off.
* Annaza uses 89 clips and 75 physical strike markers across two phases. Final Verdict spans 94 ticks with four parry binds, fatal finishers and a traveling cross. Combat and rewards remain server-owned.
* Procedural fire follows the animated swords. Dominion, Twin Crimson, Burning Judgement and Final Verdict use the Crimson rendering layer. Clients can select LOW, HIGH or ULTRA and disable shaders.
* The release retains earlier Hollow generation, corruption, crystals, Ethereals, movement, dash, parry and sanctuary gameplay. Annaza retains his independent configurable reward.
* Removed development commands for forced awakening, XP and levels, standalone encounter tests, forced phases and clips, sky previews, manual simulation steps and test crystal creation. Existing test formations can still be cleaned up. Removed the client VFX probe. Operator profile inspection remains available.
* Install 0.0.7 on both ends. Back up before upgrading. See [installation](INSTALL.md), [verification](TESTS.md) and [encounter mechanics](ENCOUNTER.md).
