package grim_zarall.grimlin_weaponry.registry.core.api;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;
import java.util.function.Supplier;

public class GWTiers {

        // --- VOID ACRITE (End-game tier) ---
        public static final Tier VOID_ACRITE = registerTier(
                "void_metal", 5, 1515, 5.0f, 5.0f, 25,
                GWTags.Blocks.NEEDS_VOID_TOOL, () -> Ingredient.of(GCItems.VOID_ACRITE_INGOT.get()),
                List.of(Tiers.NETHERITE), List.of()
        );

        // --- SANGUINITE (Iron-equivalent with better enchantability) ---
        public static final Tier SANGUINITE = registerTier(
                "sanguinite", 2, 250, 6.0f, 2.0f, 18,
                BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(GCItems.SANGUINITE_INGOT.get()),
                List.of(Tiers.STONE), List.of(Tiers.DIAMOND)
        );

        /**
         * Helper to streamline tier registration and sorting.
         */
        private static Tier registerTier(String name, int level, int uses, float speed, float damage, int enchantmentValue,
                                         net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag,
                                         Supplier<Ingredient> repairIngredient, List<Object> after, List<Object> before) {
                return TierSortingRegistry.registerTier(
                        new ForgeTier(level, uses, speed, damage, enchantmentValue, tag, repairIngredient),
                        ResourceLocation.fromNamespaceAndPath(GW.MOD_ID, name),
                        after,
                        before
                );
        }
}