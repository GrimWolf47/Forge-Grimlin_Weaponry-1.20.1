package grim_zarall.grimlin_weaponry;

import grim_zarall.grimlin_weaponry.config.GWConfig;
import grim_zarall.grimlin_weaponry.loot.ModLootModifiers;
import grim_zarall.grimlin_weaponry.network.GWPacketHandler;
import grim_zarall.grimlin_weaponry.compat.epicfight.EpicFightCompat;
import grim_zarall.grimlin_weaponry.registry.core.particles.GCParticles;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import grim_zarall.grimlin_weaponry.registry.core.fluids.types.GCFluidTypes;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import grim_zarall.grimlin_weaponry.registry.core.api.GWTabs;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;

import java.lang.reflect.Field;

@Mod(GW.MOD_ID)
public class GW {

    public static final String MOD_ID = "grimlin_weaponry";

    public GW(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        // 1. Compatibility & Config
        EpicFightCompat.init(modEventBus);
        context.registerConfig(ModConfig.Type.COMMON, GWConfig.SPEC, "grimlin_weaponry-common.toml");

        // 2. Registry Registration
        GCFluidTypes.FLUID_TYPES.register(modEventBus);
        GCFluids.FLUIDS.register(modEventBus);
        GCBlocks.BLOCKS.register(modEventBus);
        GCParticles.PARTICLES.register(modEventBus);
        GWEffects.EFFECTS.register(modEventBus);
        GWItems.ITEMS.register(modEventBus);
        GCItems.ITEMS.register(modEventBus);
        GWTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        // 3. Bus Listeners
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::commonSetup);

        // 4. Networking
        GWPacketHandler.register();

        // 5. Global Event Bus
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CauldronInteraction.EMPTY.put(GCItems.ABYSSAL_ICHOR_BUCKET.get(), (state, level, pos, player, hand, stack) -> CauldronInteraction.emptyBucket(level, pos, player, hand, stack,
                    GCBlocks.ABYSSAL_ICHOR_CAULDRON.get().defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA));

            GCBlocks.ABYSSAL_CAULDRON_INTERACTIONS.put(Items.BUCKET, (state, level, pos, player, hand, stack) -> CauldronInteraction.fillBucket(state, level, pos, player, hand, stack,
                    new ItemStack(GCItems.ABYSSAL_ICHOR_BUCKET.get()),
                    (s) -> true,
                    SoundEvents.BUCKET_FILL_LAVA));
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        // --- Custom "Unique" Tab ---
        if (event.getTabKey() == GWTabs.UNIQUE.getKey()) {
            event.accept(GWItems.DAWN_CLAYMORE);
            event.accept(GWItems.PRECURSORS_SPEAR);
            event.accept(GWItems.PLAGUE_MACE);
            event.accept(GWItems.TEMPEST_CUTLASS);
            event.accept(GWItems.STORM_CUTLASS);
            event.accept(GWItems.UMBRAL_KATANA);
            event.accept(GWItems.VIOLET_DAGGER);
        }

        // --- Custom "Weaponry" Tab ---
        if (event.getTabKey() == GWTabs.WEAPONRY.getKey()) {
            addWeaponSet(event, "CLAYMORE");
            addWeaponSet(event, "HALBERD"); // <-- Halberds added here!
            addWeaponSet(event, "SCYTHE");
            addWeaponSet(event, "SPEAR");
            addWeaponSet(event, "SWORD");
            addWeaponSet(event, "KATANA");
            addWeaponSet(event, "WAKIZASHI");
            addWeaponSet(event, "MACE");
            addWeaponSet(event, "BOW");
        }

