package grim_zarall.grimlin_weaponry.worldgen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class ModConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_MATTER_ORE_KEY = registerKey("dark_matter_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SANGUINITE_ORE_KEY = registerKey("sanguinite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_SANGUINITE_ORE_KEY = registerKey("nether_sanguinite_ore");

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest endReplaceables = new BlockMatchTest(Blocks.END_STONE);
        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest netherrackReplaceables = new TagMatchTest(BlockTags.BASE_STONE_NETHER);

        // --- DARK MATTER ---
        register(context, DARK_MATTER_ORE_KEY, Feature.ORE, new OreConfiguration(endReplaceables,
                GCBlocks.DARK_MATTER_ORE.get().defaultBlockState(), 3));

        // --- SANGUINITE (OVERWORLD) ---
        List<OreConfiguration.TargetBlockState> overworldSanguiniteTargets = List.of(
                OreConfiguration.target(new BlockMatchTest(Blocks.GRANITE), GCBlocks.GRANITE_SANGUINITE_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(Blocks.DIORITE), GCBlocks.DIORITE_SANGUINITE_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(Blocks.ANDESITE), GCBlocks.ANDESITE_SANGUINITE_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(Blocks.TUFF), GCBlocks.TUFF_SANGUINITE_ORE.get().defaultBlockState()),

                OreConfiguration.target(stoneReplaceables, GCBlocks.SANGUINITE_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, GCBlocks.DEEPSLATE_SANGUINITE_ORE.get().defaultBlockState())
        );

        register(context, SANGUINITE_ORE_KEY, Feature.ORE, new OreConfiguration(overworldSanguiniteTargets, 7));

        // --- SANGUINITE (NETHER) ---
        List<OreConfiguration.TargetBlockState> netherSanguiniteTargets = List.of(
                OreConfiguration.target(new BlockMatchTest(Blocks.BLACKSTONE), GCBlocks.BLACKSTONE_SANGUINITE_ORE.get().defaultBlockState()),
                OreConfiguration.target(netherrackReplaceables, GCBlocks.BLACKSTONE_SANGUINITE_ORE.get().defaultBlockState())
        );

        register(context, NETHER_SANGUINITE_ORE_KEY, Feature.ORE, new OreConfiguration(netherSanguiniteTargets, 8));
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        // Modernized construction to avoid future-proofing issues
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(GW.MOD_ID, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstapContext<ConfiguredFeature<?, ?>> context,
                                                                                          ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}