package com.chaosengine.core;

import java.util.HashMap;
import java.util.Map;

/** Global persisted settings. Plain object so Gson can serialise it directly. */
public final class ChaosConfig {
    public String compatibilityMode = "SMART";
    public int schedulerBudget = 64;
    public boolean multiplayerSync = true;
    public boolean verboseLogging = false;
    public boolean requireDestructiveConfirmation = true;
    public int maxActiveModifiers = 100;
    public String activeChallenge = "";
    public Map<String, Map<String, Object>> lastParameters = new HashMap<>();

    public CompatibilityEngine.Mode mode() {
        try { return CompatibilityEngine.Mode.valueOf(compatibilityMode.toUpperCase()); }
        catch (RuntimeException e) { return CompatibilityEngine.Mode.SMART; }
    }
}
