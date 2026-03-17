package grim_zarall.grimlin_weaponry.worldgen;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_DARK_MATTER_ORE = registerKey("add_dark_matter_ore");
    public static final ResourceKey<BiomeModifier> ADD_SANGUINITE_ORE = registerKey("add_sanguinite_ore");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_SANGUINITE_ORE = registerKey("add_nether_sanguinite_ore");

    public static void bootstrap(BootstapContext<BiomeModifier> context) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        // --- DARK MATTER (End Only) ---
        context.register(ADD_DARK_MATTER_ORE, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_END),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.DARK_MATTER_ORE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        // --- SANGUINITE (Overworld) ---
        // This covers the Sanguinite, Deepslate, Granite, Diorite, and Andesite versions
        context.register(ADD_SANGUINITE_ORE, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.SANGUINITE_ORE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        // --- SANGUINITE (Nether) ---
        // Specifically for the Blackstone variant veins
        context.register(ADD_NETHER_SANGUINITE_ORE, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_NETHER),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_SANGUINITE_ORE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static ResourceKey<BiomeModifier> registerKey(String name) {
        // Fixed: Swapped to 1.20.1 compatible ResourceLocation constructor
        return ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS,
                new ResourceLocation(GW.MOD_ID, name));
    }
}