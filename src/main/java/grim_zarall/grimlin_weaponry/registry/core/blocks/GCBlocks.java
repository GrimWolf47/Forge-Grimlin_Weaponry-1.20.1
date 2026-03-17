package grim_zarall.grimlin_weaponry.registry.core.blocks;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;

public class GCBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GW.MOD_ID);

    // This map stores how items (like buckets) interact specifically with our custom cauldron
    public static final Map<Item, CauldronInteraction> ABYSSAL_CAULDRON_INTERACTIONS = CauldronInteraction.newInteractionMap();

    // --- Ores (Materials) ---
    public static final RegistryObject<Block> DARK_MATTER_ORE = BLOCKS.register("dark_matter_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.END_STONE)
                    .strength(5.0f)
                    .requiresCorrectToolForDrops(), UniformInt.of(2, 4)));

    // --- Sanguinite Ore Variants ---
    public static final RegistryObject<Block> SANGUINITE_ORE = BLOCKS.register("sanguinite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)
                    .strength(3.0f)
                    .requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final RegistryObject<Block> DEEPSLATE_SANGUINITE_ORE = BLOCKS.register("deepslate_sanguinite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_IRON_ORE)
                    .strength(4.5f)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final RegistryObject<Block> ANDESITE_SANGUINITE_ORE = BLOCKS.register("andesite_sanguinite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.ANDESITE)
                    .strength(3.0f)
                    .requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final RegistryObject<Block> DIORITE_SANGUINITE_ORE = BLOCKS.register("diorite_sanguinite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DIORITE)
                    .strength(3.0f)
                    .requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final RegistryObject<Block> GRANITE_SANGUINITE_ORE = BLOCKS.register("granite_sanguinite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.GRANITE)
                    .strength(3.0f)
                    .requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final RegistryObject<Block> TUFF_SANGUINITE_ORE = BLOCKS.register("tuff_sanguinite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.TUFF)
                    .strength(4.0f) // Slightly tougher than stone but easier than deepslate
                    .sound(SoundType.TUFF)
                    .requiresCorrectToolForDrops(), UniformInt.of(2, 5)));

    public static final RegistryObject<Block> BLACKSTONE_SANGUINITE_ORE = BLOCKS.register("blackstone_sanguinite_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.BLACKSTONE)
                    .strength(3.5f)
                    .sound(SoundType.NETHER_GOLD_ORE)
                    .requiresCorrectToolForDrops(), UniformInt.of(3, 6)));

    // --- Liquids & Cauldrons ---
    public static final RegistryObject<LiquidBlock> ABYSSAL_ICHOR_BLOCK = BLOCKS.register("abyssal_ichor_block",
            () -> new AbyssalIchorBlock(GCFluids.SOURCE_ABYSSAL_ICHOR,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .noCollission()
                            .replaceable()
                            .strength(100.0F)
                            .pushReaction(PushReaction.BLOCK)
                            .noLootTable()
                            .liquid()
                            .lightLevel((state) -> 5) // Matches the dim purple glow of the FluidType
                            .sound(SoundType.EMPTY)));

    public static final RegistryObject<Block> ABYSSAL_ICHOR_CAULDRON = BLOCKS.register("abyssal_ichor_cauldron",
            () -> new AbyssalCauldronBlock(BlockBehaviour.Properties.copy(Blocks.CAULDRON)
                    .lightLevel((state) -> 3), // Slightly dimmer when in a cauldron
                    ABYSSAL_CAULDRON_INTERACTIONS));
}