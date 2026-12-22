// ChaosEngineClient.java - client-facing façade shared by GUI and commands
package com.chaosengine.client;

import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.core.Modifier;
import com.chaosengine.core.ConfigurationManager;
import com.chaosengine.preset.Challenge;
import com.chaosengine.preset.ChallengeBuilder;
import com.chaosengine.preset.PresetRegistry;
import com.chaosengine.preset.RandomChallengeGenerator;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Client-facing operations for the CHAOS ENGINE GUI and command tree. */
public interface ChaosEngineClient {
    void openMainScreen();
    void openChallengeBrowserScreen();
    void openChallengeBuilderScreen();
    void openRandomGeneratorScreen();
    void openActiveModifiersScreen();
    void openCompatibilityScreen();
    void openConfigurationScreen();
    void openAboutScreen();
    PresetRegistry presetRegistry();
    Collection<Modifier> modifiers();
    List<String> activeModifierIds();
    List<Challenge> activeChallenges();
    CompatibilityEngine compatibilityEngine();
    Map<String, Map<String, Object>> modifierParameters();
    ChallengeBuilder challengeBuilder();
    RandomChallengeGenerator randomGenerator();
    ConfigurationManager configurationManager();
    void notify(String msg);
}
