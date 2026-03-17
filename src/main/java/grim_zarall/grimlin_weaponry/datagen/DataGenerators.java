package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        // 1. WorldGen & Damage Types
        GWWorldGenProvider worldGenProvider = new GWWorldGenProvider(packOutput, lookupProvider);
        generator.addProvider(event.includeServer(), worldGenProvider);

        // 2. Damage Type Tags
        generator.addProvider(event.includeServer(), new GWDamageTypeTagProvider(packOutput, lookupProvider, existingFileHelper));

        // 3. Recipes & Loot
        generator.addProvider(event.includeServer(), new GWRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), GWLootTableProvider.create(packOutput));

        // 4. Tags (Block and Item)
        GWBlockTagGenerator blockTagGenerator = generator.addProvider(event.includeServer(),
                new GWBlockTagGenerator(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new GWItemTagGenerator(packOutput, lookupProvider, blockTagGenerator.contentsGetter(), existingFileHelper));

        // 5. Client Providers
        generator.addProvider(event.includeClient(), new GWBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new GWItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new GWMetadataProvider(packOutput));
        generator.addProvider(event.includeClient(), new GWParticleDescriptionProvider(packOutput, existingFileHelper));

        // 6. Capabilities & Misc
        generator.addProvider(event.includeServer(), new GWGlobalLootModifiersProvider(packOutput));
        generator.addProvider(event.includeServer(), new GWCapabilityProvider(packOutput));
        generator.addProvider(event.includeServer(), new GWItemSkinProvider(packOutput));

        // 7. Advancements
        generator.addProvider(event.includeServer(), new GWAdvancementProvider(packOutput, lookupProvider, existingFileHelper));

    }
}