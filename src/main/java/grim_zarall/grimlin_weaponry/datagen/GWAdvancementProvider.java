package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class GWAdvancementProvider extends ForgeAdvancementProvider {

    public GWAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(new AdvancementGenerator()));
    }

    public static class AdvancementGenerator implements ForgeAdvancementProvider.AdvancementGenerator {
        @Override
        public void generate(HolderLookup.@NotNull Provider registries, @NotNull Consumer<Advancement> saver, @NotNull ExistingFileHelper existingFileHelper) {

            Advancement.Builder.advancement()
                    .display(
                            GWItems.GOLD_CLAYMORE.get(), // Icon
                            Component.literal("Why?"), // Title
                            Component.literal("A weapon that breaks in ten hits? At least the Piglins think it's pretty."), // Description
                            null,
                            FrameType.TASK,
                            true, // Show toast
                            true, // Announce to chat
                            true // Hidden until completed
                    )
                    .addCriterion("has_golden_weapon", InventoryChangeTrigger.TriggerInstance.hasItems(
                            ItemPredicate.Builder.item().of(
                                    GWItems.GOLD_CLAYMORE.get(),
                                    GWItems.GOLD_SCYTHE.get(),
                                    GWItems.GOLD_SPEAR.get(),
                                    GWItems.GOLD_SWORD.get(),
                                    GWItems.GOLD_MACE.get(),
                                    GWItems.GOLD_KATANA.get(),
                                    GWItems.GOLD_WAKIZASHI.get(),
                                    GWItems.GOLD_BOW.get()
                            ).build()
                    ))
                    .save(saver, new ResourceLocation(GW.MOD_ID, "main/golden_waste"), existingFileHelper);
        }
    }
}