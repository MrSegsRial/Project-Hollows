# Molten Fist • SS+

Full Ascension 0.0.9.1 feature build based on the Vesper branch. Replace the old mod JAR in a test profile. Use Minecraft 1.12.2, Forge 14.23.5.2860, Java 8 and the Ascension GeckoLib dependency (Modrinth PePYVhnE). Epic Fight 1.12.2-2.2.8 is optional. No third-party mod is bundled.

    /give @p projecthollow:molten_fist 1

The single main-hand gauntlet is also in Creative Combat. No crafting or dungeon drops. SS+ is weapon metadata and tooltip rank. It imposes no player-rank lock.

* Punch to build 15 heat per damaging direct player hit, once per five ticks. Base weapon modifiers are +37 damage and −1.6 attack speed. Heat is stored on the stack and dissipates by one point every five ticks after a three-second grace period. The gold notch is 60.
* Use for Fire Fist Barrage. Aim through six alternating jets over 26 ticks. Three damage windows at ticks 0, 10 and 20 each deal 14–26 raw physical damage according to starting heat. Each window that connects adds 10 heat. Range 4.1 blocks, cooldown five seconds.
* Sneak and use on the top of a block within 16 blocks for Meteor Impact. Requires at least 60 heat and spends it all. A one-second windup precedes 92.4–126 raw physical damage, five seconds of ignition and a 4.2–5 block radius. Cooldown twelve seconds. No terrain damage.

The server validates sight lines, applies existing Ascension combat scaling and limits each hit to twelve hostile, non-allied IMob targets. Switching away, dying or changing dimensions interrupts casting. Moving out of range or behind cover interrupts the meteor. Costs stay spent. Per-player timers persist independently of which gauntlet is held.

Epic Fight supplies its generic fist motions for ordinary items. Specials use Forge item use, swing cues and Ascension procedural effects. No dedicated Epic Fight skill slot, separate animation pack or replacement player rig. The gauntlet uses a custom faceted held-item renderer, with full-bright color and a heat-dependent pulse. It does not light nearby terrain.

## Development

Build normally with Java 8 and Gradle 4.9 using ./gradlew clean build. For a disposable client test use bash verification/molten/run.sh PATH_TO_EPIC_JAR. This applies Epic Fight's access transformer in development, creates a test world, attacks a stationary Vesper via scripted server calls and takes screenshots in run/. Never include the test source or third-party mod in a release JAR.

## Verification

The Java 8 clean build passed 43 tests. In an integrated client with Epic Fight 2.2.8, five scripted Epic Fight physical hits against a stationary Vesper produced 75 heat. Barrage reached 100 and reduced his health from 998.5 to 964. Meteor consumed all heat and reduced his health to 862.19 before burn damage. Duplicate activations failed. See verification/molten/results.txt. The client saved and stopped after capture, then Gradle reported a disconnected daemon. The separate release build succeeded. Physical keybindings, dedicated multiplayer and live encounter balance remain unverified.
