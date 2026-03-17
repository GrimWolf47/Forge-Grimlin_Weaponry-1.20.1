package grim_zarall.grimlin_weaponry.compat.create;

import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeFactory;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeBuilder;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public class CreateCompatRecipes {

    public static void register(Consumer<FinishedRecipe> pWriter) {

        // --- MIXING ---
        mixing(pWriter, "abyss_star_mixing", HeatCondition.SUPERHEATED, GCItems.ABYSS_STAR.get(),
                Ingredient.of(Items.NETHER_STAR), Ingredient.of(GCItems.DARK_MATTER.get()));

        processing(pWriter, "abyssal_ichor_mixing", MixingRecipe::new, b -> b
                .withItemIngredients(
                        Ingredient.of(GCItems.ABYSS_STAR.get()),
                        Ingredient.of(Items.END_CRYSTAL),
                        Ingredient.of(GCItems.DARK_MATTER.get()),
                        Ingredient.of(Items.DRAGON_BREATH),
                        Ingredient.of(Items.ECHO_SHARD))
                .withFluidIngredients(
                        FluidIngredient.fromFluid(Fluids.LAVA, 1000)
                )
                .requiresHeat(HeatCondition.SUPERHEATED)
                .output(new FluidStack(GCFluids.SOURCE_ABYSSAL_ICHOR.get(), 1000))
                .output(Items.GLASS_BOTTLE)
        );

        processing(pWriter, "fill_abyssal_ichor", FillingRecipe::new, b -> b
                .withItemIngredients(Ingredient.of(Items.GLASS_BOTTLE))
                .withFluidIngredients(FluidIngredient.fromFluid(GCFluids.SOURCE_ABYSSAL_ICHOR.get(), 250))
                .output(GCItems.ABYSSAL_ICHOR_BOTTLE.get())
        );

        processing(pWriter, "raw_void_metal_mixing", MixingRecipe::new, b -> b
                .withItemIngredients(Ingredient.of(GCItems.CRUSHED_NETHERITE_SCRAP.get()))
                .withFluidIngredients(FluidIngredient.fromFluid(GCFluids.SOURCE_ABYSSAL_ICHOR.get(), 500))
                .requiresHeat(HeatCondition.SUPERHEATED)
                .output(GCItems.RAW_VOID_ACRITE.get()));

        // --- FILLING ---
        waterCooling(pWriter, "cool_void_ingot", GCItems.HEATED_VOID_ACRITE_INGOT.get(), GCItems.VOID_ACRITE_INGOT.get());
        waterCooling(pWriter, "cool_void_plate", GCItems.HEATED_VOID_ACRITE_PLATE.get(), GCItems.VOID_ACRITE_PLATE.get());

        // --- SEQUENCED ASSEMBLY ---
        sequencedAssembly(pWriter, "heated_void_plate_assembly", b -> b
                .require(GCItems.VOID_ACRITE_INGOT.get())
                .transitionTo(GCItems.HEATED_VOID_ACRITE_INGOT.get())
                .addStep(FillingRecipe::new, s -> s.withFluidIngredients(
                        FluidIngredient.fromFluid(GCFluids.SOURCE_ABYSSAL_ICHOR.get(), 250)))
                .addStep(PressingRecipe::new, s -> s)
                .addStep(PressingRecipe::new, s -> s)
                .loops(1)
                .addOutput(GCItems.HEATED_VOID_ACRITE_PLATE.get(), 0.842f)
                .addOutput(GCItems.VOID_ACRITE_INGOT.get(), 0.158f)
        );

        // --- CRUSHING ---
        processing(pWriter, "crushing_netherite_ingot", CrushingRecipe::new, b -> b
                .withItemIngredients(Ingredient.of(Items.NETHERITE_INGOT))
                .duration(400)
                .output(0.6f, new ItemStack(GCItems.CRUSHED_NETHERITE_SCRAP.get()))
                .output(0.15f, new ItemStack(Items.NETHERITE_SCRAP))
                .output(0.10f, new ItemStack(GCItems.CRUSHED_NETHERITE_SCRAP.get()))
        );

        // --- SANGUINITE ORE CRUSHING ---
        sanguiniteCrushing(pWriter, GCBlocks.SANGUINITE_ORE.get(), Items.COBBLESTONE);
        sanguiniteCrushing(pWriter, GCBlocks.DEEPSLATE_SANGUINITE_ORE.get(), Items.COBBLED_DEEPSLATE);
        sanguiniteCrushing(pWriter, GCBlocks.ANDESITE_SANGUINITE_ORE.get(), Items.ANDESITE);
        sanguiniteCrushing(pWriter, GCBlocks.DIORITE_SANGUINITE_ORE.get(), Items.DIORITE);
        sanguiniteCrushing(pWriter, GCBlocks.GRANITE_SANGUINITE_ORE.get(), Items.GRANITE);
        sanguiniteCrushing(pWriter, GCBlocks.TUFF_SANGUINITE_ORE.get(), Items.TUFF);
        sanguiniteCrushing(pWriter, GCBlocks.BLACKSTONE_SANGUINITE_ORE.get(), Items.BLACKSTONE);
    }

    // --- HELPERS ---

    private static void sanguiniteCrushing(Consumer<FinishedRecipe> writer, Block ore, Item stoneType) {
        String name = ForgeRegistries.BLOCKS.getKey(ore).getPath() + "_crushing";

        // Bulletproof fetch bypassing Create's Registrate API entirely
        Item expNugget = ForgeRegistries.ITEMS.getValue(new ResourceLocation("create", "experience_nugget"));

        processing(writer, name, CrushingRecipe::new, b -> b
                .withItemIngredients(Ingredient.of(ore))
                .duration(250)
                .output(new ItemStack(GCItems.RAW_SANGUINITE.get()))
                .output(0.75f, new ItemStack(GCItems.RAW_SANGUINITE.get()))
                .output(0.75f, new ItemStack(expNugget != null ? expNugget : Items.AIR))
                .output(0.12f, new ItemStack(stoneType))
        );
    }

    private static void waterCooling(Consumer<FinishedRecipe> writer, String name, Item input, Item output) {
        processing(writer, name, FillingRecipe::new, b -> b
                .withItemIngredients(Ingredient.of(input))
                .withFluidIngredients(FluidIngredient.fromFluid(Fluids.WATER, 1000))
                .output(output));
    }

    private static void mixing(Consumer<FinishedRecipe> writer, String name, HeatCondition heat, Item output, Ingredient... inputs) {
        processing(writer, name, MixingRecipe::new, b -> {
            for (Ingredient input : inputs) b.withItemIngredients(input);
            b.requiresHeat(heat).output(output);
        });
    }

    private static void mixing(Consumer<FinishedRecipe> writer, String name, HeatCondition heat, FluidStack output, Ingredient... inputs) {
        processing(writer, name, MixingRecipe::new, b -> {
            for (Ingredient input : inputs) b.withItemIngredients(input);
            b.requiresHeat(heat).output(output);
        });
    }

    private static <T extends ProcessingRecipe<?>> void processing(Consumer<FinishedRecipe> writer, String name, ProcessingRecipeFactory<T> factory, Consumer<ProcessingRecipeBuilder<T>> builderAction) {
        ResourceLocation id = new ResourceLocation(GW.MOD_ID, name);
        conditionally(writer, id, b -> {
            ProcessingRecipeBuilder<T> builder = new ProcessingRecipeBuilder<>(factory, id);
            builderAction.accept(builder);
            builder.build(b);
        });
    }

    private static void sequencedAssembly(Consumer<FinishedRecipe> writer, String name, UnaryOperator<SequencedAssemblyRecipeBuilder> builderAction) {
        ResourceLocation id = new ResourceLocation(GW.MOD_ID, name);
        conditionally(writer, id, b -> builderAction.apply(new SequencedAssemblyRecipeBuilder(id)).build(b));
    }

    private static void conditionally(Consumer<FinishedRecipe> writer, ResourceLocation id, Consumer<Consumer<FinishedRecipe>> recipeLogic) {
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("create"))
                .addRecipe(recipeLogic)
                .build(writer, id);
    }
}