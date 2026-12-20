# Authoring new Ethereals

Use this path for new skeletal mobs. Existing Ethereal meshes and Annaza stay on their own renderers. This development branch starts at crimson-vfx-foundation 11b191e. Use matching branch builds on both ends. The project version still reads 0.0.6.

## Runtime

Install [GeckoLib Forge 1.12.2 release 3.0.31](https://modrinth.com/mod/geckolib/version/PePYVhnE) alongside Project Hollow on both client and server. SHA-1 of the original jar is `abab17e7e19cba9ab575425a32419eb9db9cb876`. Its manifest says 3.0.31 and Forge shows geckolib3 3.0.30 because of the upstream annotation. Check the jar digest. ForgeGradle 3.0.197 remaps the pinned Modrinth artifact for stable 39. The mod declares geckolib3 required and does not bundle it. Build with Java 8 and `bash gradlew build` for Forge 14.23.5.2860.

## Blockbench handoff

1. Install the GeckoLib plugin and create a GeckoLib animated entity project. Keep the editable .bbmodel outside runtime assets. Use one unique lowercase snake_case ID. Match Prism's exported JSON schemas even if a newer exporter defaults to a different target.
2. Use 16 units per block, feet at Y=0, forward toward negative Z, box UVs and one power-of-two PNG. Set pivots before animating. Set visible bounds to include the extended weapon. Check the silhouette against the server hitbox.
3. Use root → body → head, arm_r, arm_l and legs as needed. Keep root at the ground origin. Parent socket_weapon to the weapon hand, socket_core to body and socket_element to the weapon tip or casting limb. Give each a distinct pivot in model coordinates. Keep empty bones on export. Place rigid equipment cubes under their socket. Animate the parent to carry the attachment.
4. Export under src/main/resources/assets/projecthollow with these paths.
   * geo/ID.geo.json uses geometry 1.12.0, minecraft:geometry and geometry.ID.
   * animations/ID.animation.json uses animation 1.8.0 and animation.ID.CLIP.
   * textures/entity/ID.png must match the geometry's declared dimensions.
5. Extend GeoEthereal with a public World constructor. Register a unique entity ID during pre-init and a GeoEtherealRender subclass in the client registry. Keep renderer imports out of common classes. Use a separate factory per entity. Use the existing model provider and controller for the six standard clips.

| CLIP | Playback | Prism server ticks including 2 blend ticks |
| --- | --- | --- |
| idle | loop | 40 per loop |
| move | loop | 20 per loop |
| attack | once | 20 |
| stagger | once | 12 |
| death | once | 20 |
| phase_transition | once | 30 |

Use seconds in Blockbench. For one-shots export (ticks − 2) / 20 seconds. Author visual cues as named timeline notes in the source project and mirror their times as client-only constants. Use fx.SOCKET.EVENT, for example fx.element.pulse at attack 0.40 s, corresponding to tick 10 after blending. The pulse expands for five ticks. Scrub through the event and check that the blade and pulse meet. The runtime evaluates a time interval, so a late viewer can see the remaining pulse. Arbitrary Blockbench scripts are not executed.

## Authority and rendering

Publish one-shots with begin on the server. A single tracked integer packs three pose bits and 29 world tick bits. New trackers receive current state and clients seek using world time after blending. Movement derives from tracked motion. World clock corrections and latency can shift presentation. Keep damage, target checks, phase changes and parry reactions in serverStep or server combat handlers. Prism checks range, sight and facing at attack tick 10 and uses normal mob damage so Parry can cancel it. No client marker or socket authorizes a hit.

Read socket positions only in renderAfter, after GeckoLib flushes its buffer. The renderer reuses three model-space points and marks absent sockets with NaN in x each draw. Use AdditivePass and DynamicStrip there. Do not retain the points across entities or start a GL pass during bone traversal.

## Smoke test

Summon with `/summon projecthollow:prism ~ ~ ~3`. Repeat at different offsets. Approach in survival, retreat during windup, then parry with a sword. Reduce HP to half and wait for the spin. Kill to check collapse. For multiplayer, have a second client enter tracking range during a swing and verify both see the same recovery and at most one damage event. Prism is summon-only. Its phase flag and cooldown reset on reload.

For an automated gallery use a disposable run directory. Copy verification/gecko/Gallery.java into src/main/java/hollow temporarily and run `bash gradlew runClient`. Remove it before building. It changes client settings, makes a flat world and drives poses from the integrated server. The harness times an extra render submission of each idle mob per frame in alternating order, excluding 20 warmup frames. These samples include renderer work and GL submission, with no GPU fence. They do not measure frame rate or equal-complexity rigs.

## Development verification

* Java 8u514, Minecraft 1.12.2, Forge 14.23.5.2860, Gradle 4.9. The mapped dependency resolved from Modrinth. The original jar's GeckoLib class is major version 52.
* The ForgeGradle dedicated server reached Done, accepted two summons near world spawn, returned both via testfor and saved chunks on stop. The dev launches reported Gradle daemon disconnects at shutdown. This was a runtime smoke test, not a clean Gradle runServer exit or a production pack test.
* Four Prisms rendered in a flat integrated world on Mesa llvmpipe. The gallery drives attack, stagger and phase independently. It does not simulate a network round trip to a second physical client or test a player's parry timing.
* Three development runs gave these CPU submission times in microseconds. Each row uses 100 measured frames per run.

| Renderer | Median A | p95 A | Median B | p95 B | Median C | p95 C |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Custom Petra humanoid | 805 | 1,554 | 559 | 905 | 695 | 1,090 |
| GeckoLib Prism | 84 | 177 | 53 | 135 | 73 | 146 |

Prism has a small skeleton and was already visible in the scene, so its additional draw can reuse work. Petra was instantiated separately. The numbers describe this gallery only. Use matched geometry and separate first draws before choosing a performance budget for a production boss.

Client captures show the third Prism from the left during [windup](verification/gecko/windup.png) and the [impact pulse](verification/gecko/impact.png). The server scheduled the attack while the adjacent entities played other clips.
