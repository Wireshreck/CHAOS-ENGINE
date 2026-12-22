// ChaosEngine.java - Fabric mod entrypoint
package com.chaosengine;

import com.chaosengine.client.ChaosEngineClient;
import com.chaosengine.core.*;
import com.chaosengine.effects.ModifierLibrary;
import com.chaosengine.preset.ChallengeBuilder;
import com.chaosengine.preset.Preset;
import com.chaosengine.preset.PresetRegistry;
import com.chaosengine.preset.RandomChallengeGenerator;
import com.chaosengine.api.GameModifier;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

/**
 * CHAOS ENGINE - The main mod entrypoint.
 * Minecraft 26.3 | Fabric Loader 0.19.5 | Java 25
 *
 * Server-side gameplay core.
 * Client-facing operations are exposed through ChaosEngineClient, installed by the
 * client initializer. GUI and commands must use the client façade, not Minecraft
 * internals.
 */
public class ChaosEngine implements ModInitializer {

    public static final Logger LOG = LoggerFactory.getLogger("ChaosEngine");

    public static ChaosConfig CONFIG;

    public static ModifierManager modifierManager;
    public static EffectScheduler effectScheduler;
    public static ModifierRegistry modifierRegistry;
    public static CompatibilityEngine compatibilityEngine;
    public static ConfigurationManager configurationManager;
    public static WorldStateManager worldStateManager;
    public static PresetRegistry presetRegistry;
    public static DependencyResolver dependencyResolver;
    public static ChallengeBuilder challengeBuilder;
    public static RandomChallengeGenerator randomGenerator;

    private static ChaosEngineClient clientApi;

    private static boolean serverStarted = false;
    private static final Set<String> registeredModifiers = new HashSet<>();
    private static final Map<String, Set<String>> playerModifiers = new HashMap<>();
    private static List<Preset> builtInPresets;

    @Override
    public void onInitialize() {
        LOG.info("CHAOS ENGINE v1.0.0 Initializing");
        LOG.info("Minecraft 26.3 | Fabric 0.19.5 | Java 25");

        try {
            initializeConfiguration();
            initializeWorldState();
            initializeRegistries();
            initializeCompatibility();
            initializeDependencies();
            initializeScheduling();
            initializeModifierManager();
            loadBuiltInPresets();
            initializeChallengeServices();
            registerAllModifiers();
            hookGameEvents();

            LOG.info("All systems initialized. " + registeredModifiers.size() + " modifiers registered.");
            LOG.info("CHAOS ENGINE ready.");
        } catch (Exception e) {
            LOG.error("FATAL: Chaos Engine initialization failed", e);
        }
    }

    private void initializeConfiguration() {
        LOG.debug("Initializing configuration...");
        CONFIG = new ChaosConfig();
        configurationManager = new ConfigurationManager(Path.of("config"));
        configurationManager.load();
    }

    private void initializeWorldState() {
        LOG.debug("Initializing world state manager...");
        worldStateManager = new WorldStateManager();
    }

    private void initializeRegistries() {
        LOG.debug("Initializing modifier registry...");
        modifierRegistry = new ModifierRegistry();
    }

    private void initializeCompatibility() {
        LOG.debug("Initializing compatibility engine...");
        compatibilityEngine = new CompatibilityEngine(modifierRegistry);
    }

    private void initializeDependencies() {
        LOG.debug("Initializing dependency resolver...");
        dependencyResolver = new DependencyResolver();
    }

    private void initializeScheduling() {
        LOG.debug("Initializing effect scheduler...");
        effectScheduler = new EffectScheduler();
    }

    private void initializeModifierManager() {
        LOG.debug("Initializing modifier manager...");
        modifierManager = new ModifierManager(
                modifierRegistry, effectScheduler, worldStateManager, configurationManager);
    }

    private void loadBuiltInPresets() {
        LOG.debug("Loading built-in challenge presets...");
        try {
            presetRegistry = new PresetRegistry(configurationManager);
            Path presetPath = Path.of("data/challenge_presets.json");
            List<Preset> presets = List.of();

            if (Files.exists(presetPath)) {
                presets = loadPresetFile(presetPath);
            } else {
                var resource = ChaosEngine.class.getResource("/data/challenge_presets.json");
                if (resource != null) {
                    presets = loadPresetResource(resource);
                }
            }

            builtInPresets = presets;
            for (Preset preset : builtInPresets) {
                presetRegistry.register(preset);
            }

            LOG.info("Loaded {} built-in challenge presets", builtInPresets.size());
        } catch (IOException e) {
            LOG.warn("Failed to load built-in challenge presets: {}", e.getMessage());
            builtInPresets = List.of();
        }

        LOG.debug("Preset registry initialized with {} presets", presetRegistry.size());
    }

    private List<Preset> loadPresetFile(Path path) throws IOException {
        String jsonContent = Files.readString(path);
        return parsePresetPayload(jsonContent);
    }

    private List<Preset> loadPresetResource(java.net.URL resource) {
        try (java.io.InputStream in = resource.openStream()) {
            String jsonContent = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            return parsePresetPayload(jsonContent);
        } catch (IOException | RuntimeException e) {
            LOG.warn("Failed to parse preset resource: {}", e.getMessage());
            return List.of();
        }
    }

