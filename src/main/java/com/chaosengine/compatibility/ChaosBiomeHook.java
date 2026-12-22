package com.chaosengine.compatibility;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

/** Bridge between the single-biome modifier and the BiomeManager mixin. */
public final class ChaosBiomeHook {
    private static volatile Holder<Biome> forcedBiome;
    private static volatile String biomeId;
    private ChaosBiomeHook() {}
    
    public static void set(Holder<Biome> biome) { forcedBiome = biome; }
    public static void clear() { forcedBiome = null; }
    public static Holder<Biome> current() { return forcedBiome; }
    
    public static void setBiomeId(String id) { biomeId = id; }
    public static void clearBiomeId() { biomeId = null; }
    public static String getBiomeId() { return biomeId; }
}
