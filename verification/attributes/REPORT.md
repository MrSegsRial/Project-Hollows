# Attribute verification

Target Forge 14.23.5.2860, Minecraft 1.12.2, stable 39 mappings, Java 8 (Corretto 8u514), Gradle 4.9. Feature build SHA-256 0be51e41d804ec6d03c691d5db5c072396328a3a4b0707685cc90716d6d0c6bb.

## Passed

- Clean Gradle build including reobfuscation. 31 tests, no failures, errors or skips. The original suite includes progression, threshold migration, compressed NBT round trips, stale revisions, player isolation and dash movement.
- AttributeTest covers atomic batches, old stat ordering, negative, malformed, overflow and overspend rejection, packet encode/decode, distinct snapshot balances, armor replacement, damage, magic, penetration, critical hits, large values, dash floor and stagger. CoreCheck additionally exercises timed expiration, multiplication, percentages and cache reuse on Java 8.
- LayersTest exercises every half-slot at exact boundaries and adjacent values through a billion layers, both rows, plus layout anchoring at four scaled widths.
- check_common.py inspected 15 packaged common classes for Java 8 bytecode and direct references to client packages. Confirmed the registry ships and the screenshot harness does not.

## Minecraft client and integrated server

Actual client captures from a temporary flat world using the opt-in harness, Mesa software OpenGL at 1280×800. [Allocation, scale 2](allocation.png) · [HUD, scale 3](hud.png) · [Derived page, scale 1](derived.png) · [Overflow](overflow.png). [Observed values](observations.txt).

The harness triggered awakening after death, granted XP, sent the real batch allocation packet and observed authoritative values on the client. It invoked the draft controls programmatically. It did not automate manual pointer accuracy. Increasing max HP to 54 left 20.997744 before explicit healing. Chest armor raised 27 to 35 with vanilla armor zeroed. A 10-point physical hit removed 5.691025, consistent with 35 armor and VIT resistance. A repeat run exposed a stale gear read, corrected with deferred and pre-damage sampling before this final capture.

The admin grant and second allocation raised max HP to 2054. Explicit healing filled 1024 native and 1030 reserve. After a 41-point bypass hit, reserve was 992.352 while regeneration was running. Death cleared reserve and retained allocations [4,10,1017,27,2,2]. Reset refunded 1062 to 133 remaining for 1195. The capture fixture now guards against repeated XP grants during client latency, so sample levels may vary.

## Limits and reproduction

The integrated world saved and unloaded. Gradle's development launch reported daemon loss on exit, so the interactive run is observational evidence, separate from the successful clean build. Dedicated runServer reached the Minecraft EULA gate. No EULA was accepted. Full dedicated startup, two simultaneous remote clients, live save/rejoin, dimension transfer, status effects in hardcore, nonstandard armor mods and GPU performance remain unverified.

Run gradle clean build on JDK 8 and gradle 4.9. Run python verification/attributes/check_common.py with the packaged jar. Use gradle runClient -I verification/attributes/gallery.gradle only in an isolated checkout with a disposable run directory. It starts an integrated test world, changes client options, kills the test player twice, captures screenshots and exits. Run clean build again without that init script before distribution.

For server acceptance use an already authorized test server and a copy of legacy player data. Verify each client can spend only its own balance, simultaneous confirmations, stale packets after reconnect, Nether and End returns, logout during cooldown, restart with reserve HP, equipment removal, poison/wither/headroom and hardcore display. Compare the server's /phsystem NAME inspect with each owner screen. Check that other armor mods do not depend on reading the suppressed vanilla armor attribute before enabling them.

[Configuration and integration](../../ATTRIBUTES.md)

The refreshed screenshots use Minecraft Gui.ICONS directly. LayersTest also checks vanilla half armor, half hearts, poison, wither and hardcore UV selection. No icon texture ships with this change.
