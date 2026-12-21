# Project: Ascension settings

Stop the game before editing config/projecthollow.cfg. Keep dungeonDimension aligned on the client and server. Server combat and progression are authoritative.

| Key | Default | Meaning |
|---|---|---|
| general.dungeonDimension | 88 | Shared dungeon dimension. Set once before world creation |
| general.gateFrequency | 160 | One roll in this many new Overworld chunks. Unsuitable surfaces fail |
| general.buildColumns | 64 | Maximum columns per tick across pending Gates. Also limited to one chunk group per tick |
| general.idleSeconds | 300 | Delay before releasing the parsed layout of an unoccupied instance |
| artifactloot.FIGHT / ELITE / CACHE / BOSS | 15 / 55 / 75 / 100 | One shared roll on room clearance or cache discovery, in percent |
| artifactloot.upgrade | 20 | Elite or boss chance of a one-tier upgrade |
| general.gateAnnouncementRadius | 512 | Natural spawn chat radius in blocks, zero disables |
| general.gateHudRadius | 160 | Search radius for the nearest loaded Gate, 32–512 blocks |
| general.extraThreat | 2 | Additional budget per two Gate tiers, zero restores the old budget |
| general.baseThreat | 2 | Starting pack budget |
| general.rankThreat | 2 | Budget added for each step above F |
| general.lootBase | 1 | Diamonds per clear plus the zero-based Gate rank, shared once |
| general.allowSummons / summonLimit | true / 2 | Additional Rotwalkers per instance |
| monsters.ID | per species | Health, damage, armor, speed and knockbackResistance (0–1) |
| monsterxp | per registry ID | Direct System XP for eligible contributors |
| essence | 25 / 1.5 / 3 / 200 | baseXP, exponent, points and levelCap |
| essence.normal / boss / gate | per rank | Creature, boss and completion XP. Plus uses p |
| essence.annaza | 52000 | Separate kill XP |
| stones.essence_[boss_]rank | per item | gold, chance, minimum and maximum |
| essenceaudio.ID | per cue | volume, cooldown ticks and audible distance up to 16 blocks |
| general.vfxQuality | HIGH | LOW, HIGH or ULTRA |
| general.vfxShaders | true | Permit GLSL programs where supported |
| general.palaceColumns | 96 | Sanctuary survey or placement columns per tick |
| general.judgeHealth | 1200 | Annaza maximum health subject to attribute limits |

For a Gate of tier t from 0 to 5, pack budget is baseThreat + t × rankThreat + extraThreat × (1 + floor(t / 2)). Each monster costs its own tier plus one. Selection stops at 12 or when nothing fits. A separate boss roll uses available family ranks from the Gate tier through three tiers higher, capped at D for Ashjaw and D+ for Undead. A D+ Ashjaw Gate uses the Goblin King. Existing plans retain their rolls. Packs split among main-route combat rooms. Optional elites use the strongest ordinary species available through one tier above the Gate. Only the mandatory packs unlock the boss.

Each artifactloot rank key contains an allowed list of catalog IDs. Invalid or out-of-tier IDs are ignored. An empty list means no item from that tier. A boss drops its own Gate tier or one tier higher. An elite can also drop one tier lower. Caches roll at the Gate tier or one below. Ordinary packs roll at the Gate tier or up to two lower. The minimum is F. D+ can reach C. No current Gate can roll C+ or higher. The design-specific bonus, penalty and flawless rates are configured separately in [the catalog](ARTIFACTS.md).

Boss bars load from assets/projecthollow/boss_bars.json and can be overridden by a resource pack. Keys are registry paths. Set fill and frame as #RRGGBB, width and height in scaled pixels, facets from 0 to 4, animated as a boolean and texture to an optional resource location for the transparent frame overlay. Each tracked, living boss within 48 blocks uses its own health history. The stack leaves the vanilla boss overlay in place and stops at the top of the screen.

See [System settings](SYSTEM.md) for input, XP and power sources.

## Generation and saved state

The Overworld seed, packed Gate coordinates and Gate tier seed the graph. The main path uses 26-block socket spacing, moves south or sideways and grows by one room per rank. Side sockets lead to elite rooms and possible treasure. Ashjaw pits use elliptical boundaries with log supports. Legion naves use cross-shaped footprints and tiered vaults. Connectors bridge one-block elevation changes with a slab. The server saves a sorted column cursor and resumes from it after interruption. The existing sanctuary has its own builder.

One construction job advances at a time, capped at one chunk group and 64 columns per tick by default. The builder checks a soft three-millisecond deadline between columns. Chunk loading or a single lighting operation can exceed it. The queue pauses when nobody is waiting. The dimension keeps no permanent tickets. Idle retirement preserves layout, guards, timer, rewards and return points for later visits. Occupied instances and loaded active guards prevent retirement.
