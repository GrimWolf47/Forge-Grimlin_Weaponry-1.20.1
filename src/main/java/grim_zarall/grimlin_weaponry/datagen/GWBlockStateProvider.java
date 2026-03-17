package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class GWBlockStateProvider extends BlockStateProvider {

    public GWBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, GW.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // --- Dark Matter ---
        blockWithItem(GCBlocks.DARK_MATTER_ORE);

        // --- Sanguinite Ores ---
        blockWithItem(GCBlocks.SANGUINITE_ORE);
        blockWithItem(GCBlocks.DEEPSLATE_SANGUINITE_ORE);
        blockWithItem(GCBlocks.ANDESITE_SANGUINITE_ORE);
        blockWithItem(GCBlocks.DIORITE_SANGUINITE_ORE);
        blockWithItem(GCBlocks.GRANITE_SANGUINITE_ORE);
        blockWithItem(GCBlocks.TUFF_SANGUINITE_ORE);
        blockWithItem(GCBlocks.BLACKSTONE_SANGUINITE_ORE);

        // --- Fluids & Cauldrons ---
        fluidBlock(GCBlocks.ABYSSAL_ICHOR_BLOCK, "abyssal_ichor");

        // This generates the blockstate AND the JSON model for the cauldron,
        // placing your custom fluid texture inside the vanilla cauldron frame.
        simpleBlock(GCBlocks.ABYSSAL_ICHOR_CAULDRON.get(), models()
                .withExistingParent("abyssal_ichor_cauldron", mcLoc("block/template_cauldron_full"))
                .texture("content", modLoc("block/abyssal_ichor_still")));
    }

    private void blockWithItem(RegistryObject<? extends Block> block) {
        // This generates the blockstate, the block model, and the item model
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    private void fluidBlock(RegistryObject<? extends Block> block, String fluidName) {
        // Fluid blocks are "empty" models because the fluid renderer handles the surface,
        // but we define the particle texture so it looks right when you jump in or splash.
        simpleBlock(block.get(), models().getBuilder(fluidName)
                .texture("particle", modLoc("block/" + fluidName + "_still")));
    }
}