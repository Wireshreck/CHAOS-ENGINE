# GUI Stabilisation Audit

Date: 2026-12-21
Workspace: C:\Users\User\Documents\ChaosEngine
Minecraft target: 26.3
Fabric Loader target: 0.19.5
Java target: 25

## 1. Actual source inventory

### Main Java sources
Path: src/main/java/com/chaosengine

- ChaosEngine.java
- api/GameModifier.java
- client/ChaosEngineClient.java
- client/DefaultChaosEngineClient.java
- client/ChaosEngineClientInitializer.java
- client/gui/AboutScreen.java
- client/gui/ActiveModifiersScreen.java
- client/gui/ChallengeBrowserScreen.java
- client/gui/ChallengeBuilderScreen.java
- client/gui/ChaosScreen.java
- client/gui/CompatibilityScreen.java
- client/gui/ConfigurationScreen.java
- client/gui/MainChaosScreen.java
- client/gui/RandomChallengeScreen.java
- client/gui/ScrollableList.java
- command/ChaosCommandRegistrar.java
- compatibility/ChaosBiomeHook.java
- core/ChaosConfig.java
- core/CompatibilityEngine.java
- core/ConfigurationManager.java
- core/DependencyResolver.java
- core/EffectScheduler.java
- core/Modifier.java
- core/ModifierContext.java
- core/ModifierManager.java
- core/ModifierRegistry.java
- core/ParameterSpec.java
- core/ValidationException.java
- core/WorldStateManager.java
- effects/BaseModifier.java
- effects/GameHelpers.java
- effects/ModifierLibrary.java
- effects/blocks/BlockBreakEventModifier.java
- effects/blocks/GolemOnBlockBreakModifier.java
- effects/entities/ExplodeOnDeathModifier.java
- effects/entities/RandomEntityAbilityModifier.java
- effects/environment/RandomWeatherModifier.java
- effects/items/RandomItemEffectModifier.java
- effects/mobs/AbstractAttributeRandomizer.java
- effects/mobs/DuplicateOnDamageModifier.java
- effects/mobs/MobArmyModifier.java
- effects/mobs/MobEffectModifier.java
- effects/mobs/MobsGlowingModifier.java
- effects/mobs/MobsInvisibleModifier.java
- effects/mobs/RandomMobHealthModifier.java
- effects/mobs/RandomMobSizeModifier.java
- effects/mobs/RandomMobSpeedModifier.java
- effects/player/NoFallDamageModifier.java
- effects/player/PlayerAttributeModifier.java
- effects/player/PlayerScaleModifier.java
- effects/player/PlayerSpeedModifier.java
- effects/player/TeleportOnKillModifier.java
- effects/villagers/VillagerAutoWorkModifier.java
- effects/world/SingleBiomeModifier.java
- mixin/BiomeManagerMixin.java
- preset/ActivationCondition.java
- preset/Challenge.java
- preset/ChallengeBuilder.java
- preset/ModifierActivation.java
- preset/Preset.java
- preset/PresetRegistry.java
- preset/RandomChallengeGenerator.java

### Test sources
- src/test/java/com/chaosengine/CoreFrameworkTest.java
- src/test/java/com/chaosengine/TestModifier.java

### Counts
- Main Java source files: 54
- GUI source files: 10
- Command source files: 1
- Client initializer files: 3 (interface, default impl, client initializer)
- Test source files: 2

## 2. Compiled bytecode currently on disk

