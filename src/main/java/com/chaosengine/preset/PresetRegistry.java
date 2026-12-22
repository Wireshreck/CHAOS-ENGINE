package com.chaosengine.preset;

import com.chaosengine.core.ConfigurationManager;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads presets from packaged data files and from the user's config directory. */
public final class PresetRegistry {
    private final Map<String, Preset> presets = new LinkedHashMap<>();
    private final Gson gson;

    public PresetRegistry(ConfigurationManager configuration) { this.gson = configuration.gson(); }

    public void register(Preset p) {
        if (p == null || p.id == null || p.id.isBlank()) return;
        presets.put(p.id.toLowerCase(), p);
    }
    public Preset get(String id) { return id == null ? null : presets.get(id.toLowerCase()); }
    public Collection<Preset> all() { return Collections.unmodifiableCollection(presets.values()); }
    public List<Preset> byCategory(String category) {
        List<Preset> out = new ArrayList<>();
        for (Preset p : presets.values()) if (p.category.equalsIgnoreCase(category)) out.add(p);
        return out;
    }
    /**
     * Search across id, name, description, tags, mechanics and video reference.
     */
    public List<Preset> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Preset> out = new ArrayList<>();
        for (Preset p : presets.values()) {
            if (q.isEmpty()) { out.add(p); continue; }
            StringBuilder hay = new StringBuilder()
                    .append(p.id).append(' ').append(p.displayName).append(' ')
                    .append(p.description).append(' ').append(p.category).append(' ')
                    .append(p.videoUrl).append(' ').append(p.videoDate);
            for (String t : p.tags) hay.append(' ').append(t);
            for (String m : p.mechanics) hay.append(' ').append(m);
            if (hay.toString().toLowerCase().contains(q)) out.add(p);
        }
        return out;
    }
    public int size() { return presets.size(); }
    public void clear() { presets.clear(); }

    /** Loads *.json files from a directory (user custom presets). */
    public int loadDirectory(Path dir) {
        int loaded = 0;
        if (!Files.isDirectory(dir)) return 0;
        try (var stream = Files.list(dir)) {
            for (Path p : stream.filter(x -> x.toString().endsWith(".json")).sorted().toList()) {
                try {
                    Preset preset = gson.fromJson(Files.readString(p, StandardCharsets.UTF_8), Preset.class);
                    if (preset != null) { register(preset); loaded++; }
                } catch (IOException | RuntimeException e) {
                    System.err.println("Chaos Engine: skipped preset " + p + ": " + e);
                }
            }
        } catch (IOException e) {
            System.err.println("Chaos Engine: cannot list presets in " + dir + ": " + e);
        }
        return loaded;
    }

    /** Loads one JSON resource from the mod jar. */
    public void loadResource(String resource) {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
            if (in == null) return;
            Preset preset = gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), Preset.class);
            register(preset);
        } catch (IOException | RuntimeException e) {
            System.err.println("Chaos Engine: cannot load preset resource " + resource + ": " + e);
        }
    }

    /** Loads every resource listed in an index file (newline separated paths). */
    public int loadResourceIndex(String indexResource) {
        int count = 0;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(indexResource)) {
            if (in == null) return 0;
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (line.isBlank()) continue;
                loadResource(line.trim());
                count++;
            }
        } catch (IOException e) {
            System.err.println("Chaos Engine: cannot read preset index: " + e);
        }
        return count;
    }
}
