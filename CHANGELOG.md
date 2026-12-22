# CHAOS ENGINE Changelog

## 1.0.0 - 2026-12-21

### Added
- 19 concrete gameplay modifiers across 12 categories
- ModifierRegistry with dependency resolution
- ModifierManager for activate/deactivate/stop
- CompatibilityEngine with STRICT, SMART, CHAOS modes
- ConfigurationManager with load/save/reset
- PresetRegistry with 100 built-in challenge presets
- ChallengeBuilder for composing custom challenges
- RandomChallengeGenerator for random challenge generation
- DependencyResolver for modifier dependencies
- EffectScheduler for scheduling modifier effects
- WorldStateManager for world state tracking

### GUI
- MainChaosScreen (Dashboard) - shows modifier/preset counts, compatibility mode
- ChallengeBrowserScreen - searchable preset list with activate/deactivate/favorite
- ChallengeBuilderScreen - compose custom challenges from modifiers
- RandomChallengeScreen - generate random challenges with options
- ActiveModifiersScreen - view and disable active modifiers
- CompatibilityScreen - view modifier compatibility
- ConfigurationScreen - edit configuration values
- AboutScreen - mod information and controls

### Commands
- `/chaos` - help
- `/chaos gui` - open GUI
- `/chaos help` - help
- `/chaos presets` - list presets
- `/chaos list` - list modifiers
- `/chaos enable <id>` - enable modifier
- `/chaos disable <id>` - disable modifier
- `/chaos random` - generate random challenge
- `/chaos stop` - stop all modifiers
- `/chaos config` - config help
- `/chaos save` - save custom preset
- `/chaos load` - load preset
- `/chaos reset` - reset all

### Keybindings
- C - Open CHAOS ENGINE GUI
- G - Debug info (active modifier count)
- ESC - Close screen

### Rebranding
- Project renamed from previous name to CHAOS ENGINE
- All creator-specific references removed from Java code, GUI text, logs, metadata
- Preset file renamed to `data/challenge_presets.json`
- 100 researched presets retained with attribution metadata

### Technical
- Minecraft 26.3 target
- Fabric Loader 0.19.5
- Java 25
- Fabric API on compile classpath
- Extraction-based GUI rendering (extractRenderState)
- Client/server separation via ChaosEngineClient façade
- Command registrar using Brigadier StringArgumentType

### Fixed
- Preset loading: fixed resource path (leading slash) and InputStream reading
- GUI compilation: replaced StringWidget with FocusableTextWidget, fixed override mismatches
- Client API: added ChaosEngineClient interface + DefaultChaosEngineClient implementation
- Keybinding: added tick handler to open GUI on C press

### Known Issues
- Mod icon missing (ModMenu shows warning)
- GUI not verified in-game (cannot interact with Minecraft window from build environment)
- Configuration persistence not tested in-game
- Fabric API event hooks in placeholder mode
