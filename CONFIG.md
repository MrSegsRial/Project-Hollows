# Project: Ascension settings

Stop the game before editing config/projecthollow.cfg. Keep dungeonDimension aligned on the client and server. Server combat and progression are authoritative.

| Key | Default | Meaning |
|---|---|---|
| general.dungeonDimension | 88 | Shared dungeon dimension. Set once before world creation |
| general.gateFrequency | 160 | One roll in this many new Overworld chunks. Unsuitable surfaces fail |
| general.baseThreat | 2 | Starting pack budget |
| general.rankThreat | 2 | Budget added for each step above F |
| general.lootBase | 1 | Diamonds per clear plus the zero-based Gate rank, shared once |
| general.allowSummons / summonLimit | true / 2 | Additional Rotwalkers per instance |
| monsters.ID | per species | Health, damage, armor and speed |
| monsterxp | per registry ID | Direct System XP for eligible contributors |
| system | 100 / 1.65 / 3 | baseXP, exponent and points per level |
| general.vfxQuality | HIGH | LOW, HIGH or ULTRA |
| general.vfxShaders | true | Permit GLSL programs where supported |
| general.palaceColumns | 96 | Sanctuary survey or placement columns per tick |
| general.judgeHealth | 1200 | Annaza maximum health subject to attribute limits |

For a Gate of tier t from 0 to 5, pack budget is baseThreat + t × rankThreat. Each monster costs its own tier plus one. Selection stops at 12 or when nothing fits. A separate boss roll uses available family ranks from the Gate tier through three tiers higher, capped at D for Ashjaw and D+ for Undead. A D+ Ashjaw Gate uses the Goblin King. Existing plans retain their rolls. Layout dimensions, rank bands, strike timing and side-chest odds are code or asset constants.

Boss bars load from assets/projecthollow/boss_bars.json and can be overridden by a resource pack. Keys are registry paths. Set fill and frame as #RRGGBB, width and height in scaled pixels, facets from 0 to 4, animated as a boolean and texture to an optional resource location for the transparent frame overlay. Each tracked, living boss within 48 blocks uses its own health history. The stack leaves the vanilla boss overlay in place and stops at the top of the screen.

See [System settings](SYSTEM.md) for input, XP and power sources.
