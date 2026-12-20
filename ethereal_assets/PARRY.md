# Parry animations · v0.0.5 handoff

[Five normal guard styles](shared/previews/parry.gif) · [Annaza in both phases](black_death/annaza/previews/parry.gif)

The previews run at half speed and pause briefly between examples. Each shows the Ethereal deflecting a strike, then the player deflecting the Ethereal's attack. The bar marks contact. The runtime clock remains 20 local ticks per second at normal speed.

## Normal roster

Stage the updated motion.json files through shared/stage.py and refresh the host clip durations from each manifest. Run shared/catalog.py after rebuilding any normal model's animations. It applies shared/animations/parry.py to each rig, including the secondary armor, wing, throat or floating parts present on that variant. Run python3 shared/verify_parries.py from ethereal_assets to verify the clips.

| Archetype | parry duration | Contact | Redirect | Recovery | Motion |
| --- | ---: | ---: | ---: | ---: | --- |
| Humanoid | 15 | 5 | 7 | 10 | Sweep the lead forearm across the core |
| Quadruped | 14 | 5 | 7 | 9 | Twist the armored brow into the strike, tail counterbalances |
| Hunter | 11 | 3 | 5 | 7 | Scissor the blades and pivot clear |
| Heavy | 22 | 8 | 11 | 15 | Plant both fists and force the blow outward |
| Avian | 13 | 4 | 6 | 9 | Fold the wings forward and flare apart |

* **Player succeeds.** Use parried on the final deflected contact in Ethereal.deflected, where ascension-v0.0.5 currently plays hurt. Enter at zero, catch at tick 1, recoil at 3, recover at 5 and return to idle at 7. Keep the existing seven-tick stagger, counter eligibility, sounds and particles. For special moves blend from the interrupted pose over the first tick. The Avian example is grounded. Blend airborne birds back to flight.
* **Ethereal defends.** Use parry only if the gameplay controller separately chooses a guard. Begin before the expected hit or enter at the contact tick when resolving it immediately. This clip grants no immunity, counter, AI or damage.
* **Multi-hit moves.** Keep the original clock and skip the full seven-tick stagger on intermediate contacts. A host that already supplies a spark and clang should dispatch them once.

All new clips have empty impact arrays. The parry object contains local visual markers. Existing Skeleton readers ignore these extra fields. Read the metadata from the manifests during import or from the raw motion file. Keep the host authoritative about eligibility, including the current gold contact requirement.

## Annaza

Use the same clip identifiers on both meshes. Choose by phase and by which blade was knocked away. The boss has ten dedicated additions alongside his existing Rejection stance, deflections, counter and parry_reaction. His combat.json contains the parry object, clash sound and spark socket for each new clip.

| Situation | Phase I | Phase II |
| --- | --- | --- |
| Annaza turns a blow | parry · 17 ticks, catch 5 | phase_two_parry · 12 ticks, catch 3 |
| Player redirects his right blade | parried · 6 ticks | phase_two_parried · 6 ticks |
| Player redirects his left blade | parried_left · 6 ticks | phase_two_parried_left · 6 ticks |

For an interrupted strike use HighEthereal.onDeflect and respect stagger resistance. Play the side-specific six-tick pose during the existing recovery, blending from the actual interrupted wrist position. If Annaza catches a blow himself, Phase I braces his short sword against the long one before peeling away. Phase II drops under the line and beats the weapon outward with the long blade. Any riposte must be a separate action with its own warning. Keep fatal red strikes unparryable.

### Final Verdict

When a player parries one of the four alternating contacts and the combo continues, select the corresponding pose override only. Drive it with the current Final Verdict age minus the contact tick. Keep the original action, root motion, next warning, hit eligibility and age running. Avoid sampling the canceled blade sweep for damage. Do not replay the original strike sound over the deflection. Resume the source pose at the last frame and clear the override on cancellation.

| Override | Sword | Start | Rejoin |
| --- | --- | ---: | ---: |
| verdict_bind_1 | Left | 18 | 22 |
| verdict_bind_2 | Right | 24 | 28 |
| verdict_bind_3 | Left | 30 | 34 |
| verdict_bind_4 | Right | 36 | 40 |

The first and last pose of each override match the underlying combination exactly. Use the existing local animation clock during time dilation. Register the extended Annaza sound bank and use the override blade track for fire. This branch supplies assets only. Integration and live Forge playback remain with the gameplay project.