    private List<Preset> parsePresetPayload(String jsonContent) {
        com.google.gson.Gson gson = configurationManager.gson();
        JsonObject root = gson.fromJson(jsonContent, JsonObject.class);
        if (root != null && root.has("challenges")) {
            JsonArray arr = root.getAsJsonArray("challenges");
            Type listType = new TypeToken<ArrayList<Preset>>() {}.getType();
            List<Preset> presets = gson.fromJson(arr, listType);
            return presets != null ? presets : List.of();
        }

        Preset single = gson.fromJson(jsonContent, Preset.class);
        if (single != null && !single.id.isEmpty()) {
            return List.of(single);
        }

        Type listType = new TypeToken<ArrayList<Preset>>() {}.getType();
        List<Preset> presets = gson.fromJson(jsonContent, listType);
        return presets != null ? presets : List.of();
    }

    private void initializeChallengeServices() {
        LOG.debug("Initializing challenge services...");
        challengeBuilder = new ChallengeBuilder(configurationManager);
        randomGenerator = new RandomChallengeGenerator(modifierRegistry, compatibilityEngine);
    }

    private void registerAllModifiers() {
        LOG.debug("Registering all modifiers...");
        try {
            ModifierLibrary.registerAll(modifierRegistry);
            registeredModifiers.clear();
            for (Modifier m : modifierRegistry.all()) {
                registeredModifiers.add(m.id());
                LOG.debug("  Registered: {} - {}", m.id(), m.displayName());
            }
            LOG.info("Registered {} modifiers", registeredModifiers.size());
        } catch (Exception e) {
            LOG.error("Failed to register modifiers: {}", e.getMessage(), e);
        }
    }

    private void hookGameEvents() {
        LOG.debug("Hooking game events...");

        // Fabric API event hooks are registered here when running in-game.
        // These require Fabric API on the compile classpath.
        // When Fabric API is available, uncomment the following:
        //
        // ServerLifecycleEvents.SERVER_STARTING.register(server -> { serverStarted = true; });
        // ServerLifecycleEvents.SERVER_STOPPING.register(server -> { modifierManager.stop(); serverStarted = false; });
        // EntityDeathEvents.ENTITY_DEATH.register(...);
        // BlockBreakEvents.BLOCK_BREAK.register(...);
        // etc.

        LOG.debug("Game event hooks: Fabric API events will be registered at runtime");
        LOG.debug("All game event hooks installed (placeholder mode)");
    }

    // ------------------------------------------------------------------
    // Client API
    // ------------------------------------------------------------------

    public static void setClientApi(ChaosEngineClient api) {
        clientApi = api;
    }

    public static ChaosEngineClient getClientApi() {
        return clientApi;
    }

    // ------------------------------------------------------------------
    // Server-side accessors used by commands and the client façade
    // ------------------------------------------------------------------

    public static void enableModifier(String id) {
        if (modifierManager != null && serverStarted) {
            Modifier m = modifierRegistry.get(id);
            if (m instanceof GameModifier gm) {
                Map<String, Object> params = ParameterSpec.defaultsFor(m.parameters());
                ModifierContext ctx = new ModifierContext(id, params, effectScheduler, worldStateManager,
                        msg -> {
                            if (CONFIG != null && CONFIG.verboseLogging) {
                                System.out.println("Chaos Engine: " + msg);
                            }
                        });
                try {
                    gm.onEnable(ctx);
                } catch (RuntimeException e) {
                    LOG.error("Failed to enable modifier: {}", id, e);
                }
            }
        }
    }

    public static void disableModifier(String id) {
        if (modifierManager != null) {
            modifierManager.deactivate(id);
        }
    }

    public static boolean isModifierEnabled(String id) {
        return modifierManager != null && modifierManager.isActive(id);
    }

    public static ModifierManager getModifierManager() {
        return modifierManager;
    }

    public static CompatibilityEngine getCompatibilityEngine() {
        return compatibilityEngine;
    }

    public static PresetRegistry getPresetRegistry() {
        return presetRegistry;
    }

    public static List<Preset> getBuiltInPresets() {
        return builtInPresets;
    }

    public static int getModifierCount() {
        return registeredModifiers.size();
    }

    public static boolean isServerStarted() {
        return serverStarted;
    }

    public static ConfigurationManager getConfigurationManager() {
        return configurationManager;
    }

    public static WorldStateManager getWorldStateManager() {
        return worldStateManager;
    }

    public static EffectScheduler getEffectScheduler() {
        return effectScheduler;
    }

    public static ModifierRegistry getModifierRegistry() {
        return modifierRegistry;
    }

    public static ChallengeBuilder getChallengeBuilder() {
        return challengeBuilder;
    }

    public static RandomChallengeGenerator getRandomGenerator() {
        return randomGenerator;
    }

    public static void resetAll() {
        if (modifierManager != null) {
            modifierManager.stop();
        }
    }

    // Player modifier tracking
    public static Set<String> getPlayerModifiers(String playerId) {
        return playerModifiers.getOrDefault(playerId, new HashSet<>());
    }

    public static void addPlayerModifier(String playerId, String id) {
        playerModifiers.computeIfAbsent(playerId, k -> new HashSet<>()).add(id);
    }

    public static void removePlayerModifier(String playerId, String id) {
        Set<String> s = playerModifiers.get(playerId);
        if (s != null) {
            s.remove(id);
        }
    }
}
