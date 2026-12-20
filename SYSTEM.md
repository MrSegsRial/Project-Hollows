# The System · Phase 1.1

This branch starts at `crimson-vfx-foundation` (11b191e). Install the same `0.0.6-system.1.1` development jar on client and server, replacing any other Project Hollow jar in a test instance. It targets Forge 14.23.5.2860, Minecraft 1.12.2, Java 8 and LWJGL 2. The protocol has its own version so unrelated 0.0.6 builds cannot join by accident. This branch does not include the separate GeckoLib or Petra branches.

## Play

Die once and respawn. Aim at **Enter** and left-click. The notification can also be dismissed. **K** toggles the System after awakening. Rebind **Toggle System** under Options → Controls → Project Hollow. Turn the camera to move the crosshair across the panel. Left-click selects, right-click goes back or closes the root. The panel sits to the right at eye height. Turn horizontally toward it even if you were looking straight up or down. Settings lets you switch sides for the next opening. Walking carries the panel with you. Looking away or changing pages leaves its heading fixed. Close and reopen to place it again. The world keeps running. Keep the HUD enabled and find a safe place to read.

Status shows level, XP, available points and five attributes. Aim at a plus to spend one point. Allocations persist without changing combat balance. Settings saves Low, High or Ultra locally in `config/hollow-system-client.cfg`. Skills, Quests, Titles and Inventory are placeholders. Use the normal inventory key for Minecraft items.

## State and protocol

* PlayerSystem handles the server respawn event. A return from the End is excluded. The first death respawn flips the locked profile once. Login, subsequent death and dimension changes synchronize the profile without replaying the introduction. Forge copies the PlayerPersisted subcompound during player replacement. HollowSystem sits alongside the existing biology tag and is saved with the individual player. Class and title identifiers start empty.
* Snapshot (9) carries NBT and a one-time welcome flag only to the owner. Allocate (10) carries a stat index and the observed revision. The sender's connection supplies the player. Its server thread checks the player is current, alive and connected, then verifies awakening, index, revision and point balance. Each accepted mutation advances the revision. Concurrent clicks against one revision spend at most one point. The client waits for the new snapshot. No client XP, level, target UUID or cost is trusted.
* The next level requires `floor(baseXP × level^exponent)` with defaults 100 and 1.65. The first thresholds are 100, 313 and 612. The server clamps the exponent to 1–4, caps thresholds at one billion and uses a long accumulator. Level 10,000 is the ceiling. Each level grants three points by default. The server recalculates thresholds on restore, retaining level, XP and allocations. Excess XP carries into further levels. Clients display the server threshold. In projecthollow.cfg, use system.baseXP, exponent, points and convertOrbs. The old xpStep and orbXP keys are ignored. Vanilla orb conversion now defaults off, including on upgraded saves. Enable convertOrbs only if you also want orb XP before Mending.
* Operators (permission level 2) can run `/phsystem <player> inspect`, `/phsystem <player> awaken`, `/phsystem <player> xp 150` or `/phsystem <player> levels 2`. Awakening is permanent. The development override skips the death requirement. Levels advances to the next threshold for each level requested, up to 100 at a time. Use a fresh profile to test natural awakening.

## Monster rewards

The monsterxp category of projecthollow.cfg uses quoted registry names for vanilla and modded monsters, and individual species IDs for the 30 ordinary Ethereals. Add an integer key such as `I:"minecraft:husk"=32` then restart. Zero disables a reward. Other hostile mobs default to 25 and other HighEthereals to 500. Annaza has her own projecthollow:annaza entry at 4,000. The ordinary defaults are provisional high D to low C values. Low-health avians yield 120–130, humanoids 145–155, fast hunters 155–165, quadrupeds 165–175 and high-health heavies 210–220. Irradiant hunters rate higher for their 9/16 damage. The 170 HP Nilak heavy tops the range.

MonsterXP tracks post-mitigation LivingDamageEvent amounts up to remaining HP by monster and player UUID. The default minimumDamage is one HP in total. A gap over participationTicks (600 ticks by default) resets that player's contribution. Server-only records expire and are not saved across restarts. The attacker must be awakened and the true source of the damage. Future projectiles and abilities should supply their player owner via DamageSource.getTrueSource(). Do not separately grant kill XP.

Forge 2860 fires LivingDropsEvent after the death veto. The server consumes the ledger once, even when drops are canceled. Eligible online non-spectators in the same world share equally, including contributors who did not land the final blow. No proximity credit is given. Ascending UUID order receives any leftover points, one each. For 25 XP, three players receive 9, 8 and 8. No redistribution occurs for a capped recipient.

## Client implementation

