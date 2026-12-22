package com.chaosengine.preset;

import java.util.ArrayList;
import java.util.List;

/** A selectable, researched challenge configuration. */
public final class Preset {
    public String id = "";
    public String displayName = "";
    public String description = "";
    public String category = "Miscellaneous";
    public String difficulty = "Normal";
    public String status = "IMPLEMENTED";
    public String videoUrl = "";
    public String videoDate = "";
    public boolean dateVerified = false;
    public List<String> tags = new ArrayList<>();
    public List<ModifierActivation> modifiers = new ArrayList<>();
    public List<String> mechanics = new ArrayList<>();
    public List<String> configurableParameters = new ArrayList<>();
    public List<String> interactions = new ArrayList<>();
    public boolean favourite = false;
    public boolean custom = false;

    public Preset() {}
    public Preset(String id, String displayName) { this.id = id; this.displayName = displayName; }
}
