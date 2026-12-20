# Install Crimson Ascension 0.0.7

1. Stop the game and server. Back up the entire world, including playerdata, region files and data, along with the config directory and previous mod JAR. Upgrade a copy first.
2. Use 64-bit Java 8 and the [Forge installer for Minecraft 1.12.2](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html). Select build 14.23.5.2860. Launch the Forge profile once and exit.
3. Place only [projecthollow-0.0.7.jar](downloads/projecthollow-0.0.7.jar) in the instance's mods folder for this mod. Replace earlier Project Hollow builds, including development builds. Install the identical file on each client and the dedicated server. Leave the source ZIP outside mods.
4. Start Forge. Check that Mods lists Project Hollow 0.0.7. On a server, check that both ends agree on 0.0.7 and the world loads without missing registry entries. Stop and investigate any missing mappings before accepting changes.
5. After first-death awakening, press K to toggle the System. Aim at the panel, left click to select and right click to return. Left clicks also attack or mine while browsing. Verify level, XP and available points. Operators can use `/phsystem <player> inspect`. A saved fight resumes from a safe idle, discarding transient attacks and hazards.

## Graphics

Close the client before editing config/projecthollow.cfg. On slower hardware start with `S:vfxQuality=LOW`. HIGH is the default and ULTRA increases geometry. Use `B:vfxShaders=false` for fixed-function rendering. A shader compilation failure also selects this fallback. Restart after changing settings. A conflicting active shader can cause the optional pass to be skipped. The legacy layer remains available.

## Recovery

If an upgrade fails, stop the server and restore the previous world, config and matching client and server JARs together. Avoid opening upgraded saves with an older mod. Existing customized configuration values can differ from published defaults.
