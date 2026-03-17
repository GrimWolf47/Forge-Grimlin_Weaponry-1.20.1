package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.compat.create.CreateCompatRecipes;
import grim_zarall.grimlin_weaponry.registry.core.api.ForgeTags;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class GWRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public GWRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> pWriter) {
        // --- 1. ORE COOKING ---
        List<ItemLike> sanguiniteSmeltables = List.of(
                GCItems.RAW_SANGUINITE.get(), GCBlocks.SANGUINITE_ORE.get(),
                GCBlocks.DEEPSLATE_SANGUINITE_ORE.get(), GCBlocks.ANDESITE_SANGUINITE_ORE.get(),
                GCBlocks.DIORITE_SANGUINITE_ORE.get(), GCBlocks.GRANITE_SANGUINITE_ORE.get(),
                GCBlocks.BLACKSTONE_SANGUINITE_ORE.get(), GCBlocks.TUFF_SANGUINITE_ORE.get()
        );
        List<ItemLike> voidSmeltables = List.of(
                GCBlocks.DARK_MATTER_ORE.get()
        );

        generateCooking(pWriter, sanguiniteSmeltables, GCItems.SANGUINITE_INGOT.get(), "sanguinite_ingot");
        generateCooking(pWriter, voidSmeltables, GCItems.DARK_MATTER.get(), "dark_matter");

        // --- 2. SHAPED WEAPON TIERS ---
        Map<String, List<ItemLike>> tierMaterials = Map.of(
                "STONE",   List.of(Items.COBBLESTONE, Items.IRON_NUGGET),
                "IRON",    List.of(Items.IRON_INGOT, Items.IRON_NUGGET),
                "GOLD",    List.of(Items.GOLD_INGOT, Items.GOLD_NUGGET),
                "DIAMOND", List.of(Items.DIAMOND, GCItems.DIAMOND_NUGGET.get())
        );

        tierMaterials.forEach((tier, mats) -> registerTierRecipes(pWriter, tier, mats.get(0), mats.get(1)));

        // --- 3. SMITHING UPGRADES ---
        bulkSmithing(pWriter, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, "DIAMOND", Items.NETHERITE_INGOT, "NETHERITE");
        bulkSmithing(pWriter, GCItems.SANGUINITE_SMITHING_TEMPLATE.get(), "IRON", GCItems.SANGUINITE_INGOT.get(), "SANGUINITE");
        bulkSmithing(pWriter, GCItems.ABYSSAL_SMITHING_TEMPLATE.get(), "NETHERITE", GCItems.VOID_ACRITE_INGOT.get(), "VOID_ACRITE");

        // --- 4. TEMPLATES & KNIVES ---
        copyTemplate(pWriter, GCItems.SANGUINITE_SMITHING_TEMPLATE.get(), Items.STONE);
        copyTemplate(pWriter, GCItems.ABYSSAL_SMITHING_TEMPLATE.get(), Items.END_STONE);

        knife(pWriter, GCItems.STONE_KNIFE.get(), Items.COBBLESTONE);
        knife(pWriter, GCItems.IRON_KNIFE.get(), Items.IRON_INGOT);
        knife(pWriter, GCItems.GOLD_KNIFE.get(), Items.GOLD_INGOT);
        knife(pWriter, GCItems.DIAMOND_KNIFE.get(), Items.DIAMOND);

        // --- 5. SHAPELESS & COMPAT ---
        knifeRecipe(pWriter, GCItems.LEATHER_STRIPS.get(), 4, ForgeTags.LEATHER, ForgeTags.LEATHER);
        assemble(pWriter, GWItems.HANDLE.get(), 1, GCItems.LEATHER_STRIPS.get(), ForgeTags.RODS);
        decompress(pWriter, GCItems.DIAMOND_NUGGET.get(), 9, Items.DIAMOND);

        if (ModList.get().isLoaded("create")) CreateCompatRecipes.register(pWriter);
    }

    // ==========================================
    //            OPTIMIZED HELPERS
    // ==========================================

    private void bulkSmithing(Consumer<FinishedRecipe> writer, Item template, String baseTier, Item ingredient, String resultTier) {
        // ADDED "HALBERD" TO THE SMITHING GENERATOR LIST
        String[] types = {"SWORD", "CLAYMORE", "SCYTHE", "SPEAR", "HALBERD", "MACE", "KNIFE", "BOW", "KATANA", "WAKIZASHI"};
        for (String type : types) {
            Item base = getItemByReflection(baseTier + "_" + type);
            Item result = getItemByReflection(resultTier + "_" + type);

            if (base != Items.AIR && result != Items.AIR) {
                SmithingTransformRecipeBuilder.smithing(Ingredient.of(template), Ingredient.of(base), Ingredient.of(ingredient), RecipeCategory.COMBAT, result)
                        .unlocks("has_template_" + resultTier.toLowerCase(), has(template))
                        .save(writer, GW.MOD_ID + ":" + getItemName(result) + "_smithing");
            }
        }
    }

    private void registerTierRecipes(Consumer<FinishedRecipe> pWriter, String tier, ItemLike material, ItemLike nugget) {
        buildWeapon(pWriter, getItemByReflection(tier + "_CLAYMORE"), material, nugget, " NM", "NMN", "HN ");
        buildWeapon(pWriter, getItemByReflection(tier + "_SPEAR"), material, nugget, " NM", " MN", "H  ");
        buildWeapon(pWriter, getItemByReflection(tier + "_SCYTHE"), material, nugget, "MMN", " HM", "H  ");
        buildWeapon(pWriter, getItemByReflection(tier + "_SWORD"), material, nugget, "  M", "NM ", "HN ");
        buildWeapon(pWriter, getItemByReflection(tier + "_MACE"), material, nugget, " N ", "NMN", "HN ");
        buildWeapon(pWriter, getItemByReflection(tier + "_HALBERD"), material, nugget, " NM", " MH", "  H");

        // Fixed Katana and Wakizashi calls
        katana(pWriter, getItemByReflection(tier + "_KATANA"), material);
        wakizashi(pWriter, getItemByReflection(tier + "_WAKIZASHI"), material, nugget);

        bow(pWriter, getItemByReflection(tier + "_BOW"), material);
    }

    // ==========================================
    //            SHAPED RECIPE BUILDERS
    // ==========================================

    private void buildWeapon(Consumer<FinishedRecipe> writer, ItemLike result, ItemLike material, ItemLike nugget, String row1, String row2, String row3) {
        if (result == Items.AIR) return;
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
                .pattern(row1).pattern(row2).pattern(row3)
                .define('H', GWItems.HANDLE.get()).define('N', nugget).define('M', material)
                .unlockedBy(getHasName(GWItems.HANDLE.get()), has(GWItems.HANDLE.get()))
                .save(writer);
    }

    private void katana(Consumer<FinishedRecipe> writer, ItemLike result, ItemLike material) {
        if (result == Items.AIR) return;
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
                .pattern("  M")
                .pattern(" M ")
                .pattern("H  ")
                .define('H', GWItems.HANDLE.get())
                .define('M', material)
                .unlockedBy(getHasName(GWItems.HANDLE.get()), has(GWItems.HANDLE.get()))
                .save(writer);
    }

    private void wakizashi(Consumer<FinishedRecipe> writer, ItemLike result, ItemLike material, ItemLike nugget) {
        if (result == Items.AIR) return;
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
                .pattern("  N")
                .pattern(" M ")
                .pattern("H  ")
                .define('H', GWItems.HANDLE.get())
                .define('M', material)
                .define('N', nugget)
                .unlockedBy(getHasName(GWItems.HANDLE.get()), has(GWItems.HANDLE.get()))
                .save(writer);
    }

    private void bow(Consumer<FinishedRecipe> writer, ItemLike result, ItemLike material) {
        if (result == Items.AIR) return;
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
                .pattern(" NS").pattern("H S").pattern(" NS")
                .define('H', GWItems.HANDLE.get()).define('N', material).define('S', Items.STRING)
                .unlockedBy(getHasName(GWItems.HANDLE.get()), has(GWItems.HANDLE.get()))
                .save(writer);
    }

    private void knife(Consumer<FinishedRecipe> writer, ItemLike result, ItemLike material) {
        if (result == Items.AIR) return;
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result)
                .pattern("   ").pattern(" M ").pattern("H  ")
                .define('H', Items.STICK).define('M', material)
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK)).save(writer);
    }

    private void copyTemplate(Consumer<FinishedRecipe> writer, Item template, ItemLike baseBlock) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, template, 2)
                .pattern("DTD").pattern("DBD").pattern("DDD")
                .define('T', template).define('D', Items.DIAMOND).define('B', baseBlock)
                .unlockedBy(getHasName(template), has(template))
                .save(writer, GW.MOD_ID + ":" + getItemName(template) + "_copy");
    }

    private void knifeRecipe(Consumer<FinishedRecipe> writer, ItemLike result, int count, TagKey<Item> leather, TagKey<Item> itemTagKey, ItemLike... ingredients) {
        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, count);
        builder.requires(leather).requires(itemTagKey);
        for (ItemLike item : ingredients) builder.requires(item);
        builder.requires(ForgeTags.TOOLS_KNIVES).unlockedBy("has_knife", has(ForgeTags.TOOLS_KNIVES)).save(writer);
    }

    @SuppressWarnings("unchecked")
    private void assemble(Consumer<FinishedRecipe> writer, ItemLike result, int count, Object... ingredients) {
        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, count);
        for (Object ing : ingredients) {
            if (ing instanceof TagKey) builder.requires((TagKey<Item>) ing);
            else if (ing instanceof ItemLike) builder.requires((ItemLike) ing);
        }
        ItemLike firstIng = (ingredients[0] instanceof TagKey) ? null : (ItemLike) ingredients[0];
        builder.unlockedBy("has_ingredients", firstIng != null ? has(firstIng) : has((TagKey<Item>) ingredients[0])).save(writer);
    }

    private void decompress(Consumer<FinishedRecipe> writer, ItemLike result, int count, ItemLike base) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result, count).requires(base).unlockedBy(getHasName(base), has(base)).save(writer);
    }

    private void generateCooking(Consumer<FinishedRecipe> writer, List<ItemLike> ingredients, Item result, String group) {
        oreSmelting(writer, ingredients, RecipeCategory.MISC, result, 0.7f, 200, group);
        oreBlasting(writer, ingredients, RecipeCategory.MISC, result, 0.7f, 100, group);
    }

    protected static void oreSmelting(@NotNull Consumer<FinishedRecipe> pWriter, List<ItemLike> pIngredients, @NotNull RecipeCategory pCategory, @NotNull ItemLike pResult, float pExperience, int pCookingTime, @NotNull String pGroup) {
        oreCooking(pWriter, RecipeSerializer.SMELTING_RECIPE, pIngredients, pCategory, pResult, pExperience, pCookingTime, pGroup, "_from_smelting");
    }

    protected static void oreBlasting(@NotNull Consumer<FinishedRecipe> pWriter, List<ItemLike> pIngredients, @NotNull RecipeCategory pCategory, @NotNull ItemLike pResult, float pExperience, int pCookingTime, @NotNull String pGroup) {
        oreCooking(pWriter, RecipeSerializer.BLASTING_RECIPE, pIngredients, pCategory, pResult, pExperience, pCookingTime, pGroup, "_from_blasting");
    }

    protected static void oreCooking(@NotNull Consumer<FinishedRecipe> pWriter, @NotNull RecipeSerializer<? extends AbstractCookingRecipe> pIngredientsSerializer, List<ItemLike> pIngredients, @NotNull RecipeCategory pCategory, @NotNull ItemLike pResult, float pExperience, int pCookingTime, @NotNull String pGroup, String pSuffix) {
        for(ItemLike item : pIngredients) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(item), pCategory, pResult, pExperience, pCookingTime, pIngredientsSerializer)
                    .group(pGroup).unlockedBy(getHasName(item), has(item))
                    .save(pWriter, GW.MOD_ID + ":" + getItemName(pResult) + pSuffix + "_" + getItemName(item));
        }
    }

    private Item getItemByReflection(String name) {
        try {
            try {
                Object obj = GWItems.class.getField(name).get(null);
                if (obj instanceof RegistryObject<?> ro) return (Item) ro.get();
            } catch (NoSuchFieldException e) {
                Object obj = GCItems.class.getField(name).get(null);
                if (obj instanceof RegistryObject<?> ro) return (Item) ro.get();
            }
        } catch (Exception e) { }
        return Items.AIR;
    }

    protected static @NotNull String getItemName(ItemLike item) {
        ResourceLocation key = item.asItem().builtInRegistryHolder().key().location();
        return key.getPath();
    }
}