build/classes currently contains only the old server-side tree:
- api/GameModifier
- compatibility/ChaosBiomeHook
- core/* (including CompatibilityEngine, ConfigurationManager, DependencyResolver, EffectScheduler, Modifier, ModifierContext, ModifierManager, ModifierRegistry, ParameterSpec, ValidationException, WorldStateManager)
- effects/* (all concrete modifiers)
- mixin/BiomeManagerMixin
- preset/* (ActivationCondition, Challenge, ChallengeBuilder, ModifierActivation, Preset, PresetRegistry, RandomChallengeGenerator)

Missing from build/classes:
- ChaosEngineClient
- DefaultChaosEngineClient
- ChaosEngineClientInitializer
- ChaosCommandRegistrar
- All GUI classes
- The new ChaosEngine entrypoint (it is tracked in git, but the compiled classes are not present in build/classes)

## 3. JAR state

build/chaos-engine.jar:
- Exists
- Size: 115758 bytes
- SHA256: de09b6c686420276e361a0b12fe78ce71a911803348a2a95a642868f95f10344
- Contents: old server-side classes only
- Includes data/creator-specific_challenges.json, NOT data/challenge_presets.json
- Includes fabric.mod.json

The JAR is stale relative to the current tracked source tree.

## 4. Data file state

- data/challenge_presets.json exists on disk
- Size: 144930 bytes
- Top-level keys: generatedAt, verifiedCount, requestedCount, method, limitations, challenges
- Preset count: 100
- This file is tracked in git at HEAD
- Staging copy still exists at build/staging/data/creator-specific_challenges.json for JAR inclusion convenience

## 5. Rebranding status

Files that still contain creator-specific-specific references:
- src/main/java/com/chaosengine/ChaosEngine.java
  - field: creator-specificPresets
  - method: loadcreator-specificPresets()
  - path literal: data/creator-specific_challenges.json
  - resource lookup: data/creator-specific_challenges.json
  - getter: getcreator-specificPresets()
- README.md still describes "100 researched creator-specific presets" and references creator-specific challenge videos in places
- build/staging/data/creator-specific_challenges.json still exists

Files that are already rebranded:
- fabric.mod.json
- data/challenge_presets.json
- client layer files
- command registrar
- most GUI files

## 6. Client API architecture status

Interface: ChaosEngineClient
- Declares screen openers
- Declares presetRegistry(), modifiers(), activeModifierIds(), activeChallenges(), compatibilityEngine(), modifierParameters(), challengeBuilder(), randomGenerator(), configurationManager()

DefaultChaosEngineClient:
- Implements screen openers via Minecraft.getInstance().gui.setScreen(...)
- Implements presetRegistry(), modifiers(), activeModifierIds(), compatibilityEngine(), modifierParameters(), configurationManager()
- Does NOT implement challengeBuilder() correctly: it calls ChaosEngine.getChallengeBuilder() which does not exist yet
- Does NOT implement randomGenerator() correctly: it calls ChaosEngine.getRandomGenerator() which does not exist yet
- Does NOT implement activeChallenges()
- Does NOT implement saveCustomPreset(...) or modifierManager() or presetRegistry() access in the form some screens expect

Mismatch examples:
- ChallengeBrowserScreen calls client().presetRegistry() -> OK
- ChallengeBrowserScreen calls client().presetRegistry() indirectly via ChaosEngine.getPresetRegistry() for activation -> OK
- ChallengeBuilderScreen calls client().saveCustomPreset(preset) -> NOT in interface
- RandomChallengeScreen calls client().modifierManager() -> NOT in interface
- RandomChallengeScreen calls client().modifierRegistry() -> NOT in interface
- RandomChallengeScreen calls client().challengeBuilder() -> interface exists but impl calls missing entrypoint getter
- RandomChallengeScreen calls client().randomGenerator() -> interface exists but impl calls missing entrypoint getter
- ConfigurationScreen calls client().textRenderer and client().inGameHud -> NOT in interface
- Several screens call client().inGameHud directly -> NOT in interface

## 7. Entrypoint / mod metadata status

fabric.mod.json:
- id: chaos-engine
- entrypoints.main: [com.chaosengine.ChaosEngine]
- No entrypoints.client declared
- depends includes fabric-api: *

Consequence:
- ChaosEngineClientInitializer is not declared to Fabric Loader
- Even if it compiles, it will not be invoked unless added to entrypoints.client

## 8. Command registrar status

ChaosCommandRegistrar:
- implements ModInitializer
- registers via CommandRegistrationCallback.EVENT.register(...)
- Has a static wireClientApi(ChaosEngineClient) method
- Implements /chaos help, gui, list, presets, preset, enable, disable, random, stop, config, save, load, reset

Concerns:
- It is itself a ModInitializer and also registers via callback. That is acceptable if it is declared as a main entrypoint, but it is not declared in fabric.mod.json at all.
- Importing net.fabricmc.api.ModInitializer and net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback requires Fabric API jars on the compile classpath.
- The build script picks up libs/*.jar, and build/staging contains fabric-command-api-v2. Whether the libs folder actually contains that jar needs confirmation before build.

## 9. Build script behaviour

tools/build.ps1:
- Uses fabric-loader jar from versions/fabric-loader-0.19.5-26.3/
- Uses game libs from AppData/.minecraft/libraries/**/*.jar
- Uses mod libs from libs/*.jar
- Compiles main sources to build/classes
- Optionally compiles tests to build/test-classes
- Optionally runs JUnit platform console standalone
- Does NOT assemble the JAR

JAR assembly is currently manual:
- Staging dir: build/staging
- Contains fabric.mod.json and data/
- JAR built from staging + build/classes

## 10. Minecraft 26.3 GUI API observations

From the current sources and the prior research:
- Base screen: net.minecraft.client.gui.screens.Screen
- Render extraction: extractRenderState(GuiGraphicsExtractor, int mouseX, int mouseY, float delta)
- Widget render extraction: extractWidgetRenderState(GuiGraphicsExtractor, int mouseX, int mouseY, float delta)
- Graphics: GuiGraphicsExtractor
- Button: net.minecraft.client.gui.components.Button.Builder
  - size(int,int) exists
  - width(int) and height(int) also used in code
- StringWidget: used with x,y,w,h,Component,int color in some screens, and with x,y,w,h,Component,Font in others
- EditBox: used with font, x, y, w, h, Component
- Font: Minecraft.getInstance().font
- TextRenderer: some screens reference client().textRenderer
- DrawContext: referenced in RandomChallengeScreen and ConfigurationScreen, but those files also use extractRenderState
- Deprecated/removed types still present in some files: DrawContext, TextFieldWidget, Widget, TextWidget, contentPanel references

The GUI code is therefore a mix of at least two rendering models:
- Extraction-based screens: ChaosScreen, MainChaosScreen, ChallengeBrowserScreen, ChallengeBuilderScreen, ActiveModifiersScreen, CompatibilityScreen, AboutScreen
- Mixed/old-model screens: RandomChallengeScreen, ConfigurationScreen

## 11. File correctness assessment

### Likely correct as-is for 26.3
- ChaosScreen
- ScrollableList
- MainChaosScreen
- ChallengeBrowserScreen
- ChallengeBuilderScreen
- ActiveModifiersScreen
- CompatibilityScreen
- AboutScreen
- ChaosEngineClient interface
- DefaultChaosEngineClient screen openers
- ChaosEngineClientInitializer (subject to entrypoint registration)
- ChallengeBuilder
- RandomChallengeGenerator
- Modifier.java
- ModifierManager.java
- CompatibilityEngine.java
- ConfigurationManager.java
- Preset.java
- PresetRegistry.java

### Incorrect or incomplete
- RandomChallengeScreen.java: mixes DrawContext/TextFieldWidget/Widget/TextWidget with extractRenderState; references contentPanel; uses client methods not in interface
- ConfigurationScreen.java: same mixed model problem; references contentPanel; references client().textRenderer
- DefaultChaosEngineClient.java: missing challengeBuilder/randomGenerator backing, missing activeChallenges, missing methods some screens call
- ChaosEngineClient.java: missing methods some screens call
- ChaosEngine.java: creator-specific naming and missing backing getters
- fabric.mod.json: missing client entrypoint and missing command registrar entrypoint
- data loading path in ChaosEngine.java: still creator-specific filename

### Needs verification before claiming correctness
- libs/ contents: must confirm fabric-command-api-v2 and other Fabric API jars are present
- GameModifier.java, ModifierContext.java, ModifierRegistry.java, ParameterSpec.java, ChaosConfig.java, EffectScheduler.java, DependencyResolver.java, WorldStateManager.java, ActivationCondition.java, Challenge.java, ModifierActivation.java: not read in this audit pass; compilation depends on them

## 12. Current Git status

- Branch: master
- HEAD: 92e7fc3 Rebrand mod to CHAOS ENGINE with full client GUI, commands, and config services
- Remotes: gh -> https://github.com/Wireshreck/CHAOS-ENGINE.git
- Working tree: clean except for untracked scratch Python files
- Untracked files: gen_builder.py, gentest.py, inspect_descbox.py, roundtrip_test.py, rt_out.txt, t1.py, t2.py, t3.py, t4.py, z_double_bs_inner.py, z_single_bs_inner.py

## 13. Immediate blockers to a clean build

1. Client/server API mismatch between GUI screens and ChaosEngineClient/DefaultChaosEngineClient.
2. Mixed rendering API in RandomChallengeScreen and ConfigurationScreen.
3. Missing backing entrypoint getters in ChaosEngine for ChallengeBuilder and RandomChallengeGenerator.
4. Missing client entrypoint declaration in fabric.mod.json.
5. Missing command registrar entrypoint declaration if it is to be a ModInitializer.
6. Possible missing Fabric API jars in libs/ for command registrar imports.
7. Stale JAR and stale compiled classes.

## 14. Recovery order

1. Confirm Fabric API jars present in libs/.
2. Align ChaosEngineClient interface with what screens actually need.
3. Align DefaultChaosEngineClient with the interface and with the services ChaosEngine actually exposes.
4. Add backing fields and getters to ChaosEngine for ChallengeBuilder and RandomChallengeGenerator.
5. Rebrand data loading in ChaosEngine to challenge_presets.json.
6. Rewrite RandomChallengeScreen and ConfigurationScreen to one consistent 26.3 model.
7. Update fabric.mod.json entrypoints.
8. Compile main sources.
9. Compile and run tests.
10. Assemble JAR from real build/classes + staging.
11. Verify JAR contents and SHA256.
