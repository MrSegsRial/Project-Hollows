# The System · Phase I

This branch starts at `crimson-vfx-foundation` (11b191e). Install the same `0.0.6-system.1` development jar on client and server, replacing any other Project Hollow jar in a test instance. It targets Forge 14.23.5.2860, Minecraft 1.12.2, Java 8 and LWJGL 2. The protocol has its own version so unrelated 0.0.6 builds cannot join by accident. This branch does not include the separate GeckoLib or Petra branches.

## Play

Die once and respawn. Aim at **Enter** and left-click. The notification can also be dismissed. **K** toggles the System after awakening. Rebind **Toggle System** under Options → Controls → Project Hollow. Turn the camera to move the crosshair across the panel. Left-click selects, right-click goes back or closes the root. Turning well outside the panel recenters it. The world keeps running. Keep the HUD enabled and find a safe place to read.

Status shows level, XP, available points and five attributes. Aim at a plus to spend one point. Allocations persist without changing combat balance. Settings saves Low, High or Ultra locally in `config/hollow-system-client.cfg`. Skills, Quests, Titles and Inventory are placeholders. Use the normal inventory key for Minecraft items.

## State and protocol

* PlayerSystem handles the server respawn event. A return from the End is excluded. The first death respawn flips the locked profile once. Login, subsequent death and dimension changes synchronize the profile without replaying the introduction. Forge copies the PlayerPersisted subcompound during player replacement. HollowSystem sits alongside the existing biology tag and is saved with the individual player. Class and title identifiers start empty.
* Snapshot (9) carries NBT and a one-time welcome flag only to the owner. Allocate (10) carries a stat index and the observed revision. The sender's connection supplies the player. Its server thread checks the player is current, alive and connected, then verifies awakening, index, revision and point balance. Each accepted mutation advances the revision. Concurrent clicks against one revision spend at most one point. The client waits for the new snapshot. No client XP, level, target UUID or cost is trusted.
* The default XP threshold is 100 plus 25 per completed level. Each level awards three points. The provisional level ceiling is 10,000. Configure baseXP, xpStep, points and orbXP in the system section of projecthollow.cfg. The current threshold persists until level-up. By default, collecting a vanilla XP orb copies its value before Mending into System XP without consuming extra XP. Disable orbXP for a custom reward economy. Future server reward handlers can call PlayerSystem.grantXP on the world thread with a positive amount up to ten million.
* Operators (permission level 2) can run `/phsystem <player> inspect`, `/phsystem <player> awaken`, `/phsystem <player> xp 150` or `/phsystem <player> levels 2`. Awakening is permanent. The development override skips the death requirement. Levels advances to the next threshold for each level requested, up to 100 at a time. Use a fresh profile to test natural awakening.

## Client implementation

SystemClient keeps the mouse grabbed. It uses Forge mouse cancellation and clears held attack and use bindings during interaction. Each page captures a yaw and pitch anchor, with a margin near the poles. PanelSpace intersects the center ray with the plane at z = −1 in anchor space. With angular offsets h and v, the local hit is (tan h, tan v / cos h) divided by the projection scale with vertical bob removed. Hologram uses the same angles, aspect ratio, configured FOV and bob for its perspective projection. Drawing and picking share each button rectangle. Use the page enum and content renderer to add modules, then route their selections to validated requests.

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

## Verification and captures

Build with JDK 8 and `bash gradlew clean build`. The clean build and reobfuscation passed with 37 JUnit tests. These include compressed NBT round trips, replay rejection, locked profiles, independent sources and button projections at 30°, 70° and 110° across four aspect ratios.

[Awakening](docs/system/awakening.png) · [Main menu](docs/system/home.png) · [Aiming](docs/system/aim.png) · [Status](docs/system/status.png) · [Point allocation](docs/system/point.png) · [Low preset](docs/system/low.png)

All images came from Minecraft framebuffers. To reproduce in a disposable checkout, temporarily include verification/system/SystemGallery.java under src/main/java/hollow/client and launch runClient with a fresh run directory. The harness changes local settings, creates a survival world, drives camera angles, posts synthetic Forge mouse events, forces window focus, triggers the binding and writes system-captures. Keep it outside the distribution. The test used Mesa software OpenGL and a null audio device. Sound events were logged at each page opening. The video mixes the supplied sound at those timestamps. Speaker output and physical mouse hardware were not tested.

The integrated server killed and respawned the player, awarded 170 XP via a real orb and accepted a Strength allocation. Five click events were intercepted. A second death, direct Forge dimension transfers to the Nether and back, and a fresh launch of the saved world retained level 2, two points and one Strength. The welcome did not repeat. The dimension test used a test teleporter since calling the vanilla portal teleporter without an entry portal failed. Dev Gradle launchers reported daemon disconnects after game shutdown. The separate build task passed.

Two separate Java clients joined a loopback-only dedicated Forge server using temporary offline test identities. Both started locked. Killing the first brought up Notice only for that player. After granting 225 XP and killing the second, the clients reported level 3 with six points and level 1 with none respectively. Granting the second one level left the first unchanged. The dedicated process saved and exited with code 0. These launches used the Forge development classpath, not a production modpack. See [test observations](verification/system/results.txt).
