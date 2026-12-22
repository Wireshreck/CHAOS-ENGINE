package com.chaosengine.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/** Gson-backed persistence for global config, presets, challenges and state. */
public final class ConfigurationManager {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Path baseDir;
    private ChaosConfig config = new ChaosConfig();

    public ConfigurationManager(Path baseDir) { this.baseDir = baseDir; }

    public Path baseDir() { return baseDir; }
    public ChaosConfig config() { return config; }

    public Path configPath() { return baseDir.resolve("chaos-engine.json"); }
    public Path subDir(String name) { return baseDir.resolve("chaos-engine").resolve(name); }

    public void load() {
        if (!Files.exists(configPath())) return;
        try {
            String raw = Files.readString(configPath(), StandardCharsets.UTF_8);
            ChaosConfig loaded = gson.fromJson(raw, ChaosConfig.class);
            if (loaded != null) this.config = loaded;
        } catch (IOException | JsonParseException e) {
            System.err.println("Chaos Engine: could not read config, using defaults: " + e);
        }
    }

    public void save() {
        write(configPath(), config);
    }

    public <T> void write(Path path, T value) {
        Objects.requireNonNull(path);
        try {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(tmp, gson.toJson(value), StandardCharsets.UTF_8);
            try { Files.deleteIfExists(path); } catch (IOException ignored) {}
            Files.move(tmp, path);
        } catch (IOException e) {
            System.err.println("Chaos Engine: could not write " + path + ": " + e);
        }
    }

    public <T> T read(Path path, Class<T> type, T fallback) {
        if (!Files.exists(path)) return fallback;
        try {
            T value = gson.fromJson(Files.readString(path, StandardCharsets.UTF_8), type);
            return value == null ? fallback : value;
        } catch (IOException | JsonParseException e) {
            System.err.println("Chaos Engine: could not read " + path + ": " + e);
            return fallback;
        }
    }

    public Gson gson() { return gson; }
}