        // --- Vanilla Ingredients Tab ---
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            insertAfter(event, Items.RAW_IRON, GCItems.RAW_SANGUINITE.get());
            insertAfter(event, Items.RAW_GOLD, GCItems.RAW_VOID_ACRITE.get());
            insertAfter(event, Items.IRON_INGOT, GCItems.SANGUINITE_INGOT.get());
            insertAfter(event, Items.IRON_NUGGET, GCItems.DIAMOND_NUGGET.get());
            insertAfter(event, Items.NETHERITE_INGOT, GCItems.CRUSHED_NETHERITE_SCRAP.get());
            insertAfter(event, GCItems.CRUSHED_NETHERITE_SCRAP.get(), GCItems.VOID_ACRITE_INGOT.get());
            insertAfter(event, GCItems.VOID_ACRITE_INGOT.get(), GCItems.VOID_ACRITE_PLATE.get());
            insertAfter(event, Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, GCItems.SANGUINITE_SMITHING_TEMPLATE.get());
            insertAfter(event, GCItems.SANGUINITE_SMITHING_TEMPLATE.get(), GCItems.ABYSSAL_SMITHING_TEMPLATE.get());
            insertAfter(event, Items.STICK, GWItems.HANDLE.get());
            insertAfter(event, Items.LEATHER, GCItems.LEATHER_STRIPS.get());
            insertAfter(event, Items.NETHER_STAR, GCItems.ABYSS_STAR.get());
            insertAfter(event, GCItems.ABYSS_STAR.get(), GCItems.DARK_MATTER.get());
        }

        // --- Vanilla Food/Drinks ---
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            insertAfter(event, Items.HONEY_BOTTLE, GCItems.ABYSSAL_ICHOR_BOTTLE.get());
        }

        // --- Vanilla Tools/Utilities ---
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            insertAfter(event, Items.MILK_BUCKET, GCItems.ABYSSAL_ICHOR_BUCKET.get());

            // Knives placed after respective hoes
            insertSafeAfter(event, Items.STONE_HOE, "STONE_KNIFE");
            insertSafeAfter(event, Items.IRON_HOE, "IRON_KNIFE");
            insertSafeAfter(event, "IRON_KNIFE", "SANGUINITE_KNIFE");
            insertSafeAfter(event, Items.GOLDEN_HOE, "GOLD_KNIFE");
            insertSafeAfter(event, Items.DIAMOND_HOE, "DIAMOND_KNIFE");
            insertSafeAfter(event, Items.NETHERITE_HOE, "NETHERITE_KNIFE");
            insertSafeAfter(event, "NETHERITE_KNIFE", "VOID_ACRITE_KNIFE");
        }

        // --- Vanilla Natural Blocks ---
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            insertAfter(event, Items.DEEPSLATE_IRON_ORE, GCItems.SANGUINITE_ORE.get());
            insertAfter(event, GCItems.SANGUINITE_ORE.get(), GCItems.DEEPSLATE_SANGUINITE_ORE.get());
            insertAfter(event, Items.BLACKSTONE, GCItems.BLACKSTONE_SANGUINITE_ORE.get());
            insertAfter(event, Items.ANCIENT_DEBRIS, GCItems.DARK_MATTER_ORE.get());
            insertAfter(event, Items.ANDESITE, GCItems.ANDESITE_SANGUINITE_ORE.get());
            insertAfter(event, Items.DIORITE, GCItems.DIORITE_SANGUINITE_ORE.get());
            insertAfter(event, Items.GRANITE, GCItems.GRANITE_SANGUINITE_ORE.get());
            insertAfter(event, Items.TUFF, GCItems.TUFF_SANGUINITE_ORE.get());
        }
    }

    // ==========================================
    //            OPTIMIZED HELPERS
    // ==========================================

    private void insertAfter(BuildCreativeModeTabContentsEvent event, Item anchor, Item itemToInsert) {
        if (itemToInsert == Items.AIR) return;
        ItemStack anchorStack = new ItemStack(anchor);
        ItemStack insertStack = new ItemStack(itemToInsert);

        if (event.getEntries().contains(anchorStack)) {
            event.getEntries().putAfter(anchorStack, insertStack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        } else {
            event.accept(itemToInsert);
        }
    }

    private void insertSafeAfter(BuildCreativeModeTabContentsEvent event, String anchorName, String insertName) {
        Item anchor = getItemSafe(anchorName);
        Item insertItem = getItemSafe(insertName);
        if (anchor != Items.AIR && insertItem != Items.AIR) {
            insertAfter(event, anchor, insertItem);
        }
    }

    private void insertSafeAfter(BuildCreativeModeTabContentsEvent event, Item anchor, String insertName) {
        Item insertItem = getItemSafe(insertName);
        if (insertItem != Items.AIR) {
            insertAfter(event, anchor, insertItem);
        }
    }

    private void addWeaponSet(BuildCreativeModeTabContentsEvent event, String type) {
        String[] materials = {"STONE", "IRON", "SANGUINITE", "GOLD", "DIAMOND", "NETHERITE", "VOID_ACRITE"};
        for (String material : materials) {
            Item item = getItemSafe(material + "_" + type);
            if (item != Items.AIR) {
                event.accept(item);
            }
        }
    }

    private Item getItemSafe(String name) {
        for (Class<?> clazz : new Class<?>[]{GWItems.class, GCItems.class}) {
            try {
                Field field = clazz.getField(name);
                if (field.get(null) instanceof RegistryObject<?> ro && ro.get() instanceof Item item) {
                    return item;
                }
            } catch (Exception ignored) {}
        }
        return Items.AIR;
    }
}