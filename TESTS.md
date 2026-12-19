# Verification for Project Hollow 0.0.3.1

Tested on Linux with Minecraft 1.12.2, Forge 14.23.5.2860, Java 8u442 and Gradle 4.9.

## Automated build and tests

A clean Gradle build completed and produced the reobfuscated JAR. Run `./gradlew clean build` with JDK 8. All 17 JUnit tests passed, with no skipped cases.

| Suite | Cases | Coverage |
|---|---:|---|
| Foundation | 5 | Lifecycle, limits, persistence, overlap and visibility |
| Distortion | 4 | Membership and fissure state, travel and serialization |
| Corruption | 4 | Depth, ownership, atmosphere, chunk accounting, fractional credit and saturation |
| Crystal | 4 | Every stage in every orientation, spatial cells and collision slices, network shape reconstruction, saved offsets, chunk indexing, legacy rates and weighted potential |

## Dedicated Forge server with release JAR

* Created a flat world with 0.0.3, placed a legacy formation, log and ore, saved it and restarted on 0.0.3.1. All three passed vanilla block checks in their original locations. Chunk 0,0 reported three blocks and 69 mEPC/s before and after the upgrade.
* Spawned a test stage 5 with 128 cells and 12,800 mEPC/s. After another restart the same UUID reported the same stage, position, speed, count and rate. Command removal succeeded once. Repeating it returned an unknown ID.
* Placed stage 3 on all six faces using explicit coordinates. Stats reported six medium formations and three naturally generated seeds. Reusing an occupied position and attempting an unsupported high placement both failed. Exercised list, stats, step, info, local and removal.
* Also loaded a separate copy of an earlier 0.0.3 world with existing Hollows and checked a 137-cell test formation before and after saving.

## Instrumented server assertions

A temporary test hook in a separate build exercised real server blocks on two consecutive starts. It controlled rolls, growth potential and timing. The hook is excluded from the shipping mod and the JUnit count.

* Transformed representatives of 59 single-cell result types plus a double plant. Checked nonempty mineral drops with the bonus disabled, 16 concrete and stained clay colors, log-axis bits and upper-half plant metadata. Ether water flowed into air outside a Hollow and left adjacent vanilla source water intact in the sampled tick.
* Advanced a seed through all five stages. A chest prevented expansion. Collapse stopped growth and conversion. After collapse the formation survived and resumed under a new Hollow. The first two stages earned 23 EPC together. The remaining three earned 345 EPC. Overlap issued no second reward and emission totals matched the loaded residue index.
* Checked collision slices and a selection ray on a massive formation spanning four chunks. Removed active Hollows and confirmed the physical structure survived. Saved and reloaded the mature formation and another seed with 41 progress units.
* Unloaded an adjacent chunk. A simulated survival harvest of a non-anchor cell dropped a single stack of 21 crystals. Retrying cleanup produced no second stack. The unloaded chunk stayed unloaded with 31 pending cells. Reloading it and reconciling cleared the remaining blocks and index entries.
* In the final radius-1,000 run, six distributed batches made 480 attempts and six local batches produced 207 changes. The loaded count stayed at 1,336. This checks bounded work on the fixture. It does not measure sustained frame rate or server latency.

An early run exposed vanilla observer reads across chunk edges. The final write flags synchronize cells without these neighbor reads. The chunk-count and mining checks above were repeated after the change.

## Actual Minecraft client

The Forge development client ran under Xvfb with software OpenGL and an integrated server. A temporary scene controller prepared flat-world fixtures and positioned the camera. The seven PNGs are captures of the Minecraft window. The release JAR contains no camera controller or world setup code.

| Capture | What was exercised |
|---|---|
| [Material roster](docs/palette.png) | All 62 material entries, including old formation, plus the crystal item |
| [Texture comparison](docs/compare.png) | Vanilla surfaces above their in-game corrupted counterparts |
| [Stages](docs/growth.png) | All five sizes, including a 157-cell massive test formation |
| [Orientations](docs/faces.png) | Floor, opposing walls, rear wall and ceiling |
| [Cavern](docs/cavern.png) | Constructed underground chamber with dense fixtures and overlapping silhouettes |
| [Mature site](docs/landscape.png) | Accelerated distributed and local spread and growth, with increased density and massive-stage weights |
| [After collapse](docs/after.png) | Same site and camera after accelerated collapse, with crystals and terrain retained |

The default texture atlas loaded without a Project Hollow missing-texture error. Visual review covered the displayed examples. The development launch skipped asset download and logged missing vanilla audio and legacy class-scanner warnings. After the last screenshot, Minecraft logged shutdown and world saving, then Gradle reported a lost daemon connection. The client launch did not return a clean Gradle exit. The separate clean build and dedicated server runs completed.

## Limits and remaining checks

* Dedicated testing used console commands and a simulated player. Live remote multiplayer, high latency, simultaneous mining by two clients, ordinary tool durability and every Fortune or Silk Touch combination remain unverified.
* The gallery used a development client with default artwork. Third-party resource packs, high-resolution or animated replacements, other mods, external shaders, all inventory icons and all metadata permutations were not individually checked. Generated sprites use a fixed foliage tint and a single source frame. Corrupted vines use crossed planes. Carved and smooth sandstone variants share the corresponding sandstone appearance.
* Collision is an approximation using clipped box slices. Placement rejects an entity in the enclosing bounds even if it would fit between shards. The whole formation is harvested together. A delayed client snapshot can briefly lag a block update. Unloaded cleanup waits for the next loaded reconciliation pass.
* Each seed needs active coverage and valid space to advance. A long natural maturation cycle at default settings, huge mature saves, arbitrary corrupted saves, crash recovery under forced termination, claim-protection mods and complex fluid interactions have not been stress-tested. Back up before upgrading.
* Commands and rendering were tested in the Overworld. No new biological, equipment, combat, entity or variant-specific systems are included.
