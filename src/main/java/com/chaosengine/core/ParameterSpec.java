package com.chaosengine.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Declarative description of a single configurable modifier parameter.
 * Carries a default, a valid range/option list, validation and GUI hints.
 * Pure Java: no Minecraft dependency, so it can be unit tested in isolation.
 */
public final class ParameterSpec {
    public enum Type { BOOLEAN, INTEGER, DOUBLE, STRING, ENUM }

    private final String key;
    private final String label;
    private final String description;
    private final Type type;
    private final Object defaultValue;
    private final double min;
    private final double max;
    private final List<String> options;
    private final String guiControl;

    private ParameterSpec(Builder b) {
        this.key = b.key;
        this.label = b.label == null ? b.key : b.label;
        this.description = b.description == null ? "" : b.description;
        this.type = b.type;
        this.defaultValue = b.defaultValue;
        this.min = b.min;
        this.max = b.max;
        this.options = Collections.unmodifiableList(new ArrayList<>(b.options));
        this.guiControl = b.guiControl == null ? defaultControl(b.type) : b.guiControl;
    }

    private static String defaultControl(Type t) {
        return switch (t) {
            case BOOLEAN -> "toggle";
            case INTEGER, DOUBLE -> "slider";
            case ENUM -> "dropdown";
            case STRING -> "text";
        };
    }

    public String key() { return key; }
    public String label() { return label; }
    public String description() { return description; }
    public Type type() { return type; }
    public Object defaultValue() { return defaultValue; }
    public double min() { return min; }
    public double max() { return max; }
    public List<String> options() { return options; }
    public String guiControl() { return guiControl; }

    /** Validates and normalises a value, throwing on invalid input. */
    public Object validate(Object value) {
        if (value == null) return defaultValue;
        switch (type) {
            case BOOLEAN:
                if (value instanceof Boolean) return value;
                if (value instanceof String s) return Boolean.parseBoolean(s);
                throw new ValidationException(key + " must be a boolean");
            case INTEGER:
                int i;
                if (value instanceof Number n) i = n.intValue();
                else if (value instanceof String s) {
                    try { i = Integer.parseInt(s.trim()); }
                    catch (NumberFormatException e) { throw new ValidationException(key + " must be an integer"); }
                } else throw new ValidationException(key + " must be an integer");
                if (i < min || i > max) throw new ValidationException(key + " out of range [" + min + ", " + max + "]");
                return i;
            case DOUBLE:
                double d;
                if (value instanceof Number n) d = n.doubleValue();
                else if (value instanceof String s) {
                    try { d = Double.parseDouble(s.trim()); }
                    catch (NumberFormatException e) { throw new ValidationException(key + " must be a number"); }
                } else throw new ValidationException(key + " must be a number");
                if (d < min || d > max || Double.isNaN(d)) throw new ValidationException(key + " out of range [" + min + ", " + max + "]");
                return d;
            case ENUM:
                String v = String.valueOf(value);
                for (String o : options) if (o.equalsIgnoreCase(v)) return o;
                throw new ValidationException(key + " must be one of " + options);
            case STRING:
                String sv = String.valueOf(value);
                if (sv.length() > 4096) throw new ValidationException(key + " is too long");
                return sv;
        }
        throw new ValidationException("Unknown parameter type " + type);
    }

    public static Builder builder(String key, Type type, Object defaultValue) {
        return new Builder(key, type, defaultValue);
    }

    public static final class Builder {
        private final String key;
        private final Type type;
        private final Object defaultValue;
        private String label;
        private String description;
        private double min = Double.NEGATIVE_INFINITY;
        private double max = Double.POSITIVE_INFINITY;
        private final List<String> options = new ArrayList<>();
        private String guiControl;

        private Builder(String key, Type type, Object defaultValue) {
            if (key == null || key.isBlank()) throw new ValidationException("Parameter key required");
            this.key = key.toLowerCase(Locale.ROOT).replace(' ', '_');
            this.type = type;
            this.defaultValue = defaultValue;
        }
        public Builder label(String v) { this.label = v; return this; }
        public Builder description(String v) { this.description = v; return this; }
        public Builder range(double mn, double mx) { this.min = mn; this.max = mx; return this; }
        public Builder options(String... v) { Collections.addAll(this.options, v); return this; }
        public Builder guiControl(String v) { this.guiControl = v; return this; }
        public ParameterSpec build() {
            Object validated = validateDefault(defaultValue);
            return new ParameterSpec(this);
        }
        private Object validateDefault(Object v) {
            // Build a temporary spec-free validation using the same rules.
            switch (type) {
                case BOOLEAN: if (v instanceof Boolean) return v; break;
                case INTEGER: if (v instanceof Integer) return v; break;
                case DOUBLE: if (v instanceof Number) return v; break;
                case ENUM: if (v instanceof String && options.contains(v)) return v; break;
                case STRING: if (v instanceof String) return v; break;
            }
            throw new ValidationException("Invalid default for " + key + ": " + v);
        }
    }

    /** Map view of parameter key -> validated value, with defaults filled in. */
    public static Map<String, Object> defaultsFor(List<ParameterSpec> specs) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (ParameterSpec s : specs) result.put(s.key(), s.defaultValue());
        return result;
    }

    public static Map<String, Object> validateAll(List<ParameterSpec> specs, Map<String, Object> raw) {
        Map<String, Object> result = defaultsFor(specs);
        if (raw == null) return result;
        for (ParameterSpec s : specs) {
            if (raw.containsKey(s.key())) result.put(s.key(), s.validate(raw.get(s.key())));
        }
        return result;
    }
}
