# V0.0.9.1 verification

The Java 8 Forge 1.12.2 build (14.23.5.2860, stable 39) passed all 40 JUnit tests and reobfuscation. The testable JAR SHA-256 is 7a4432dba50cac0329ac6f862bdabf7ee45d81371444ce1b840a0a6bafb4bc39. Development probes are excluded.

* Progression tests cover the first five thresholds, grant across multiple levels, cap, preservation above cap, old unspent XP, allocations, damage participation expiry and split conservation.
* All 142 definitions match the base revision after excluding only the two ranges. The catalog tests force flawless rolls and perform 32 randomized compressed-NBT round trips per item. Six +1000 modifiers per primary were tested for finite derived values, speed and cooldown limits, health, armor and physical/magical damage.
* Gold tests cover long boundaries, negative balances and malformed sale packets. The integrated client probe checked a 4 billion starting balance, refused excessive and changed-stack sales, sold six of twelve SSS+ test stones for 75 million and replayed the confirmation. Exactly six stones remained and the balance was 4,075,000,000 after disk reload and respawn. The engraved boss and rank were deliberately paired for testing. The first probe exposed a connection check during respawn. The corrected run passed on both sides.
* The integrated client resolved 36 baked item models and checked all sound registrations. The client playback hook received ashjaw_detect using a null OpenAL output. Physical speaker quality and all individual cues were not auditioned. Gradle reported daemon loss after the client logged shutdown. The separate clean build succeeded.
* python essence/verify.py verified 36 distinct PNGs, English keys and model paths. All 122 distinct OGG files decoded as 24 kHz mono Vorbis with catalog durations, maximum decoded sample peak 0.665 or lower. The JAR passed ZIP integrity and resource byte comparisons. Existing character assets and textures remain unchanged.
* No N4020 benchmarks, live internet sessions, latency simulation, forced-crash recovery, economy playtesting, dimension-travel scenario or full dungeon AI trigger tests were performed.

For isolated integrated testing only, run runClient -I verification/essence/test.gradle in a throwaway workspace. The probe creates a fresh world, manipulates inventory and kills the test player. Clean build without this script before distributing. LocalServer and LocalClient in verification/localess are separate opt-in development probes for a private local server with Alice and Bob. Never add them to a normal build.

## Dedicated server and two local clients

A separate Java 8 Forge development server bound exclusively to 127.0.0.1 with two offline test identities. The original native transport rejected one connection twice with an unregistered-packet encoder error during handshake. The cause remains unresolved. With use-native-transport=false and staggered launches both clients joined. This setting was local to the test server. The release does not alter networking transport.

Alice alone defeated a zombie and reached level 2 while Bob stayed at level 1. Both damaged the second zombie and shared all 25 XP (Alice 12, Bob 13). Alice used the Shop to sell five F stones at 10 G each. Her balance rose from 100 to 150 and her stack went from five to zero. Bob kept all five stones and 200 G. Both clients reported the expected private balances and XP. All 36 configured prices in the generated server configuration matched the requested table. See verification/localess/results.txt.

After stopping and restarting the dedicated server with the saved world, the server read 150 G and 200 G for the two reconnecting players. Alice also logged her client balance. Bob joined late and his second client balance log did not arrive before the harness shut down.
