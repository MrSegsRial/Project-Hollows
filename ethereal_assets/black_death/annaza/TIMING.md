# Annaza · attack and cue sheet

All times are absolute local ticks from clip entry. Strike recovery marks the first release frame of that blow. A later windup can begin during the follow-through. Red signals fatal and dodge-only. Blue and gold both permit a parry or dodge. Gold emphasizes the clash or heavy sweep. The recommendations carry no damage logic.

## Individual strikes

| Clip | Blade | Anticipation | Warning | Bright | Indicator | Impact | Release |
| --- | --- | --- | --- | --- | --- | --- | --- |
| right_draw | R | 0 | 5 | 10 | blue | 13 | 17 |
| left_return | L | 0 | 3 | 8 | blue | 11 | 15 |
| overhead | R | 0 | 10 | 15 | gold | 18 | 22 |
| needle | R | 0 | 4 | 9 | blue | 12 | 16 |
| flank_left | L | 0 | 5 | 10 | blue | 13 | 17 |
| flank_right | R | 0 | 5 | 10 | blue | 13 | 17 |
| low_reap | R | 0 | 8 | 13 | blue | 16 | 20 |
| alternating_pair | L | 0 | 3 | 8 | blue | 11 | 15 |
| alternating_pair | R | 12 | 13 | 18 | blue | 21 | 25 |
| twin_crimson | LR | 0 | 26 | 31 | red | 34 | 43 |
| execution | R | 42 | 44 | 49 | red | 52 | 58 |
| rejection_counter | R | 0 | 0 | 1 | gold | 4 | 8 |
| deaths_embrace | LR | 0 | 16 | 21 | gold | 24 | 35 |
| false_judgement | L | 17 | 19 | 24 | blue | 27 | 31 |
| crimson_pursuit | R | 19 | 20 | 25 | blue | 28 | 32 |
| final_verdict | R | 14 | 16 | 21 | blue | 24 | 28 |
| final_verdict | L | 27 | 27 | 32 | blue | 35 | 38 |
| final_verdict | R | 38 | 38 | 43 | blue | 46 | 49 |
| final_verdict | L | 49 | 49 | 54 | blue | 57 | 60 |
| final_verdict | R | 60 | 60 | 65 | blue | 68 | 71 |
| final_verdict | LR | 73 | 82 | 87 | gold | 90 | 98 |
| final_verdict | R | 114 | 117 | 122 | red | 125 | 129 |
| final_verdict | LR | 130 | 151 | 156 | red | 159 | 166 |
| phase_two_rend | R | 0 | 1 | 6 | blue | 9 | 13 |
| phase_two_rend | L | 10 | 10 | 14 | blue | 17 | 21 |

## Complete library

The final column uses sound event suffixes and absolute local ticks. The phase column lists availability. Travel and branch details are in [combat.json](animations/combat.json).

