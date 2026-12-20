# Six-slot verification

Run Gradle 4.9 with Java 8 using runClient -I verification/rings/check.gradle in an isolated development directory. The client probe creates a new flat world, clears the test character's inventory, simulates transfers and death, captures the System and exits. Never include these sources in a normal build.

The integrated server passed the six logged checks in results.txt. The save test writes the player file and reads it back during the session. The migration fixture starts with ten equipped stacks and a full inventory, then frees one space and later the rest. The first two slots use identical Bloodthirst rolls. Removal goes through the client selection and packet handler. The subsequent screenshots show synthetic framework effects and only one remaining Bloodthirst. Captures precede a singular/plural label correction.

The development Gradle daemon disconnected after Minecraft logged shutdown. The separate clean build without the probe succeeded with 34 tests. The release archive contains the unmodified definitions and 142 original item textures. No separate dedicated-server multiplayer session or cold server restart was performed.
