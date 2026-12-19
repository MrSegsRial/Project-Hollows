# The Death Judge

Annaza is the only Ethereal native to this sanctuary. His twin blades retain his swordsmanship. He has no dialogue. He is a Black Death Ethereal with his own registered entity, rig and encounter record. No unique progression loot has been assigned.

![Phase I](docs/judge/phase1.png)

## Set up the palace

1. Back up the save. Use a fresh Superflat grass Overworld on Normal for the first test. Set the view distance to at least six chunks. Use operator level 2 or cheats.
2. Stand at the center of a clear area 121 blocks across. Run `/hollow encounter spawn annaza` once. Fly several blocks up immediately to clear the new floor and stay near the center. The Torii faces south.
3. Check `/hollow encounter status`. The survey and construction each visit 14,641 columns. At 96 per tick the two passes need at least 15.3 seconds at 20 TPS. A pause reports the position to load or clear. Move away from the center before the boss spawns.
4. Approach in survival with a sword. Leave the 40-block engagement area to disengage. Annaza returns toward his anchor. Crossing the Hollow boundary is unrestricted.

The new floor covers your original feet level. The survey accepts full grass, dirt, stone, sand, gravel or hardened clay surfaces with up to four blocks of relief. Reserve clear space through 26 blocks above the new floor. The site must be isolated from Hollows, at least 256 blocks from another sanctuary and inside the border. Check land ownership yourself. A flat player-built lawn can resemble terrain. There is no claim-mod integration or automatic rollback.

The second pass writes into air, pauses at obstructions and tolerates already matching blocks. Saved progress and fixed IDs allow construction to resume when chunks return. A 48-block dueling ring sits between the entrance and the ruined shrine. A successful build creates a radius-96 Black Death Hollow and one Annaza. Ordinary population and conversion exclude Black Death. Defeat is saved. No automatic replacement is scheduled. Avoid Peaceful, which can remove hostile entities.

Generation is opt-in. A future world generator can call `Sanctuary.tryGenerate(WorldServer, BlockPos, Random)` with the desired boss feet position for the rarity roll. The command bypasses rarity. Neither path adds chunk tickets.

![The dueling court in Phase II](docs/judge/court.png)

## Operator tools

| Command | Use |
|---|---|
| `/hollow encounter cancel <hollow_uuid>` | Release a failed survey before construction starts |
| `/hollow encounter test <x> <y> <z>` | Spawn a standalone test boss on clear loaded ground outside the palace |
| `/hollow encounter inspect` | Nearest loaded living judge, health, phase, local tick, active pose and hit ticks |
| `/hollow encounter phase` | Trigger the irreversible transformation for testing |
| `/hollow encounter play <clip>` | Preview a clip without a target. With a live target this starts a real attack. Use final_verdict only in Phase II |
| `/hollow sky <variant>` | Preview irradiant, inverto, petra, cacophony, miasma, nilak or black_death until membership refresh |
| `/hollow sky reset` | Restore membership atmosphere |
| `/hollow profile` | Read server work times, queue length and local spread counters |

## Duel

Read each ring separately. Tap R with a sword facing the attacker on gold. Use Left Alt to evade red. Normal shield blocking remains available between actions. Aim through the chest core for double damage. Avoid attacking into a guard.

| Clip | What to watch |
|---|---|
| twin_crimson | Backstep, crossed swords, lethal lunge |
| execution | Ten local ticks hidden, safe reposition behind the target, fatal cut. Failed landing checks lead to recovery |
| rejection | Stance and hold, weapon deflection, separate counter |
| deaths_embrace | Both blades sweep the surrounding area |
| false_judgement | Feint followed by the real contact |
| crimson_pursuit | Closing strike with a parry opportunity |
| final_verdict | Four contacts, spin, disappearance, Execution and Twin Crimson |

Final Verdict binds cover ticks 35–41, 46–52, 57–63 and 68–74. Each successful deflection changes the pose while the attack clock advances. A perfect dodge slows local action time. Cooldowns are measured in server ticks.

![Phase II](docs/judge/phase2.png)

At half health Judgement permanently changes the fight. Protection drops from 25% to 15% (25% × 0.6). A 20 HP ordinary incoming hit therefore passes 15 HP before the transition and 17 HP after, before other modifiers. Outgoing nonfatal damage doubles and movement increases by half. The second mesh and atmosphere switch at transformation tick 42. The halo and Ether extensions have no collision.

## Sky and atmosphere

The client draws a distant sky and celestial disc behind world geometry, with local fog and particles. Overlap intensity caps at two. The highest variant ordinal wins in the order listed above. Sanctuary status adds the eclipse and ash. Phase II strengthens the corona and adds embers. The renderer uses no external shader or dimension replacement. Vanilla clouds, weather, resource packs and other sky renderers can change the result. See [settings](CONFIG.md) and [verification](TESTS.md).
