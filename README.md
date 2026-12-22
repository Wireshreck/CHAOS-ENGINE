# CHAOS ENGINE

**A massive collection of independently configurable Minecraft gameplay modifiers.**

One mod. Hundreds of modifiers. Thousands of possible combinations.

## What is CHAOS ENGINE?

CHAOS ENGINE is a Minecraft Fabric mod that provides a universal modifier framework for unusual gameplay mechanics. Each gameplay modifier is independently configurable, enabling thousands of possible challenge combinations.

The mod currently includes **19 concrete gameplay modifiers** across 8 categories, a full compatibility engine, challenge builder, random generator, and **100 researched presets** based on popular Minecraft challenge concepts.

## Features

### Modifiers (19 implemented)

**Mobs (7):**
- RandomMobSpeed - Every mob gets random movement speed
- RandomMobHealth - Every mob gets random max health
- RandomMobSize - Every mob gets random body scale
- DuplicateOnDamage - Mobs split when damaged
- MobArmy - Killed mobs join your army as pets
- MobsInvisible - All mobs become invisible
- MobsGlowing - All mobs glow through walls

**Entities (2):**
- RandomEntityAbility - Random potion effects on entity load
- ExplodeOnDeath - Mobs explode when killed

**Blocks (2):**
- GolemOnBlockBreak - Breaking blocks spawns iron golems
- BlockBreakEvent - Random events triggered by breaking blocks

**Player (5):**
- TeleportOnKill - Teleport when killing mobs
- NoFallDamage - Remove all fall damage
- PlayerSpeed - Modify player movement speed
- PlayerScale - Modify player body scale
- PlayerAttribute - Base class for attribute modifiers

**Items (1):**
- RandomItemEffect - Random potion effects when using items

**Villagers (1):**
- VillagerAutoWork - Villagers automatically perform their jobs

**World (1):**
- SingleBiome - Entire world becomes one biome (via mixin)

**Environment (1):**
- RandomWeather - Weather changes randomly on interval

### Framework

- **Universal Modifier System**: Every modifier implements a common interface with unique ID, display name, description, category, activation state, configuration parameters, dependencies, conflicts, priority, activation/deactivation conditions, duration, cooldown, multiplayer behavior, and save/load behavior.
- **Compatibility Engine**: Three modes - STRICT (only confirmed compatible), SMART (auto-resolve conflicts), CHAOS (experimental with warnings). Handles dependency resolution, conflict detection, priority-based resolution, parameter merging, and exclusive resource management.
- **Parameter System**: Every modifier exposes configurable parameters with defaults, valid ranges, validation, descriptions, and GUI control hints (sliders, toggles, dropdowns, searchable selectors).
- **Lifecycle Management**: Proper enable/disable/cleanup with resource cleanup. Inactive modifiers consume negligible resources.
- **Centralized Scheduling**: EffectScheduler with per-tick budget prevents uncontrolled loops. Event-driven operations for efficiency.
- **Configuration Persistence**: Gson-based persistence for global config, presets, challenges, and state.

### Presets

**100 presets** based on popular Minecraft "Minecraft But..." challenge concepts and short-form content trends. Each preset includes:
- Description and gameplay concept
- Required mechanics
- Configurable parameters
- Compatibility metadata
- Difficulty classification
- Implementation status

### Challenge Builder

Create custom challenges with:
- Multi-selection of modifiers
- Individual parameter editing
- Activation conditions (on kill, on block break, on damage, on advancement, on dimension enter, every N ticks, on item use)
- Durations and cooldowns
- Activation sequences
- Save, load, duplicate, export, import

### Random Challenge Generator

Generate playable challenges with:
- Difficulty levels: Easy, Normal, Hard, Insanity, Completely Random
- Modifier count control
- Category filters
- Negative effect inclusion toggle
- World modification inclusion toggle
- Compatibility strictness control
- Reroll functionality

### Compatibility Engine

- **STRICT mode**: Only confirmed compatible combinations permitted
- **SMART mode**: Auto-resolves conflicts by priority
- **CHAOS mode**: Experimental combinations with warnings

