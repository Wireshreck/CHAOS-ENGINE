# CHAOS ENGINE Handoff

## Current State

The mod compiles, packages, and loads in-game successfully.

- **Build:** `powershell -NoProfile -ExecutionPolicy Bypass -File tools/build.ps1`
- **Package:** `powershell -NoProfile -ExecutionPolicy Bypass -File tools/package_jar.ps1`
- **Install:** Copy `build/chaos-engine.jar` to modpack `mods/` directory
- **Launch:** `python launch_offline.py --version fabric-loader-0.19.5-26.3 --username wireshreck --memory 8`

## Key Files

- `src/main/java/com/chaosengine/ChaosEngine.java` - entrypoint, preset loading, client API
- `src/main/java/com/chaosengine/client/ChaosEngineClientInitializer.java` - keybindings, client API install
- `src/main/java/com/chaosengine/client/gui/` - 10 GUI screen files
- `src/main/java/com/chaosengine/command/ChaosCommandRegistrar.java` - `/chaos` commands
- `build/staging/fabric.mod.json` - mod metadata
- `build/staging/data/challenge_presets.json` - 100 presets (144930 bytes)
- `tools/build.ps1` - compile + test build script
- `tools/package_jar.ps1` - JAR packaging script

## Known Issues

1. **Mod icon missing** - ModMenu warns about broken icon. Add a 64x64 or 128x128 PNG to `build/staging/` and reference it in `fabric.mod.json` `icons` field.
2. **GUI not verified in-game** - Cannot interact with Minecraft window from this environment. User should press C to verify GUI opens.
3. **Configuration persistence** - Config saves to `config/chaos-engine/` but not tested in-game.

## To Verify In-Game

1. Launch modpack
2. Press C to open GUI
3. Navigate between screens using tabs
4. Test challenge browser (search, filter, activate/deactivate)
5. Test challenge builder (select modifiers, save custom preset)
6. Test random generator (generate, activate)
7. Test active modifiers list
8. Test configuration screen
9. Press G for debug info
10. Use `/chaos gui` command to open GUI
11. Check `latest.log` for errors

## Backups

- Pre-install backup: `backups/chaos-engine-pre-install-20261221-213141.jar` (old build, 123741 bytes)
