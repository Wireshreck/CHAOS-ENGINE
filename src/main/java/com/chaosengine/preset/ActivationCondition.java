package com.chaosengine.preset;

/** When a modifier activation becomes active inside a challenge. */
public final class ActivationCondition {
    public enum Type {
        IMMEDIATE, ON_MOB_KILL, ON_BLOCK_BREAK, ON_DAMAGE, ON_ADVANCEMENT,
        ON_DIMENSION_ENTER, EVERY_N_TICKS, ON_ITEM_USE
    }

    public Type type = Type.IMMEDIATE;
    /** Identifier for the trigger entity/item/dimension/advancement, or empty for any. */
    public String value = "";
    public int intervalTicks = 1200;

    public ActivationCondition() {}
    public ActivationCondition(Type type) { this.type = type; }
    public ActivationCondition(Type type, String value) { this.type = type; this.value = value; }

    public static ActivationCondition every(int ticks) {
        ActivationCondition c = new ActivationCondition(Type.EVERY_N_TICKS);
        c.intervalTicks = ticks;
        return c;
    }

    @Override public String toString() {
        if (type == Type.EVERY_N_TICKS) return "every " + intervalTicks + " ticks";
        return type + (value.isEmpty() ? "" : "(" + value + ")");
    }
}
