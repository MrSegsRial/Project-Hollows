# Optional client regression harness

Use a disposable checkout and a separate empty run directory. This controller creates a flat creative test world, hides the HUD, changes client settings, invokes the diagnostic, reloads resources and shuts down the client. It is outside all release source sets. The screenshot helper writes to /workspace/work in the test environment. Adjust that destination for a local run.

From the disposable project root with Java 8 and ForgeGradle dependencies available, run

```sh
dir=src/main/resources/assets/projecthollow/shaders
cp verification/vfx/Gallery.java src/main/java/hollow/
cp "$dir/probe.vert" "$dir/mismatch.vert"
cp verification/vfx/mismatch.frag "$dir/"
./gradlew runClient
```

Look for ten VFXTEST checks ending in true, along with an intentional link error and an intentional strip exception. The incompatible varying declarations must link unsuccessfully. A nested draw inside a bound program simulates a foreign pass. The client creates an unspawned Annaza to exercise marker delivery and sprite replacement through the actual hook. It throws inside a geometry callback after changing color and model-view state. The next call must retain the original effects. The test validates the selected GL state and another shader bind after recovery.

Do not ship the test controller or mismatch shaders.
