# Molten Fist • SS+

Full Ascension 0.0.9.1 feature build based on the Vesper branch. Replace the old mod JAR in a test profile. Use Minecraft 1.12.2, Forge 14.23.5.2860, Java 8 and the Ascension GeckoLib dependency (Modrinth PePYVhnE). Epic Fight 1.12.2-2.2.8 is optional. No third-party mod is bundled.

    /give @p projecthollow:molten_fist 1

The single main-hand gauntlet is also in Creative Combat. No crafting or dungeon drops. SS+ is weapon metadata and tooltip rank. It imposes no player-rank lock.

* Punch to build 15 heat per damaging direct player hit, once per five ticks. Base weapon modifiers are +37 damage and −1.6 attack speed. Heat is stored on the stack and dissipates by one point every five ticks after a three-second grace period. The gold notch is 60.
* Use for Fire Fist Barrage. Aim through six alternating jets over 32 ticks. Three damage windows at ticks 3, 13 and 23 each deal 14–26 raw physical damage according to starting heat. Each window that connects adds 10 heat. Range 4.1 blocks, cooldown five seconds.
* Sneak and use on the top of a block within 16 blocks for Meteor Impact. Requires at least 60 heat and spends it all. A one-second windup precedes 92.4–126 raw physical damage, five seconds of ignition and a 4.2–5 block radius. Cooldown twelve seconds. No terrain damage.

The server validates sight lines, applies existing Ascension combat scaling and limits each hit to twelve hostile, non-allied IMob targets. Switching away, dying or changing dimensions interrupts casting. Moving out of range or behind cover interrupts the meteor. Costs stay spent. Per-player timers persist independently of which gauntlet is held.

## Epic Fight moves

Equip Molten Fist in the main hand and switch to Epic Fight battle mode. Use ordinary attacks in succession for Brand, Cross and Uppercut. The sprint attack uses Epic Fight’s existing fist dash. Use the same two skill controls described above. The server starts a full-body animation for each skill through Epic Fight’s player capability. These moves use Ascension heat and cooldowns and leave the Epic Fight special slot free. In vanilla view the item and its cast effects still work. Use third person for the full choreography.

The optional bridge in MoltenEpic builds joint keyframes in memory for the 2.2.8 biped. Client and server should have matching mod versions. Numeric IDs 27140–27144 are reserved for Brand, Cross, Uppercut, Barrage and Meteor respectively. The bridge rejects collisions during startup. Each basic attack is an AAAnimation using a gauntlet-sized oriented box on the striking hand and Epic Fight speed scaling. Skill clips are non-damaging ImmovableAnimations. Only Ascension applies their hits. The one-tick blend leads into alternating punches at five-tick intervals. The overhead strike winds up to tick 16, lands at 20 and recovers through 27.

KnuckleTrace samples the active clip and the armature’s local transforms at half-tick intervals. It sends successive fist positions to Ascension’s ribbon renderer. Existing heat feedback, alternating jets and ground effects remain available independently of the bridge.

The gauntlet uses a custom faceted held-item renderer, with full-bright color and a heat-dependent pulse. It does not light nearby terrain.

## Development

Build normally with Java 8 and Gradle 4.9 using ./gradlew clean build. For a disposable client test use bash verification/molten/run.sh PATH_TO_EPIC_JAR. This applies Epic Fight's access transformer in development, creates a test world, attacks a stationary Vesper via scripted server calls and takes screenshots in run/. Never include the test source or third-party mod in a release JAR.

## Verification

The Java 8 release build passed 43 tests with the Modrinth Epic Fight artifact supplied through a local Maven mirror. The shipped JAR excludes Epic Fight and the test harness.

The integrated client ran Epic Fight 2.2.8 in battle mode. The harness requested each of the three clips from the equipped item capability, played them through the synchronized animator and then applied additional scripted Epic Fight hits to fill the meter. The first two punches each dealt 30.4 HP to stationary Vesper. The third contact and first scripted hit together took an additional 35.5 HP. Barrage reduced health from 907.30 to 863.62, then Meteor reduced it to 761.81 and consumed 100 heat. Both repeated cast attempts were rejected. Run python verification/molten/check.py verification/molten/results.txt to check the recorded events.

The GIF and MP4 use sampled in-game frames from a detached test camera. The probe explicitly draws the local player through Epic Fight’s renderer because the detached camera culls the local body. Skills appear first, then the close-range combo. Frame timing is approximate. The test client saved and stopped after recording, then the Gradle launcher reported a daemon disconnect. Manual inputs, dedicated multiplayer and other Epic Fight releases were not tested.
