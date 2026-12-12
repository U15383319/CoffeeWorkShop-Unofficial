package net.langball.coffee;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CoffeeConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue MACHINE_TIME = BUILDER
            .comment("Default processing time, in ticks, for Coffee Workshop machines.")
            .defineInRange("machineProcessingTime", 200, 20, 72000);

    public static final ModConfigSpec.BooleanValue GENERATE_SODA_ORE = BUILDER
            .comment("Whether soda ore may be added to overworld biomes.")
            .define("generateSodaOre", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private CoffeeConfig() {
    }
}