| Clip | Ticks | Loop | Phase | Sound cues |
| --- | --- | --- | --- | --- |
| idle | 96 | yes | 1, 2 | breath @ 46 |
| combat_idle | 52 | yes | 1, 2 | armor @ 23 |
| walk | 32 | yes | 1, 2 | step @ 0, step @ 16 |
| pursuit | 20 | yes | 1, 2 | dash @ 0, dash @ 10 |
| sprint | 14 | yes | 1, 2 | dash @ 0, dash @ 7 |
| strafe_left | 24 | yes | 1, 2 | step @ 0, step @ 12 |
| strafe_right | 24 | yes | 1, 2 | step @ 0, step @ 12 |
| walk_back | 28 | yes | 1, 2 | step @ 0, step @ 14 |
| sidestep_left | 15 | no | 1, 2 | dash @ 4 |
| turn_left | 17 | no | 1, 2 | step @ 4 |
| sidestep_right | 15 | no | 1, 2 | dash @ 4 |
| turn_right | 17 | no | 1, 2 | step @ 4 |
| backstep | 21 | no | 1, 2 | dash @ 4 |
| accelerate | 15 | no | 1, 2 | dash @ 5 |
| brake | 21 | no | 1, 2 | brake @ 3 |
| stagger | 16 | no | 1, 2 | hurt @ 1 |
| heavy_stagger | 34 | no | 1, 2 | hurt @ 2, armor @ 12 |
| defensive_stance | 40 | yes | 1, 2 | — |
| parry_reaction | 17 | no | 1, 2 | clash @ 1 |
| guard_break | 27 | no | 1, 2 | fracture @ 4 |
| recovery | 22 | no | 1, 2 | — |
| spawn | 58 | no | 1, 2 | awaken @ 12 |
| death | 78 | no | 1, 2 | hurt @ 9, fall @ 39 |
| right_draw | 27 | no | 1, 2 | swing @ 10, cut_r @ 13 |
| left_return | 23 | no | 1, 2 | swing @ 8, cut_l @ 11 |
| overhead | 34 | no | 1, 2 | swing @ 15, cut_r @ 18 |
| needle | 25 | no | 1, 2 | swing @ 9, pierce @ 12 |
| flank_left | 27 | no | 1, 2 | swing @ 10, cut_l @ 13 |
| flank_right | 27 | no | 1, 2 | swing @ 10, cut_r @ 13 |
| low_reap | 31 | no | 1, 2 | swing @ 13, cut_r @ 16 |
| alternating_pair | 33 | no | 1, 2 | swing @ 8, cut_l @ 11, swing @ 18, cut_r @ 21 |
| twin_crimson | 58 | no | 1, 2 | guard @ 11, retreat @ 16, charge @ 23, swing @ 31, cross @ 34 |
| execution | 69 | no | 1, 2 | step @ 1, step @ 17, vanish @ 27, appear @ 42, snap @ 49, sever @ 52 |
| rejection | 11 | no | 1, 2 | guard @ 6 |
| rejection_hold | 28 | yes | 1, 2 | — |
| deflect_left | 7 | no | 1, 2 | clash @ 1 |
| deflect_right | 7 | no | 1, 2 | clash @ 1 |
| rejection_counter | 18 | no | 1, 2 | snap @ 1, cut_r @ 4 |
| rejection_exit | 14 | no | 1, 2 | — |
| deaths_embrace | 51 | no | 1, 2 | orbit @ 18, swing @ 21, fracture @ 24 |
| false_judgement | 43 | no | 1, 2 | feint @ 7, armor @ 15, swing @ 24, cut_l @ 27 |
| crimson_pursuit | 41 | no | 1, 2 | rush @ 3, dash @ 9, dash @ 15, dash @ 21, swing @ 25, cut_r @ 28 |
| final_verdict | 179 | no | 2 | verdict @ 0, rush @ 4, dash @ 8, dash @ 14, dash @ 19, swing @ 21, cut_r @ 24, snap @ 32, cut_l @ 35, snap @ 43, cut_r @ 46, snap @ 54, cut_l @ 57, snap @ 65, cut_r @ 68, orbit @ 83, swing @ 87, fracture @ 90, vanish @ 99, appear @ 114, snap @ 122, sever @ 125, guard @ 137, retreat @ 142, charge @ 148, swing @ 156, cross @ 159 |
| judgement_of_the_death_judge | 55 | no | 1 | armor @ 7, phase @ 16 |
| phase_two_idle | 31 | yes | 2 | phase_breath @ 3 |
| phase_two_advance | 16 | yes | 2 | dash @ 0, dash @ 8 |
| phase_two_sprint | 12 | yes | 2 | dash @ 0, dash @ 6 |
| phase_two_entry | 9 | no | 2 | — |
| phase_two_reset | 12 | no | 2 | — |
| phase_two_rend | 26 | no | 2 | swing @ 6, cut_r @ 9, swing @ 14, cut_l @ 17 |
| parry | 17 | no | 1 | clash @ 5 |
| phase_two_parry | 12 | no | 2 | clash @ 3 |
| parried | 6 | no | 1 | clash @ 0 |
| parried_left | 6 | no | 1 | clash @ 0 |
| phase_two_parried | 6 | no | 2 | clash @ 0 |
| phase_two_parried_left | 6 | no | 2 | clash @ 0 |
| verdict_bind_1 | 6 | no | 2 | clash @ 0 |
| verdict_bind_2 | 6 | no | 2 | clash @ 0 |
| verdict_bind_3 | 6 | no | 2 | clash @ 0 |
| verdict_bind_4 | 6 | no | 2 | clash @ 0 |
