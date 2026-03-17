package grim_zarall.grimlin_weaponry.worldgen;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.List;

public class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> DARK_MATTER_ORE_PLACED_KEY = registerKey("dark_matter_ore_placed");
    public static final ResourceKey<PlacedFeature> SANGUINITE_ORE_PLACED_KEY = registerKey("sanguinite_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_SANGUINITE_ORE_PLACED_KEY = registerKey("nether_sanguinite_ore_placed");

    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        // --- DARK MATTER (End) ---
        // Spawns from y=0 to y=80 in the End.
        register(context, DARK_MATTER_ORE_PLACED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.DARK_MATTER_ORE_KEY),
                ModOrePlacement.commonOrePlacement(4, // Veins per chunk
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(80))));

        // --- SANGUINITE (Overworld) ---
        // Using 'triangle' distribution: Peak concentration at the center of -64 and 72 (around y=4).
        // This covers Stone, Deepslate, Granite, Diorite, and Andesite versions simultaneously.
        register(context, SANGUINITE_ORE_PLACED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.SANGUINITE_ORE_KEY),
                ModOrePlacement.commonOrePlacement(8,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(72))));

        // --- SANGUINITE (Nether) ---
        // Uniformly distributed in the lower parts of the Nether.
        register(context, NETHER_SANGUINITE_ORE_PLACED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_SANGUINITE_ORE_KEY),
                ModOrePlacement.commonOrePlacement(10,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(64))));
    }

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        // Explicitly using the (String, String) constructor to bypass 1.20.6 deprecation warnings in IntelliJ
        return ResourceKey.create(Registries.PLACED_FEATURE, new ResourceLocation(GW.MOD_ID, name));
    }

    private static void register(BootstapContext<PlacedFeature> context,
                                 ResourceKey<PlacedFeature> key,
                                 Holder<ConfiguredFeature<?, ?>> configuration,
                                 List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, modifiers));
    }
}