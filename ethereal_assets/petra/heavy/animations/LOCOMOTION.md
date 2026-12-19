# Petra Heavy locomotion

![Sprint cycle](../previews/loop.gif)
![Head-on charge](../previews/charge.gif)

[Watch the full 7.2-second acceleration, sprint, charge and stop sequence](../previews/sprint.gif)

The original run remains available. Select sprint for the long stride. Charge lowers the torso from 26–31° to 40–45°, leads with the right shoulder and shortens the contact interval. On landing the hips compress before rebounding. Shoulder recoil rocks the attached crystals while the elbow counter-rotates. No extra skeleton or gameplay code is required.

## Contact and speed reference

Use a 20 Hz clock. L and R refer to legLFoot and legRFoot. Speed is a suggested horizontal movement rate in blocks per second. Clips are in place. The host supplies travel.

| Clip | Ticks | Seconds | Loop | Contact ticks | Contact seconds | Speed |
| --- | ---: | ---: | --- | --- | --- | --- |
| walk_to_sprint | 24 | 1.20 | No | L 0, R 12 | 0, 0.60 | 2.1 → 6.2 |
| sprint | 18 | 0.90 | Yes | L 0, R 9 | 0, 0.45 | 6.2 |
| sprint_to_charge | 16 | 0.80 | No | L 0, R 8.5 | 0, 0.425 | 6.2 → 8.4 |
| charge | 14 | 0.70 | Yes | L 0, R 7 | 0, 0.35 | 8.4 |
| charge_to_sprint | 16 | 0.80 | No | L 0, R 7.5 | 0, 0.375 | 8.4 → 6.2 |
| sprint_stop | 24 | 1.20 | No | L 0, R 8, L 20 | 0, 0.40, 1.00 | 6.2 → 0 |

## Playback

Start each transition at the source loop's tick zero, then enter the destination at zero. Finish sprint_stop in idle. To stop from charge, first play charge_to_sprint. For speed changes interpolate start to end by 3u² − 2u³ where u is elapsed ticks divided by duration. At nominal speed the sprint covers 5.58 blocks per cycle and charge covers 5.88. Keep gait time proportional to distance if travel speed changes. The legacy walk and idle retain their original claw offsets. Blends can show minor sliding and need terrain checks in game.

Use mesh.clips.get(name).contacts and speed_bps in Java, or foot_contacts and speed_bps in the manifest. Contacts are separate from attack impact markers. Process each crossed time once, including fractional markers and loop wrap. Emit tick zero once on entry. Treat the last left contact of sprint_stop as a settling step. The final four ticks settle into idle.

Suggested effects for later integration include a low thud and dust at the planted foot, then a short camera impulse one tick later as the torso drops. Scale by proximity and reduce the final settling step. No effects, damage, collisions or AI are triggered here.

Regenerate from ethereal_assets with python3 shared/animations/motion.py heavy, then python3 shared/catalog.py and python3 shared/heavy_reel.py. The GIFs use the runtime meshes with offline lighting and a tracking or approaching camera. Only the short studio clip is framed for seamless replay.