SystemClient keeps the mouse grabbed. It uses Forge mouse cancellation and clears held attack and use bindings during interaction. Only opening captures yaw. The center is offset by 59% of the horizontal half-view angle. Pitch is anchored at zero. PanelSpace intersects the center ray with the plane at z = −1 in anchor space. With angular offsets h and v, the local hit is (tan h, tan v / cos h) divided by the projection scale with vertical bob removed. Hologram uses the same angles, aspect ratio, configured FOV and bob for its perspective projection. Drawing and picking share each button rectangle. Use the page enum and content renderer to add modules, then route their selections to validated requests.

The fixed-function renderer draws after the HUD and restores the GL matrices and attributes. A glyph atlas and advances are generated once using Java's logical SansSerif. Profile labels are refreshed on snapshots. Low draws translucent panels and type. High adds glow, moving edge lights, scanlines, noise and short arcs. Ultra increases noise and runs the DynamicStrip electrical trace continuously. All paths are shader-free. The supplied 1.5-second Opus clip was transcoded to Vorbis and registered as projecthollow:system.open. Page entry starts the local sound and materialization together. A 450 ms debounce filters rapid changes. The introduction completes its text reveal at 1.2 seconds. No audio is triggered by a draw call.

## Future power sources

The contracts in `hollow.api.Powers` are intentionally separate from SystemProfile. There is no single player element. Build a server-side Context from the current loadout and innate grants whenever activation is requested.

| Contract | Responsibility |
| --- | --- |
| Source | Namespaced definition ID, stable instance UUID, origin and independent lists of attributes, modifiers and abilities |
| Attribute | Namespaced attribute ID and numeric contribution. Several positive elemental affinities can coexist. |
| Modifier | Independent ID, target attribute, operation and magnitude. Resolve in the owning source's scope. |
| Ability | Namespaced skill ID, activation predicate, cooldown ticks and costs keyed by resource ID |
| Context | Granting source, active sources, resource balances and cooldown lookup |
| Requirement | Compose predicates with and / or. Restrict affinity checks to the granting item when needed. |

Use SYSTEM for innate grants, EQUIPMENT for a W-Engine, Drive Disc or technological device, and WEAPON for a weapon's own skills. A locked System must not implicitly disable other origins. A weapon can require its own fire affinity with `Powers.has(fire, true)`, accept fire or ice from any active source with `Powers.has(fire, false).or(Powers.has(ice, false))`, or require both with `and`. Custom predicates can check origin, class, level or equipment rules through a server-owned context implementation.

When adding gameplay, key cooldowns by owner, source instance and ability ID. Preserve instance IDs across save and equip cycles to avoid resetting cooldowns. Resolve the actual granting source, verify ownership and requirements, validate finite modifiers and nonnegative costs, then debit resources and start cooldowns atomically on the server. Remove contributions when a source leaves the loadout. No gear, elemental combat, casting, resource economy or cooldown execution ships in this phase.

## Phase 1.1 verification

Use Java 8 and `bash gradlew clean build`. Use the reobfuscated jar in build/libs. Keep verification sources out of the shipped jar.

Three Minecraft clients joined a loopback dedicated Forge server. A temporary server harness spawned four zombies and applied server damage with a player-owned arrow first and melee for the remaining hits. It replayed each drops event once. These are XP deltas, with A, B and C in connection order.

| Damage order | A | B | C | Duplicate payout |
| --- | ---: | ---: | ---: | ---: |
| A | 25 | 0 | 0 | 0 |
| A, B | 13 | 12 | 0 | 0 |
| B, A | 13 | 12 | 0 | 0 |
| A, B, C | 9 | 8 | 8 | 0 |

A further 10,000 XP for C reached level 8 with 2,175 XP and 21 points. Reading the server's compressed player saves through SystemProfile.restore recovered those values and A and B's separate balances of 60 and 32. Two older saved profiles kept levels 2 and 3 and their points while their thresholds changed from 125 and 150 to 313 and 612. The migration test also checks nonzero XP.

PanelSpaceTest checks the center ray at up, down and level pitch, both sides, three FOVs and four aspect ratios. For a live test temporarily include verification/system/SystemGallery.java in a disposable client build. The harness sets camera angles and posts mouse events, modifies settings and creates a test world. It is excluded from release builds. Earlier screenshots and results in docs/system and verification/system/results.txt show Phase I.

In the 1.1 gallery, [eye-level placement](docs/system/side.png) left the center clear. Opening at −90°, +90° and 0° pitch returned the same anchor yaw (74.629234° at that heading). Synthetic clicks selected Enter, Status and [Strength](docs/system/side-status.png), then returned to Home and closed. The test granted 170 System XP and spawned a separate 170 XP orb. The resulting 70/313 at level 2 confirmed that the orb added no System XP.
