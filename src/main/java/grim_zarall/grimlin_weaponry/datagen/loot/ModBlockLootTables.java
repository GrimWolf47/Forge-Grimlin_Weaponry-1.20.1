package grim_zarall.grimlin_weaponry.datagen.loot;

import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class ModBlockLootTables extends BlockLootSubProvider {
    public ModBlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        // --- DARK MATTER ---
        this.add(GCBlocks.DARK_MATTER_ORE.get(),
                block -> createCopperLikeOreDrops(GCBlocks.DARK_MATTER_ORE.get(), GCItems.DARK_MATTER.get()));

        // --- SANGUINITE VARIANTS ---
        this.add(GCBlocks.SANGUINITE_ORE.get(), this::createSanguiniteOreDrops);
        this.add(GCBlocks.DEEPSLATE_SANGUINITE_ORE.get(), this::createSanguiniteOreDrops);
        this.add(GCBlocks.ANDESITE_SANGUINITE_ORE.get(), this::createSanguiniteOreDrops);
        this.add(GCBlocks.DIORITE_SANGUINITE_ORE.get(), this::createSanguiniteOreDrops);
        this.add(GCBlocks.GRANITE_SANGUINITE_ORE.get(), this::createSanguiniteOreDrops);
        this.add(GCBlocks.TUFF_SANGUINITE_ORE.get(), this::createSanguiniteOreDrops);
        this.add(GCBlocks.BLACKSTONE_SANGUINITE_ORE.get(), this::createSanguiniteOreDrops);

        // --- UTILITY BLOCKS ---
        this.dropOther(GCBlocks.ABYSSAL_ICHOR_CAULDRON.get(), Items.CAULDRON);
    }

    /**
     * Drops 1 Raw Sanguinite, supports Silk Touch, and scales with Fortune.
     */
    protected LootTable.Builder createSanguiniteOreDrops(Block pBlock) {
        return createSilkTouchDispatchTable(pBlock,
                this.applyExplosionDecay(pBlock,
                        LootItem.lootTableItem(GCItems.RAW_SANGUINITE.get())
                                .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE))));
    }

    /**
     * Drops a variable amount of items (default 1-3), scales with Fortune.
     */
    protected LootTable.Builder createCopperLikeOreDrops(Block pBlock, Item item) {
        return createSilkTouchDispatchTable(pBlock,
                this.applyExplosionDecay(pBlock,
                        LootItem.lootTableItem(item)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE))));
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return GCBlocks.BLOCKS.getEntries().stream()
                .map(RegistryObject::get)
                // Filter out liquids: fluids shouldn't have loot tables and will cause DataGen to throw errors
                .filter(block -> !(block instanceof LiquidBlock))
                ::iterator;
    }
}