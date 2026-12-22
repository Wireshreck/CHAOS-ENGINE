# GUI Compilation Errors

Source: logs/gui_stabilisation_build.log
Build command: powershell -NoProfile -ExecutionPolicy Bypass -File tools/build.ps1
Result: FAILED
Main source count compiled: all main sources attempted
Total errors reported: 290 (first 100 shown, of 290 total)

## 1. Missing classes or imports

### 1.1 DrawContext / Screen / Widget / component / widget package
Affected files:
- ConfigurationScreen.java
- RandomChallengeScreen.java

Problems:
- `net.minecraft.client.gui.DrawContext` not found
- `net.minecraft.client.gui.Screen` not found
- `net.minecraft.client.gui.Widget` not found
- `net.minecraft.client.gui.component.Button` not found
- `net.minecraft.client.gui.component.TextWidget` not found
- `net.minecraft.client.gui.widget.*` not found

Interpretation:
- These files import old GUI types that do not exist on the 26.3 compile classpath.
- They also declare `render(DrawContext,...)` which does not match the current screen model used by ChaosScreen.

### 1.2 Brigadier argument types
Affected file: ChaosCommandRegistrar.java

Problems:
- `com.mojang.brigadier.arguments.IntegerArgument` not found
- `com.mojang.brigadier.arguments.StringArgument` not found

Interpretation:
- The command registrar uses Brigadier argument classes directly.
- Whether these are available depends on the exact Brigadier / Fabric Command API mapping on this classpath.
- This is a real dependency/import mismatch and must be resolved against the jars on disk.

### 1.3 Input constants
Affected file: ChaosScreen.java

Problems:
- `net.minecraft.client.input.KeyboardKey` not found
- `key.getKey()` not found on KeyEvent

Interpretation:
- The key handling code uses an outdated input API.

## 2. Incorrect Minecraft 26.3 API usage

### 2.1 Screen navigation
Affected files:
- ChaosScreen.java
- ActiveModifiersScreen.java

Problems:
- `setScreen(Screen subclass)` is called as if it exists on the current Screen base class, but it does not resolve.
- This means the current base class does not expose screen switching the way these screens expect.

### 2.2 Widget building
Affected file: ActiveModifiersScreen.java

Problems:
- `Builder.height(int)` not found

Interpretation:
- Button builder usage is wrong for this API version.

### 2.3 Graphics variable scope
Affected file: ChallengeBrowserScreen.java

Problems:
- `g` is used in `buildWidgets()` but is not available there.

Interpretation:
- Graphics are only available during render/extraction, not during widget construction.

### 2.4 Fabric API client fields
Affected files:
- ChaosEngineClientInitializer.java
- DefaultChaosEngineClient.java

Problems:
- `client.gui.currentScreen` not found
- `client.inGameHud` not found

Interpretation:
- The current Minecraft client type does not expose those members the way the code expects.

## 3. Fabric API mismatches

### 3.1 Command registrar imports
Already covered in 1.2.

### 3.2 Command registrar entrypoint
Affected file: fabric.mod.json

Problem:
- `ChaosCommandRegistrar` implements `ModInitializer` and registers via `CommandRegistrationCallback.EVENT.register(...)`, but it is not declared in `fabric.mod.json` entrypoints.
- This is not a compile error yet, but it is an integration risk.

## 4. Missing methods

### 4.1 ChaosEngine client API
Affected files:
- ChaosScreen.java
- DefaultChaosEngineClient.java
- ChaosEngineClientInitializer.java

Problems:
- `ChaosEngine.getClientApi()` not found
- `ChaosEngine.setClientApi(...)` not found
- `ChaosEngine.getChallengeBuilder()` not found
- `ChaosEngine.getRandomGenerator()` not found

Interpretation:
- The entrypoint does not expose the client API or the challenge services that the GUI and command layer expect.

## 5. Incorrect method signatures

### 5.1 ScrollableList
Affected file: ScrollableList.java

Problems:
- Does not override `updateWidgetNarration(NarrationElementOutput)`
- `AbstractWidget` constructor expects a `Component` label
- `extractWidgetRenderState` is called via super incorrectly
- `isDisplayed()` not found
- `predicate` is final and assigned in a way that fails

Interpretation:
- ScrollableList is written against a different widget contract.

### 5.2 ChaosScreen render/extraction
Affected file: ChaosScreen.java

