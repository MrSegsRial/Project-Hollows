# Essence of Power • Forge 1.12.2 / Java 8

Install projectascension-0.0.9.1.jar in place of the old Project Ascension JAR on both peers with the existing GeckoLib dependency. Back up the world and config directory first. This branch starts at 694042d. No integration merge, container fixes, encounter hooks, crafting or shop purchases are included.

## Progression and migration

Forge category `essence` sets baseXP 25, exponent 1.5, levelCap 200 and points 3. These replace the previous system keys without overwriting them. Saved levels through the old 10,000 ceiling and invested and unspent points stay intact. On server restore, already-earned progress carries into the new thresholds, granting three points per newly crossed level. Players already above cap retain their level. Progress beyond the cap stays banked up to one billion XP. New grants stop at cap.

`MonsterXP.reward("D+", true)` reads the configured kill award. Categories essence.normal, essence.boss and essence.gate each have 18 keys (p denotes plus). The 22 roster entries resolve their individual rank and boss flag at startup. The old roster-specific monsterxp overrides are superseded. Vanilla and fallback rewards still use monsterxp. Annaza has a separate essence.annaza reward. Existing server damage ledger splits combat XP among qualifying participants. Never pay roster XP again in AI code.

After a successful Gate completion, call `MonsterXP.completeGate(player, "F+")` once per eligible participant on the server thread, behind the run's completion guard. Pass canonical rank text. Returns false for no grant. No party lookup or deduplication of Gate IDs happens here. The default F monster gives 25 XP, an F boss 200 and completion 100. D and D+ bosses give 1000 and 1520. At level 199 the next level takes about 70k XP, versus 6500 per SSS+ normal and 52000 per boss.

The new rolls file is config/ascension-artifacts-091.json. First boot seeds it from ascension/artifacts.json. The previous ascension-artifacts.json remains untouched and inactive. Port custom pool, flawless or range overrides by matching id before deployment and restart. No stored rolls are rewritten. Existing validation accepts old magnitudes. Keep the same IDs. Authored ranges live in artifacts/catalog.py. The attribute registry remains cached. Default primary and HP/armor ceilings are 1M. Excess health over 1024 uses the existing reserve. Movement caps at 1.6x, attack speed at 2x, damage at 10x before critical, dash at a one-second minimum, and mitigation leaves at least 5% damage. Very high armor reaches this floor. These safeguards do not establish competitive balance.

## Loot and Gold

All API calls belong on the server thread. At a legitimate defeat, use either `Stones.roll(r.rank, r.boss, bossDisplayName, world.rand)` to obtain a stack for your loot list or `Stones.award(player, r.rank, r.boss, bossDisplayName)` for direct delivery with vanilla inventory fallback. Call once behind a defeat guard. Never use Gate rank. Normal misses return ItemStack.EMPTY. Boss names must be nonblank, at most 96 characters. The name persists as Essence.Engraving on the item, appears in its display name and tooltip, and separates stacks by boss. Use Stones.engraving(stack) to read it. Boss misses still award one. Configure stones.essence_[boss_]rank under the Forge config with gold, chance (0–100), minimum and maximum (1–64). Example test command follows.

    /give @p projecthollow:essence_boss_dp 1

Replace the final argument with the desired count. Registry suffix dp means D+, not D.

Gold.balance(player) reads the signed long under PlayerPersisted / EssenceGold. Gold.credit(player,positiveLong) and Gold.spend(player,positiveLong) return false without mutation on invalid amount, insufficient funds or overflow. Use live players only. Check capacity, materials and purchase eligibility first, debit once and compensate if delivery fails. Credit once behind your own reward guard. Operator level 2 commands are /phgold PLAYER and /phgold PLAYER give|take|set AMOUNT.

Awaken, press K, select Shop, browse stacks, adjust quantity or choose All, review and confirm. Refresh after external inventory changes. Creative and spectator sales are disabled. Packet 12 carries only a server quote token, slot and count. A new quote replaces the previous one. Sale consumes the token before validating the original stack, current inventory and funds. Request zero with slot -1 and count zero opens or refreshes. Quotes never persist. Owner-only System snapshots carry gold and optional shop data. Inventory scans occur only at quote time. Rate-limited or stale packets are ignored. Refresh if a reply was ignored. Add future purchases as independent, server-priced actions.

## Audio hooks

Use `EssenceAudio.play(mob,"ashjaw_detect")` or `EssenceAudio.playAt(emitter,"crypt_chains",x,y,z)` on the server. The latter uses absolute world coordinates, with emitter identity for cooldowns. Both return true if at least one sound packet was sent. EssenceAudio.ids() lists keys. See src/main/resources/ascension/audio.json for all durations, paths and settings, and essence/LICENSE.md for provenance. The registry prefix is projecthollow:essence. with the short key appended. Each cue randomly selects one of two mono Vorbis assets. Pitch varies from 0.94 to 1.06. Forge category essenceaudio.KEY controls per-source cooldown ticks, gain and linear falloff radius (1–16 blocks). Listener budget is 12 starts per second with at least eight seconds between ambience starts. Use one emitter per room. No continuous loops.

| Trigger | Suggested short keys |
| --- | --- |
| Idle, occasionally after 5–12 seconds | ashjaw_breath, ashjaw_mutter, hollowborn_groan, hollowborn_rattle |
| First target acquisition | ashjaw_detect or hollowborn_detect, boss roster id plus _cry |
| Windup and swing | family prefix ashjaw_ or hollowborn_ plus attack, then ashjaw_swing or hollowborn_spectral |
| Contact, injury and death | family prefix plus impact, hurt or death. Play impact once per strike |
| Spell and bow | family prefix plus cast, draw or release at the matching action marker |
| Ground contact | family prefix plus step or boss roster id plus _stomp |
| King | unyielding_king_phase and unyielding_king_signature at the major animation beats |
| Annaza optional | annaza_blade, annaza_crimson, annaza_foot, annaza_telegraph |
| Ashjaw room | tribal_drums, tribal_wind, tribal_chatter, tribal_pebbles |
| Hollowborn room | crypt_draft, crypt_whispers, crypt_chains, crypt_drone, crypt_bones |

Annaza already has step, swing, cut, charge, phase, fire and verdict cues. Use supplements only for otherwise uncovered markers. Avoid doubling the existing soundtrack. Codex 1 owns actual AI/audio triggers, Gate completion and drop calls. No shared AI, dungeon generation, VFX or inventory container edits are required by this patch.
