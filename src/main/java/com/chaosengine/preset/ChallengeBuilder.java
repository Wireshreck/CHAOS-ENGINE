package com.chaosengine.preset;

import com.chaosengine.core.ConfigurationManager;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** CRUD plus import/export for custom challenges. */
public final class ChallengeBuilder {
    private final ConfigurationManager configuration;
    public ChallengeBuilder(ConfigurationManager configuration) { this.configuration = configuration; }

    private Path dir() { return configuration.subDir("challenges"); }
    private Path file(String name) {
        String safe = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_\\-]", "_");
        return dir().resolve(safe + ".json");
    }

    public void save(Challenge challenge) {
        if (challenge == null || challenge.name.isBlank()) throw new IllegalArgumentException("Challenge needs a name");
        configuration.write(file(challenge.name), challenge);
    }

    public Challenge load(String name) {
        return configuration.read(file(name), Challenge.class, null);
    }

    public boolean delete(String name) {
        Path p = file(name);
        try { return java.nio.file.Files.deleteIfExists(p); }
        catch (Exception e) { return false; }
    }

    public List<String> list() {
        Path d = dir();
        if (!java.nio.file.Files.isDirectory(d)) return List.of();
        try (var s = java.nio.file.Files.list(d)) {
            return s.filter(p -> p.toString().endsWith(".json"))
                    .map(p -> p.getFileName().toString().replaceFirst("\\.json$", ""))
                    .sorted().toList();
        } catch (Exception e) { return List.of(); }
    }

    public Challenge duplicate(String name) {
        Challenge c = load(name);
        if (c == null) return null;
        Challenge copy = c.copy();
        copy.name = c.name + " (copy)";
        save(copy);
        return copy;
    }

    public String export(Challenge challenge) { return configuration.gson().toJson(challenge); }

    public Challenge importJson(String json) {
        try { return configuration.gson().fromJson(json, Challenge.class); }
        catch (RuntimeException e) { throw new IllegalArgumentException("Invalid challenge JSON: " + e.getMessage(), e); }
    }
}