Problems:
- `@Override` on `extractRenderState` does not match a supertype method
- `additionalText` does not exist
- `super.mouseClicked(double,double,int)` does not match `ContainerEventListener.mouseClicked(MouseButtonEvent,boolean)`

Interpretation:
- ChaosScreen is close to the right model but not yet aligned to the exact 26.3 base screen API.

## 6. Type mismatches

### 6.1 ActiveModifiersScreen
Problems:
- `font` referenced as if static from a non-static context in inner class rendering
- `snackbars` referenced but not declared in that screen

### 6.2 RandomChallengeScreen / ConfigurationScreen
Problems:
- Mix extraction-based screen with old `render(DrawContext...)` and old widget types
- Reference `contentPanel` which is not declared

### 6.3 ChallengeBrowserScreen / ChallengeBuilderScreen / others
Problems:
- Many screens call `client()` as if it is a Minecraft instance method, but it is not
- Many screens call methods that only make sense on a custom client façade, not on Minecraft

## 7. Syntax errors

No standalone syntax errors were observed as the dominant failure.
The failures are overwhelmingly unresolved symbols and contract mismatches.

## 8. Missing dependencies

Unconfirmed but possible:
- Exact Brigadier argument classes on this Fabric Command API version
- Exact Screen base API for 26.3(client side)

Confirmed present:
- `libs/fabric-command-api-v2-3.1.2+fcdff87f5d.jar`
- Fabric Loader jar path exists
- `javac 25.0.5` available

## 9. Client/server separation problems

The GUI code is client code, but:
- It frequently calls `ChaosEngine.getModifierManager()` and similar server-side entrypoint methods directly.
- It frequently calls `client()` as if it were Minecraft.
- It expects a custom `ChaosEngineClient` façade through `ChaosEngine.getClientApi()`, but that façade is not exposed by `ChaosEngine`.

This is the central architecture bug. The GUI must access the custom client façade, and the façade must expose only client-safe services.

## 10. Other issues

### 10.1 Stale build output
- build/classes does not contain the new client or GUI classes
- build/chaos-engine.jar contains the old server-only classes and `data/creator-specific_challenges.json`
- The build script only compiles, it does not package the JAR

### 10.2 Rebranding incomplete in code
- ChaosEngine.java still uses creator-specific naming and loads `data/creator-specific_challenges.json`

### 10.3 Entrypoint metadata incomplete
- fabric.mod.json declares only `main`
- No `client` entrypoint
- No entrypoint for the command registrar if it is to be a ModInitializer

### 10.4 Untested backend dependencies
- The following were not read in this audit and may still have their own compile issues once the GUI layer is fixed:
  - api/GameModifier.java
  - core/ChaosConfig.java
  - core/ModifierContext.java
  - core/ModifierRegistry.java
  - core/ParameterSpec.java
  - core/EffectScheduler.java
  - core/DependencyResolver.java
  - core/WorldStateManager.java
  - preset/ActivationCondition.java
  - preset/Challenge.java
  - preset/ModifierActivation.java
  - effects/BaseModifier.java
  - effects/ModifierLibrary.java
  - effects/GameHelpers.java
  - All concrete modifier implementations
  - mixin/BiomeManagerMixin.java
  - compatibility/ChaosBiomeHook.java

## 11. Fix order

1. Fix ChaosEngine first:
   - add client API field and getter/setter
   - add ChallengeBuilder and RandomChallengeGenerator fields and getters
   - rebrand preset loading to `data/challenge_presets.json`
   - keep server-side entrypoint semantics unchanged

2. Fix ChaosEngineClient interface and DefaultChaosEngineClient:
   - expose only client-safe operations
   - add missing services the screens need, or route them through existing entrypoint getters
   - fix screen opener implementation to use real 26.3 client GUI switching

3. Fix ScrollableList to the actual AbstractWidget contract

4. Fix ChaosScreen to the actual Screen extraction contract

5. Fix the two mixed screens:
   - RandomChallengeScreen
   - ConfigurationScreen

6. Fix ChallengeBrowserScreen, ChallengeBuilderScreen, ActiveModifiersScreen, CompatibilityScreen, AboutScreen to use the real client field and real API

7. Fix command registrar imports if Brigadier types are wrong for this classpath

8. Fix fabric.mod.json entrypoints

9. Recompile main sources

10. Compile and run tests

11. Package JAR from real build/classes + staging

12. Verify JAR contents and SHA256