Each modifier declares:
- Systems it reads and modifies
- Required dependencies
- Conflicting modifiers
- Exclusive resources
- Priority
- Stacking support
- Parameter mergeability
- World data destructiveness

### Multiplayer Support

- Server-authoritative gameplay
- Client/server synchronization design
- Shared modifier configurations
- Synchronized challenge state
- Player-specific and global modifiers
- Server-side compatibility validation

## Installation

### Requirements

- Minecraft 26.3
- Fabric Loader 0.19.3+
- Java 25
- Fabric API 0.161.0+26.3

### Install

Copy `build/chaos-engine.jar` to your `mods/` directory.

The mod is currently installed in:
```
C:\Users\User\AppData\Roaming\.minecraft\modpacks\ed5f19fc-1fe7-30d3-9b17-59bdf3a42c6f\mods\chaos-engine.jar
```

### Backup

A backup of the existing installation was created at:
```
/tmp/chaos-backup/
```
Contains: mods/, config/, saves/

## Commands

- `/chaos help` - Show help
- `/chaos presets` - List available presets
- `/chaos enable <id>` - Enable a modifier
- `/chaos disable <id>` - Disable a modifier
- `/chaos list` - List active modifiers
- `/chaos random` - Generate random challenge
- `/chaos stop` - Stop all active modifiers
- `/chaos config` - Open configuration
- `/chaos save <name>` - Save current challenge
- `/chaos load <name>` - Load a saved challenge
- `/chaos reset` - Reset all settings

## Project Structure

```
chaos-engine/
├── src/main/java/com/chaosengine/
│   ├── api/                    # GameModifier interface
│   ├── compatibility/          # ChaosBiomeHook (mixin bridge)
│   ├── core/                   # Framework core
│   │   ├── Modifier.java       # Universal modifier contract
│   │   ├── GameModifier.java   # Minecraft hooks extension
│   │   ├── ModifierManager.java # Lifecycle, event dispatch
│   │   ├── ModifierRegistry.java # Independent registration
│   │   ├── EffectScheduler.java # Centralized scheduling
│   │   ├── CompatibilityEngine.java # STRICT/SMART/CHAOS
│   │   ├── DependencyResolver.java # Topological ordering
│   │   ├── ParameterSpec.java  # Parameter validation
│   │   ├── ConfigurationManager.java # Gson persistence
│   │   ├── WorldStateManager.java # Per-world state
│   │   └── ...
│   ├── effects/                # Concrete modifiers
│   │   ├── mobs/               # Mob modifiers (7)
│   │   ├── entities/           # Entity modifiers (2)
│   │   ├── blocks/             # Block modifiers (2)
│   │   ├── player/             # Player modifiers (5)
│   │   ├── items/              # Item modifiers (1)
│   │   ├── villagers/          # Villager modifiers (1)
│   │   ├── world/              # World modifiers (1)
│   │   └── environment/        # Environment modifiers (1)
│   ├── preset/                # Preset system
│   │   ├── Preset.java         # Preset data model
│   │   ├── PresetRegistry.java # Preset loading/search
│   │   ├── ChallengeBuilder.java # CRUD for challenges
│   │   ├── RandomChallengeGenerator.java # Random generation
│   │   └── ...
│   └── mixin/                 # Mixins
│       └── BiomeManagerMixin.java
├── src/test/java/             # Unit tests (24 tests)
├── research/                  # Research data
│   ├── challenge_presets.json # 100 presets
│   ├── mod_inventory.json     # 47 installed mods
│   ├── mod_compatibility_report.md
│   └── ...
├── build/                     # Build output
│   └── chaos-engine.jar       # Compiled mod JAR
└── README.md
```

## Building

```bash
# Run the build script (Windows PowerShell)
powershell -NoProfile -ExecutionPolicy Bypass -File tools/build.ps1
```

The build script:
1. Compiles 47 source files
2. Compiles 2 test files
3. Runs 24 JUnit tests
4. Produces `build/chaos-engine.jar`

## Compatibility

The mod is designed to be compatible with oth
