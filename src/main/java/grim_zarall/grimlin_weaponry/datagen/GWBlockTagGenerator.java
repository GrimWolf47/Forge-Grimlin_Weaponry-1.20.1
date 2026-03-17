package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class GWBlockTagGenerator extends BlockTagsProvider {
    public GWBlockTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, GW.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider pProvider) {
        // --- PICKAXE REQUIRED ---
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(GCBlocks.DARK_MATTER_ORE.get(),
                        GCBlocks.SANGUINITE_ORE.get(),
                        GCBlocks.DEEPSLATE_SANGUINITE_ORE.get(),
                        GCBlocks.ANDESITE_SANGUINITE_ORE.get(),
                        GCBlocks.DIORITE_SANGUINITE_ORE.get(),
                        GCBlocks.GRANITE_SANGUINITE_ORE.get(),
                        GCBlocks.TUFF_SANGUINITE_ORE.get(),
                        GCBlocks.BLACKSTONE_SANGUINITE_ORE.get());

        // --- TOOL TIERS ---
        this.tag(Tags.Blocks.NEEDS_NETHERITE_TOOL)
                .add(GCBlocks.DARK_MATTER_ORE.get());

        this.tag(BlockTags.NEEDS_IRON_TOOL)
                .add(GCBlocks.SANGUINITE_ORE.get(),
                        GCBlocks.DEEPSLATE_SANGUINITE_ORE.get(),
                        GCBlocks.ANDESITE_SANGUINITE_ORE.get(),
                        GCBlocks.DIORITE_SANGUINITE_ORE.get(),
                        GCBlocks.GRANITE_SANGUINITE_ORE.get(),
                        GCBlocks.TUFF_SANGUINITE_ORE.get(),
                        GCBlocks.BLACKSTONE_SANGUINITE_ORE.get());

        // --- FORGE ORE TAGS (CRITICAL FOR JER) ---
        this.tag(Tags.Blocks.ORES)
                .add(GCBlocks.SANGUINITE_ORE.get(),
                        GCBlocks.DEEPSLATE_SANGUINITE_ORE.get(),
                        GCBlocks.ANDESITE_SANGUINITE_ORE.get(),
                        GCBlocks.DIORITE_SANGUINITE_ORE.get(),
                        GCBlocks.GRANITE_SANGUINITE_ORE.get(),
                        GCBlocks.TUFF_SANGUINITE_ORE.get(),
                        GCBlocks.BLACKSTONE_SANGUINITE_ORE.get(),
                        GCBlocks.DARK_MATTER_ORE.get());
    }
}