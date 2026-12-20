# Crimson Ascension and The System 1.1

Install one copy of `projecthollow-0.0.7-crimson.1.jar` on both ends of a backed-up Minecraft 1.12.2 test world with Forge 14.23.5.2860 and Java 8. Remove older Project Hollow jars from that instance. The network version must match. No separate asset pack, GeckoLib or Petra branch is required.

The base is dev/system-foundation at 97d2f7d. The selective Annaza import comes from ethereal-asset-development at c7e94f7. The System retains its existing packets, first-death awakening, persistent profile, side preference, polynomial progression and independent power-source interfaces. See [SYSTEM.md](SYSTEM.md) and [CONFIG.md](CONFIG.md). After awakening, K toggles the panel. Aim and left click to select. Right click goes back.

For a test fight use `/hollow encounter test ~ ~ ~8` on clear, loaded, level ground outside a palace with operator permission. Check `/hollow encounter inspect`. Half health triggers transformation automatically. Operators can also use `/hollow encounter phase`. Use a disposable world because the encounter is lethal.

## Runtime

* Annaza is peak A+ and the Twin Cursed Blades are A+. Neither label adds a multiplier. Physical damage uses named action tuning. The existing Phase II values still apply. Ranged, pillar, wave and burn values have separate settings.
* JudgeRig loads 89 clips and 75 physical strike markers. Server selection uses phase, reach, recent actions, cooldowns, clearance and permitted chains. Root movement uses successive curve differences with floor and collision checks. Unsafe landings return to recovery. Rejection uses a hold or the Phase II window at 2–5. A successful Phase II redirection leads into the four-hit counter.
* Physical contacts use half-tick edge samples at authored impacts. Verdict runs 94 ticks. Bind starts at 18, 24, 30 and 36 rejoin the parent at 22, 28, 34 and 40. The spin lands at 46. Disappearance spans 54–59. Fatal hits at 67 and 86 precede a separate cross at 87. A successful parry consumes that player's contact. The parent clock continues.
* CrimsonField owns detached hazards and tracks recipients per cast. It excludes blade contacts at overlapping launch, cancels pending warnings on interruption, and clears on transformation, death or removal. Released casts can survive action exit. Entity metadata carries sequence, local clock and snapshots of positions and directions. Clients never resolve damage. Reloaded fights discard transient casts and resume from idle unless dying.
* JudgeRender keeps the three body passes and switches mesh and lights at 42. Flow uses posed sword sockets, bounded world-space history, additive strips and GLSL or fixed colors. Pose changes, action sequences, teleports and time gaps discard old trails. Only drawn replacement trails suppress matching legacy effects. LOW, HIGH and ULTRA cap sword subdivisions at 16, 48 and 96, further limited by config. LOW uses six rows versus ten. Reused buffers bound geometry storage. Socket transformations and the inherited skeleton sampler still allocate.
* The existing monsterxp entry projecthollow:annaza supplies 4,000 XP by default. No payout is attached to animation completion.

## Forge verification

[Filtered server and client logs](docs/unified/forge.txt) include the two-client encounter, frame samples and restart probes. The recordings are live Minecraft framebuffers. The two clients use separate working directories on the same machine. The development harness schedules actions, positions players, triggers parries and cancels incoming boss damage at LivingDamageEvent. Fire and knockback may still occur. The test measures contact events and progression, not survival difficulty.

![Dominion](docs/unified/dominion.png)
![System during combat](docs/unified/system.png)
![Barrage](docs/unified/barrage.png)

Both clients reported Phase I Dominion and Twin, transformation, Burning Judgement, Phase II Verdict, Dominion, Barrage and death. Their first observed local ages differed with render sampling. The cross remained active on the next action. No duplicate combination of attacker, server tick, player and amount occurred among 22 logged contacts. This does not exhaustively test every intersection. Both clients went from Home to Status to closed using the panel methods. A secondary boss was removed during the run. A separate interruption removed 15 pending warnings.

Both awakened contributors advanced from level 1 to level 4, 975 XP and nine points. Replaying the drops event left the total at 4,000. After dedicated restart both profiles restored those exact values. A second kill with one contributor advanced Fighter to level 7, 646 XP and 18 points. Observer stayed at level 4, 975 XP and nine points.

## Frame timing

Two concurrent local clients, software GL, two-chunk view distance, no screenshot writes during the measurement. Each row gives mean milliseconds between render-end callbacks for Dominion ages 16–50, excluding gaps between casts. The counts are intervals. Different camera angles, client load and small samples prevent a controlled comparison of presets. The LOW client used an intentionally invalid flow.frag resource override and logged fixed pipeline fallback. HIGH linked Flow. A separate restart used ULTRA.

| Client | One boss | Two bosses, first cast | Two bosses, second cast |
|---|---:|---:|---:|
| HIGH | 81.5 (25) | 105.5 (14) | 83.3 (16) |
| LOW fallback | 48.1 (27) | 81.4 (18) | 70.2 (19) |

## Reproduction

Use Gradle 4.9 and Java 8 with the ForgeGradle dependencies available. Run `gradle clean build` for the reobfuscated distribution. The verification sources must stay outside main. For a separate development run add verification/unified to the main Java source set using a temporary Gradle init script. Launch a local dedicated flat world on port 25573 and two development clients with distinct identities, Observer first. Only use throwaway saves. The harness kills both players to trigger awakening. An empty record file in the observer working directory enables PNG capture into an existing /tmp/filmca directory. For the restart check, stop the server and create an empty restart-probe file in its working directory before reconnecting the same accounts. For shader failure use a test resource pack overriding assets/projecthollow/shaders/flow.frag with invalid GLSL on the second client only. Remove the init script and run a clean build before distributing.

## Bind verification and remaining limits

The first recording caught binds 1 and 2. Later cuts missed. An initial restart probe also started with stale facing. The final probe explicitly aims the boss and positions Fighter on each sampled edge with a sword. Normal Parry.begin calls without cooldown resets produced binds at 18, 24, 30 and 36. Server logs confirm rejoin at 22, 28, 34 and 40. That run returned to recovery after the hidden interval. The uninterrupted finisher and persistent cross were observed separately in the original two-player run. That earlier run supplies the video and timing samples, before the final facing, guard blend, warning and ignition adjustments. The video is silent, with 95 source captures over 20.56 seconds. Dropped frames are visible.

![Final Verdict on the ULTRA client](docs/unified/verdict.png)

The development build passed 43 automated tests. A late-tracker test reconstructs a live cross from a snapshot. A fresh connection halfway through transformation, simultaneous parries from two players, all four wall-constrained landings and manual movement and combat input after closing the panel still need live coverage. The clients were run from ForgeGradle development classes. The final reobfuscated jar was inspected separately.

Flow is a bounded procedural adaptation. Secondary smoke, fracture, afterimage, impact and dissolve layers do not have full reference parity. The pose blend targets a cached phase guard. Selection uses reach estimates and does not predict every swept contact. Tight geometry can cancel movement early. Full survival balance, sustained frame pacing on hardware GPUs and compatibility with third-party shader packs remain unverified.
