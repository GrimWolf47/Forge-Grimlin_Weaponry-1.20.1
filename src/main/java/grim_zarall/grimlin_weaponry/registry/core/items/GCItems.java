package grim_zarall.grimlin_weaponry.registry.core.items;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import grim_zarall.grimlin_weaponry.registry.items.tools.*;
import grim_zarall.grimlin_weaponry.registry.core.items.AbyssStar;
import grim_zarall.grimlin_weaponry.registry.core.items.AbyssSmithingTemplate;
import grim_zarall.grimlin_weaponry.registry.core.items.SanguiniteSmithingTemplate;
import grim_zarall.grimlin_weaponry.registry.core.items.AbyssalIchorBottle;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class GCItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, GW.MOD_ID);

    // --- HELPER METHODS ---
    private static RegistryObject<Item> registerItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> registerEpicItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    }

    private static RegistryObject<Item> registerBlockItem(RegistryObject<Block> block) {
        return ITEMS.register(block.getId().getPath(),
                () -> new BlockItem(block.get(), new Item.Properties()));
    }

    // Ore Block Items
    public static final RegistryObject<Item> DARK_MATTER_ORE = registerBlockItem(GCBlocks.DARK_MATTER_ORE);
    public static final RegistryObject<Item> SANGUINITE_ORE = registerBlockItem(GCBlocks.SANGUINITE_ORE);
    public static final RegistryObject<Item> DEEPSLATE_SANGUINITE_ORE = registerBlockItem(GCBlocks.DEEPSLATE_SANGUINITE_ORE);
    public static final RegistryObject<Item> ANDESITE_SANGUINITE_ORE = registerBlockItem(GCBlocks.ANDESITE_SANGUINITE_ORE);
    public static final RegistryObject<Item> DIORITE_SANGUINITE_ORE = registerBlockItem(GCBlocks.DIORITE_SANGUINITE_ORE);
    public static final RegistryObject<Item> GRANITE_SANGUINITE_ORE = registerBlockItem(GCBlocks.GRANITE_SANGUINITE_ORE);
    public static final RegistryObject<Item> TUFF_SANGUINITE_ORE = registerBlockItem(GCBlocks.TUFF_SANGUINITE_ORE);
    public static final RegistryObject<Item> BLACKSTONE_SANGUINITE_ORE = registerBlockItem(GCBlocks.BLACKSTONE_SANGUINITE_ORE);

    // --- MATERIALS (VOID ACRITE) ---
    public static final RegistryObject<Item> RAW_VOID_ACRITE = registerEpicItem("raw_void_acrite");
    public static final RegistryObject<Item> VOID_ACRITE_INGOT = registerEpicItem("void_acrite_ingot");
    public static final RegistryObject<Item> VOID_ACRITE_PLATE = registerEpicItem("void_acrite_plate");
    public static final RegistryObject<Item> HEATED_VOID_ACRITE_INGOT = registerEpicItem("heated_void_acrite_ingot");
    public static final RegistryObject<Item> HEATED_VOID_ACRITE_PLATE = registerEpicItem("heated_void_acrite_plate");
    public static final RegistryObject<Item> DARK_MATTER = registerEpicItem("dark_matter");

    // --- MATERIALS (SANGUINITE) ---
    public static final RegistryObject<Item> RAW_SANGUINITE = registerEpicItem("raw_sanguinite");
    public static final RegistryObject<Item> SANGUINITE_INGOT = registerEpicItem("sanguinite_ingot");

    // --- SPECIAL ITEMS ---
    public static final RegistryObject<Item> ABYSS_STAR = ITEMS.register("abyss_star", AbyssStar::new);
    public static final RegistryObject<Item> ABYSSAL_SMITHING_TEMPLATE = ITEMS.register("abyssal_smithing_template", AbyssSmithingTemplate::new);
    public static final RegistryObject<Item> SANGUINITE_SMITHING_TEMPLATE = ITEMS.register("sanguinite_smithing_template", SanguiniteSmithingTemplate::new);

    // --- FLUIDS ---
    public static final RegistryObject<Item> ABYSSAL_ICHOR_BOTTLE = ITEMS.register("abyssal_ichor_bottle", () -> new AbyssalIchorBottle(new Item.Properties()));
    public static final RegistryObject<Item> ABYSSAL_ICHOR_BUCKET = ITEMS.register("abyssal_ichor_bucket",
            () -> new BucketItem(GCFluids.SOURCE_ABYSSAL_ICHOR, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    // --- MISC ---
    public static final RegistryObject<Item> DIAMOND_NUGGET = registerItem("diamond_nugget");
    public static final RegistryObject<Item> LEATHER_STRIPS = registerItem("leather_strips");
    public static final RegistryObject<Item> CRUSHED_NETHERITE_SCRAP = registerItem("crushed_netherite_scrap");

    // --- TOOLS ---
    public static final RegistryObject<Item> STONE_KNIFE = ITEMS.register("stone_knife", StoneKnife::new);
    public static final RegistryObject<Item> IRON_KNIFE = ITEMS.register("iron_knife", IronKnife::new);
    public static final RegistryObject<Item> GOLD_KNIFE = ITEMS.register("gold_knife", GoldKnife::new);
    public static final RegistryObject<Item> DIAMOND_KNIFE = ITEMS.register("diamond_knife", DiamondKnife::new);
    public static final RegistryObject<Item> NETHERITE_KNIFE = ITEMS.register("netherite_knife", NetheriteKnife::new);
    public static final RegistryObject<Item> SANGUINITE_KNIFE = ITEMS.register("sanguinite_knife", SanguiniteKnife::new);
    public static final RegistryObject<Item> VOID_ACRITE_KNIFE = ITEMS.register("void_acrite_knife", VoidMetalKnife::new);

    public static void init() {}
}