# Moving from death-judge-v0.0.6 to Crimson Ascension

Baseline [745fc75](https://github.com/MrSegsRial/Project-Hollows/tree/745fc75a0dd2bfb5eb809fac189267e49ba93724). Import [the staged resources](README.md) together. The existing Gson readers accept the new pose and strike data but ignore the extensions. **Do not deploy as a resource-only replacement.** These changes belong in the gameplay project.

1. Extend JudgeRig.Clip with phase, markers, parry, landing, vfx, selection, allowed_next, projectiles, waves and pillars. Use typed fields or JsonObject for mixed numeric and array markers. Load the material registry and phase_two.persistent. Keep levels.json at the boss root. Merge the new sound registrations and sounds.json. Use the event pitch metadata instead of randomizing every cue by ±2%.
2. Replace Annaza.DAMAGE index assumptions with explicit per-ID tuning. Unknown IDs currently hit for zero. Keep empty strike arrays harmless. Gate red fatal hits on the recorded fatal flag. Never inherit that flag for a warning or terrain effect. Configure separate projectile, wave and pillar contacts. Decide burn duration and damage server-side.
3. In the main movement loop allow ranged selection before the distance >10 pursuit fallback. Keep leash, sight, terrain and sanctuary checks. Consider clear lanes to 25 for Pursuit and 24 or 27 for crescents. Clamp travel to available space. Replace choose’s index lottery and execution/pursuit coin flip with phase-filtered conditions, cooldowns and recent history. Rotate safe landing directions without immediate repeats. Reserve the last clear position, release tracking before impact and cancel safely if blocked. Replace unconditional Blink.behind at reanchor. Retire the old independent AnnazaContract.hidden and execution callbacks.
4. In frame and connects remove the age 90 test and windows 83–98 and 18–34. Use each strike’s sample_interval at twice the tick index. Death’s Embrace splits 10–15 and 16–21. Verdict turns over 42–50. Resolve once at impact with predicted future pose samples only for the planted spin, or restrict collision to the already traveled portion. Keep authority separate from the full visual sweep. Rebase after a blink. Replace the Verdict aim gate 27–68 with section-aware alignment between cuts in 15–36. Avoid steering during warnings.
5. Replace JudgeRig.bind’s 35/46/57/68 arithmetic with the four parry.start values 18/24/30/36. In Annaza.pose and poseAge end the override at rejoin 22/28/34/40 instead of b+6. Keep plan.age intact. Clear stale BIND on cancel, load of incompatible saved ages or action change. Never enter a bind for the pursuit, rotation, Execution or cross. Dispatch confirmed sparks and clash even when frame suppresses ordinary hit sounds. Respect the parent’s next indicator during the override.
6. In finish and the damage interception path add the second Rejection branch. Use defensive_window for stance and parry.contact for catches. Check the distinct Phase II counter chain. Avoid stacking the old ten-tick wait onto a fully authored recovery. Crossfade into allowed next actions, keeping warning time. Do not multiply clip rate by the phase movement bonus. Preserve swap tick 42, half-health escalation, body and core bounds.
7. In client/JudgeRender keep the three body passes. Add the [crimson renderer contract](README.md#renderer-contract-for-forge-1122) alongside legacy support. Keep parent action age, override pose age and detached emitter ages separate. Sample local fractional time under slow motion. Advance detached projectiles across action exits, including the last Verdict cross. Synchronize releases, cancellation and confirmed hits with server action sequence numbers.
8. Update JudgeTest and JudgeProbe. Expect 89 clips and 75 blade markers instead of 60 and 25. Assert all four new binds and check that old ticks no longer select them. Reset active legacy fights to a safe idle on version change. Test on a dedicated server with two players, including all four landings against a wall, interrupted and uninterrupted Verdict, missed counters, late joins during transformation, simultaneous parries and dropped frames.

## Clip migration ledger

Each cell lists duration followed by physical contact ticks in parentheses. A dash means no blade contact. The [current cue sheet](TIMING.md) covers warning and sound changes even where duration stayed fixed. All baseline identifiers remain present.

| Clip | v0.0.6 | Crimson Ascension |
|---|---|---|
| idle | 96 (—) | 96 (—) |
| combat_idle | 52 (—) | 52 (—) |
| walk | 32 (—) | 32 (—) |
| pursuit | 20 (—) | 20 (—) |
| sprint | 14 (—) | 14 (—) |
| strafe_left | 24 (—) | 24 (—) |
| strafe_right | 24 (—) | 24 (—) |
| walk_back | 28 (—) | 28 (—) |
| sidestep_left | 15 (—) | 15 (—) |
| turn_left | 17 (—) | 17 (—) |
| sidestep_right | 15 (—) | 15 (—) |
| turn_right | 17 (—) | 17 (—) |
| backstep | 21 (—) | 21 (—) |
| accelerate | 15 (—) | 15 (—) |
| brake | 21 (—) | 21 (—) |
| stagger | 16 (—) | 16 (—) |
| heavy_stagger | 34 (—) | 34 (—) |
| defensive_stance | 40 (—) | 40 (—) |
| parry_reaction | 17 (—) | 17 (—) |
| guard_break | 27 (—) | 27 (—) |
| recovery | 22 (—) | 22 (—) |
| spawn | 58 (—) | 58 (—) |
| death | 78 (—) | 78 (—) |
| right_draw | 27 (13) | 19 (9) |
| left_return | 23 (11) | 18 (8) |
| overhead | 34 (18) | 26 (12) |
| needle | 25 (12) | 18 (8) |
| low_reap | 31 (16) | 20 (10) |
| left_descending | New | 19 (9) |
| right_rising | New | 19 (9) |
| flank_left | 27 (13) | 20 (9) |
| flank_right | 27 (13) | 20 (9) |
| alternating_pair | 33 (11, 21) | 27 (9, 16) |
| advancing_cuts | New | 33 (8, 15, 22) |
| retreating_cuts | New | 29 (10, 18) |
| backstep_counter | New | 28 (11, 18) |
| paired_finish | New | 23 (10) |
| delayed_edge | New | 28 (16) |
| phase_two_rend | 26 (9, 17) | 29 (6, 11, 16, 22) |
| phase_two_barrage | New | 43 (6, 11, 17, 23, 29, 36) |
| phase_two_finish | New | 29 (7, 12, 17, 23) |
| reverse_grip | New | 7 (—) |
| reverse_turn | New | 26 (10) |
| twin_crimson | 58 (34) | 31 (18) |
| execution | 69 (52) | 43 (32) |
| execution_left | New | 43 (32) |
| execution_right | New | 43 (32) |
| execution_front | New | 43 (32) |
| execution_ii | New | 28 (21) |
| execution_left_ii | New | 28 (21) |
| execution_right_ii | New | 28 (21) |
| execution_front_ii | New | 28 (21) |
| rejection | 11 (—) | 7 (—) |
| rejection_hold | 28 (—) | 20 (—) |
| deflect_left | 7 (—) | 6 (—) |
| deflect_right | 7 (—) | 6 (—) |
| rejection_counter | 18 (4) | 15 (5) |
| rejection_exit | 14 (—) | 9 (—) |
| rejection_ii | New | 5 (—) |
| redirection_ii | New | 4 (—) |
| rejection_counter_ii | New | 27 (5, 10, 15, 21) |
| deaths_embrace | 51 (24) | 31 (13, 19) |
| false_judgement | 43 (27) | 28 (17) |
| crimson_pursuit | 41 (28) | 25 (17) |
| final_verdict | 179 (24, 35, 46, 57, 68, 90, 125, 159) | 94 (12, 18, 24, 30, 36, 46, 67, 86) |
| crimson_crescent | New | 20 (9) |
| crimson_crescent_left | New | 21 (10) |
| crimson_crescent_diagonal | New | 22 (11) |
| crimson_crescent_rising | New | 20 (9) |
| crimson_crescent_ii | New | 31 (6, 12, 18, 24) |
| hellfire_dominion | New | 51 (—) |
| ashen_dance | New | 49 (7, 14, 21, 28, 35, 42) |
| burning_judgement | New | 10 (—) |
| judgement_of_the_death_judge | 55 (—) | 55 (—) |
| phase_two_idle | 31 (—) | 31 (—) |
| phase_two_advance | 16 (—) | 16 (—) |
| phase_two_sprint | 12 (—) | 12 (—) |
| phase_two_entry | 9 (—) | 9 (—) |
| phase_two_reset | 12 (—) | 12 (—) |
| parry | 17 (—) | 17 (—) |
| phase_two_parry | 12 (—) | 12 (—) |
| parried | 6 (—) | 6 (—) |
| parried_left | 6 (—) | 6 (—) |
| phase_two_parried | 6 (—) | 6 (—) |
| phase_two_parried_left | 6 (—) | 6 (—) |
| verdict_bind_1 | 6 (—) | 4 (—) |
| verdict_bind_2 | 6 (—) | 4 (—) |
| verdict_bind_3 | 6 (—) | 4 (—) |
| verdict_bind_4 | 6 (—) | 4 (—) |
