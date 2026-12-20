# The System · Phase 1.1

The release combines Phase 1.1 with Crimson Ascension. Install the same 0.0.7 JAR on both sides using Forge 14.23.5.2860, Minecraft 1.12.2 and Java 8. See [installation](INSTALL.md).

## Play

After your first death, respawn and aim at **Enter**. **K** toggles the System. Settings cycles the next opening between Right, Left and Center. The panel stays where you opened it, even when walking, turning or changing pages. You can read and select from either side. Close and reopen to reposition. In first person, look level to see it after opening while looking up or down. In third person the camera orbits the player, so aim with the center of the view.

**Left click selects and attacks at the same time.** Minecraft still processes both press and release, even over a button. A target or block within normal reach can be hit while navigating. Right click goes back or closes the root. The server still validates damage and stat allocation. A solid block between the camera and button prevents selection.

Status shows level, XP, available points and six attributes. Aim at a stat label for details. Stage points with plus and minus, then confirm or cancel. See [Attributes](ATTRIBUTES.md) for combat and migration. Settings saves Low, High or Ultra locally in `config/hollow-system-client.cfg`. Skills, Quests, Titles and Inventory are placeholders. Use the normal inventory key for Minecraft items.

## State and protocol

* PlayerSystem handles the server respawn event. A return from the End is excluded. The first death respawn flips the locked profile once. Login, subsequent death and dimension changes synchronize the profile without replaying the introduction. Forge copies the PlayerPersisted subcompound during player replacement. HollowSystem sits alongside the existing biology tag and is saved with the individual player. Class and title identifiers start empty.
* Snapshot (9) carries NBT and a one-time welcome flag only to the owner. Allocate (10) carries six signed 32-bit deltas and the observed revision. The sender's connection supplies the player. Its server thread checks the player is current, alive and connected, then verifies awakening, index, revision and point balance. Each accepted mutation advances the revision. Concurrent clicks against one revision commit at most one batch. The client waits for the new snapshot. No client XP, level, target UUID or cost is trusted.
* The next level requires `floor(baseXP × level^exponent)` with defaults 100 and 1.65. The first thresholds are 100, 313 and 612. The server clamps the exponent to 1–4, caps thresholds at one billion and uses a long accumulator. Level 10,000 is the ceiling. Each level grants five points by default. The server recalculates thresholds on restore, retaining level, XP and allocations. Excess XP carries into further levels. Clients display the server threshold. In projecthollow.cfg, use system.baseXP, exponent, points and convertOrbs. The old xpStep and orbXP keys are ignored. Vanilla orb conversion now defaults off, including on upgraded saves. Enable convertOrbs only if you also want orb XP before Mending.
* Operators with permission level 2 can read a profile using `/phsystem <player> inspect`. The release removes development overrides for awakening, levels and XP.

## Monster rewards

The monsterxp category of projecthollow.cfg uses quoted registry names for vanilla and modded monsters, and individual species IDs for the 30 ordinary Ethereals. Add an integer key such as `I:"minecraft:husk"=32` then restart. Zero disables a reward. Other hostile mobs default to 25 and other HighEthereals to 500. Annaza has her own projecthollow:annaza entry at 4,000. The ordinary defaults are provisional high D to low C values. Low-health avians yield 120–130, humanoids 145–155, fast hunters 155–165, quadrupeds 165–175 and high-health heavies 210–220. Irradiant hunters rate higher for their 9/16 damage. The 170 HP Nilak heavy tops the range.

MonsterXP tracks post-mitigation LivingDamageEvent amounts up to remaining HP by monster and player UUID. The default minimumDamage is one HP in total. A gap over participationTicks (600 ticks by default) resets that player's contribution. Server-only records expire and are not saved across restarts. The attacker must be awakened and the true source of the damage. Future projectiles and abilities should supply their player owner via DamageSource.getTrueSource(). Do not separately grant kill XP.

Forge 2860 fires LivingDropsEvent after the death veto. The server consumes the ledger once, even when drops are canceled. Eligible online non-spectators in the same world share equally, including contributors who did not land the final blow. No proximity credit is given. Ascending UUID order receives any leftover points, one each. For 25 XP, three players receive 9, 8 and 8. No redistribution occurs for a capped recipient.

## Client implementation

The client uses RenderWorldLastEvent. The interpolated render entity origin plus the inverse modelview gives the camera in world coordinates, including third-person camera collision and front-view reversal. The opening plane sits 2.35 blocks along the camera axis, horizontal at eye height in first person. Its size and lateral offset come from the opening projection. Settings writes display.position in config/hollow-system-client.cfg as LEFT, CENTER or RIGHT, inheriting the old left flag when absent. No world entity or placement packet exists.

The view center ray intersects the fixed plane. Projecting the hit onto the local right and up axes gives button coordinates after scaling, back-face reversal and vertical drift correction. Picking is limited to 12 blocks. A block ray check runs only on panel hits. Drawing and picking share layout rectangles. The render pass reuses the active world projection, matrices and a direct buffer. Depth testing stays on, depth writes stay off, and the modelview, attributes and active texture unit are restored in a finally block.

A glyph atlas and advances are generated once using Java's logical SansSerif. Profile labels are refreshed on snapshots. Low draws translucent panels and type. High adds glow, moving edge lights, scanlines, noise and short arcs. Ultra increases noise and runs the DynamicStrip electrical trace continuously. All paths are shader-free. The supplied 1.5-second Opus clip was transcoded to Vorbis and registered as projecthollow:system.open. Page entry starts the local sound and materialization together. A 450 ms debounce filters rapid changes. The introduction completes its text reveal at 1.2 seconds. No audio is triggered by a draw call.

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

PanelSpaceTest covers three camera modes, five pitches, three opening positions, three FOVs and four aspect ratios, plus translation, back-side picking, range and parallel rays. For a live test, include verification/system as an extra Java source directory only in a disposable client build. Run at 1152×810 with a fresh client configuration. The harness creates an integrated world, triggers awakening, changes view settings and posts mouse events. The older progression and dimension-change harness is in verification/progression. Run each separately. Both are excluded from distribution.

In the 1.1 gallery, [eye-level placement](docs/system/side.png) left the center clear. Opening at −90°, +90° and 0° pitch returned the same anchor yaw (74.629234° at that heading). Synthetic clicks selected Enter, Status and [Strength](docs/system/side-status.png), then returned to Home and closed. The test granted 170 System XP and spawned a separate 170 XP orb. The resulting 70/313 at level 2 confirmed that the orb added no System XP.

## World-space verification

The client fix keeps the 0.0.7 network version. Use the patched JAR in place of the original client JAR. The server can remain on 0.0.7.

In an integrated Forge world at 1152×810, the gallery opened the panel nine times. Each camera ran GUI scales 1, 2 and 3 paired with Left/Low, Center/High and Right/Ultra respectively. Every run picked Status and returned to Home with the same anchor. The harness posted a Forge left press and forwarded an uncancelled press to the vanilla attack binding. Status opened and the server's target went from 10 to 9 HP. Moving the player one block toward the panel reduced the ray distance from 2.35 to 1.35 blocks. This was automated input on software GL. No hardware frame-rate claim is implied.

[First person](docs/system/world/2-open.png) · [Rear](docs/system/world/3-open.png) · [Front](docs/system/world/8-open.png) · [Front aim](docs/system/world/8-aim.png) · [Attack target](docs/system/world/9-target.png) · [Checks](docs/system/world/checks.txt)
