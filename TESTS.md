# Project Hollow 0.0.4.1 verification

Minecraft 1.12.2 · Forge 14.23.5.2860 · Java 8u442 · Gradle 4.9

[0.0.4 baseline](verification/baseline.txt) · [Hotfix measurements](verification/movement.txt) · [Config override run](verification/overrides.txt) · [Client recording](docs/ethereals/heavy41.mp4) · [Previous report and known limits](https://github.com/MrSegsRial/Project-Hollows/blob/a19bf647c7fefc613615e33eafa3002f8331ece7/TESTS.md)

## What caused the speed problem

In 0.0.4 a wandering Heavy covered 7.609 blocks in 20 ticks. All ten species inherited a 0.7 movement attribute and used the vanilla wander navigator at 0.6. Vanilla travel applied acceleration and friction outside combat. In direct pursuit the code supplied velocity and zeroed forward input. Those two paths produced very different results. Close pursuit itself measured only 2.07 for Petra and 1.84 for Irradiant. The distant pursuit check stayed eligible after the first roar. Petra began sprint buildup at ticks 26, 152 and 251 of a single 280-tick chase. The animation clock kept advancing even if movement stalled.

The hotfix uses pathfinding for direction and a single horizontal velocity calculation for ground movement. Newly selected mobs use 0.23 for navigation. Stored movement attributes no longer set walking pace. A visible approach starting at 17 blocks needs 40 qualifying ticks, with an aggression call halfway through. Moving inside 14 blocks interrupts the buildup. Sprint, charge, braking and recovery have distinct timing. Impact stops forward movement. An unobstructed miss decelerates through both braking clips.

## Measured Heavy movement

Each cell gives horizontal blocks traveled and the average in blocks per second in parentheses. The server ran actual entity updates on a flat grass lane. The probe summed horizontal position differences after each update and multiplied by 20 divided by the tick count. Rates assume 20 TPS. Wall-clock speed will fall under server lag.

| State | Ticks | Petra | Irradiant |
|---|---:|---:|---:|
| Wandering after 8 warmup ticks | 20 | 1.500 (1.500) | 1.500 (1.500) |
| Pursuit at 9 blocks | 40 | 5.600 (2.800) | 6.000 (3.000) |
| Distant pursuit, before and after burst | 130 | 18.200 (2.800) | 19.500 (3.000) |
| Walk to sprint | 24 | 5.775 (4.813) | 5.6125 (4.677) |
| Sprint | 18 | 6.300 (7.000) | 5.850 (6.500) |
| Sprint to charge | 16 | 6.350 (7.938) | 5.7625 (7.203) |
| Charge | 28 | 12.600 (9.000) | 11.200 (8.000) |
| Charge to sprint | 16 | 6.450 (8.063) | 5.8375 (7.297) |
| Sprint stop | 24 | 3.675 (3.063) | 3.4125 (2.844) |
| Recovery | 24 | 0 (0) | 0 (0) |

* A target held 32 blocks ahead caused one burst in 280 ticks for each Heavy. Both resumed walking at tick 191. A 120-tick lockout follows the recovery.
* Alternating 18 and 12 blocks every tick kept both walking for 140 ticks. Moving the target sideways during charge changed the travel heading by 2° per tick for 20 ticks.
* A second server run with all eight speed values changed measured exactly 1.1, 2.1, 5.1, 7.1 for Petra and 1.2, 2.2, 5.2, 7.2 for Irradiant in walk, pursuit, sprint and charge order.

## Other eight Ethereals

All eight wandered at 7.608–7.609 blocks per second before the fix. The following wandering defaults were chosen by role. Their pursuit results matched 0.0.4. Values are blocks per second.

| Role | Wander both variants, 20 ticks | Petra pursuit | Irradiant pursuit |
|---|---:|---:|---:|
| Humanoid | 1.8 | 3.825 | 4.250 |
| Quadruped | 2.4 | 6.650 | 7.125 |
| Hunter | 2.4 | 7.600 | 8.550 |
| Avian | 1.6 | 6.873 | 7.636 |

Pursuit used 40 ticks at a 9-block gap. Avians spent 18 ticks taking off with zero horizontal travel. The flight averages cover the remaining 22 ticks including entry. Radiance was deferred in these controlled runs. The audit covered wandering and pursuit. Individual special attacks of the other eight were outside the measured lanes.

## Build, rendering and upgrade

* Clean build passed all 23 tests. Both Heavy rigs passed a flat-ground stance test at half-tick intervals on both feet. The ankle stayed within 0.001 block of its expected planted position after compensating for forward movement. Walk, Heavy sprint and Heavy charge loops and their step events follow server travel. Transition and combat clips retain authored timing.
* The silent recording shows both variants approaching stationary golems in an integrated Forge client with a test camera and Radiance deferred. The development launcher logged missing vanilla sounds and a Gradle daemon disconnect after Minecraft shutdown began and world saving was logged. Audible mixing, remote client interpolation, slopes, crowded fights and perfect foot contact through all transitions remain unverified.
* The packaged JAR loaded a copy of the 0.0.4 world on a dedicated server. Population was 8/10. The saved Petra Heavy retained its UUID and Hollow owner. The chest at (0, 4, 54) remained present and marking it again returned no change with 3 mEPC/s in the chunk. Save and shutdown completed.
* All asset entries and ethereal.json matched the previous JAR byte for byte, including 342 OGG files. Health and attack defaults are unchanged. The JAR contains no test controllers. SHA-256 is `f084f3ca20eb454d7c71b322cc5b53327a5bb25d57db7dd6d7db5e03d5b0bb47`.

## Separate rapid chunk-reload investigation

A standalone Forge control with Project Hollow absent placed vanilla chests in fresh chunks. One of 32 chests was missing after forced unload and immediate reload in the same callback. In a separate 32 chunks, waiting for pending file I/O before requesting the chunk yielded zero missing chests. The 1.12.2 Anvil writer removes queued data before completing the region write. A request in that interval could miss both representations. The control reproduces the symptom independently, but the exact race remains unproven. No production save, unload or global I/O behavior changed. Avoid forcing immediate unload and reload of newly generated chunks. Keep backups.

## Reproducing the probes

Use disposable worlds only. These probes alter terrain. In a separate development copy, place [PaceProbe.java](verification/PaceProbe.java) in src/main/java/hollow and call `PaceProbe.run(FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0))` in a server-started FML event handler. Use an empty normal-difficulty superflat world. Each step calls WorldServer.updateEntityWithOptionalForce and checks that entity age advances by one. The original baseline preceded lane clearing and the additional turning and threshold scenarios. For the independent control, build [Reload.java](verification/Reload.java) alone as a Forge mod and run on another empty world without Project Hollow.
