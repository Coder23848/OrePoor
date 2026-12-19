package com._23848.orepoor;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // TODO: improve config (custom dimensions, more dimension-specific settings, more ore detection settings, ore-specific settings?)
    public static final ModConfigSpec.DoubleValue NOISE_SIZE_OVERWORLD = BUILDER
            .comment("The scale of the ore distribution in the Overworld, in chunks. A square of this side length should contain approximately one high-yield region and one low-yield region for each ore type.")
            .defineInRange("noiseSizeOverworld", 96, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue NOISE_SIZE_NETHER = BUILDER
            .comment("The scale of the ore distribution in the Nether, in chunks. A square of this side length should contain approximately one high-yield region and one low-yield region for each ore type.")
            .defineInRange("noiseSizeNether", 48, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue NOISE_SIZE_END = BUILDER
            .comment("The scale of the ore distribution in the End, in chunks. A square of this side length should contain approximately one high-yield region and one low-yield region for each ore type.")
            .defineInRange("noiseSizeEnd", 96, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue DEADZONE = BUILDER
            .comment("The percentage of the world in which an ore type is not present at all. Changing this value also changes the maximum yield, so as to not affect the average. Negative values raise the minimum yield above zero.")
            .defineInRange("deadzone", 0.1, -Double.MAX_VALUE, 1);
    public static final ModConfigSpec.DoubleValue GLOBAL_MULTIPLIER = BUILDER
            .comment("The average amount of ore in the world, as a percentage of the vanilla value.")
            .defineInRange("globalMultiplier", 0.9, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.BooleanValue AFFECT_NON_ORES = BUILDER
            .comment("Whether the mod applies to ore features that do not contain ore blocks, such as underground dirt and gravel blobs.")
            .define("affectNonOres", true);

    static final ModConfigSpec SPEC = BUILDER.build();
}
