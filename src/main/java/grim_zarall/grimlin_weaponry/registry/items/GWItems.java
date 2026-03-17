package grim_zarall.grimlin_weaponry.registry.items;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.items.type.*;
import grim_zarall.grimlin_weaponry.registry.items.unique_items.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class GWItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, GW.MOD_ID);

    // --- Unique Weapons ---
    public static final RegistryObject<Item> DAWN_CLAYMORE = ITEMS.register("dawn_claymore",
            () -> new DawnClaymore(12, -3.0f, new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> PRECURSORS_SPEAR = ITEMS.register("precursors_spear",
            () -> new PrecursorsSpear(7, -2.4f, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> PLAGUE_MACE = ITEMS.register("plague_mace",
            () -> new PlagueMace(3, -3.0f, new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> TEMPEST_CUTLASS = ITEMS.register("tempest_cutlass",
            () -> new TempestCutlass(10, -2.0f, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> STORM_CUTLASS = ITEMS.register("storm_cutlass",
            () -> new StormCutlass(10, -2.4f, new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> VIOLET_DAGGER = ITEMS.register("violet_dagger",
            () -> new VioletDagger(6, -2.0f, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<Item> UMBRAL_KATANA = ITEMS.register("umbral_katana",
            () -> new UmbralKatana(10, -2.4f, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    // --- Grimlin Weapons: Claymores (Modifier: 7) ---
    public static final RegistryObject<Item> STONE_CLAYMORE = claymore("stone_claymore", Tiers.STONE, 7, -2.85F, 196);
    public static final RegistryObject<Item> IRON_CLAYMORE = claymore("iron_claymore", Tiers.IRON, 7, -2.85F, 375);
    public static final RegistryObject<Item> GOLD_CLAYMORE = claymore("gold_claymore", Tiers.GOLD, 7, -2.85F, 64);
    public static final RegistryObject<Item> DIAMOND_CLAYMORE = claymore("diamond_claymore", Tiers.DIAMOND, 7, -2.85F, 2341);
    public static final RegistryObject<Item> NETHERITE_CLAYMORE = claymore("netherite_claymore", Tiers.NETHERITE, 7, -2.85F, 3146);
    public static final RegistryObject<Item> SANGUINITE_CLAYMORE = sanguiniteClaymore("sanguinite_claymore", 7, -3.0F, 500);
    public static final RegistryObject<Item> VOID_ACRITE_CLAYMORE = voidClaymore("void_acrite_claymore", 7, -3.05F, 4146);

    // --- Grimlin Weapons: Scythes (Modifier: 5) ---
    public static final RegistryObject<Item> STONE_SCYTHE = scythe("stone_scythe", Tiers.STONE, 5, -2.6F, 168);
    public static final RegistryObject<Item> IRON_SCYTHE = scythe("iron_scythe", Tiers.IRON, 5, -2.6F, 355);
    public static final RegistryObject<Item> GOLD_SCYTHE = scythe("gold_scythe", Tiers.GOLD, 5, -2.6F, 52);
    public static final RegistryObject<Item> DIAMOND_SCYTHE = scythe("diamond_scythe", Tiers.DIAMOND, 5, -2.6F, 2321);
    public static final RegistryObject<Item> NETHERITE_SCYTHE = scythe("netherite_scythe", Tiers.NETHERITE, 5, -2.6F, 3126);
    public static final RegistryObject<Item> SANGUINITE_SCYTHE = sanguiniteScythe("sanguinite_scythe", 5, -2.6F, 500);
    public static final RegistryObject<Item> VOID_ACRITE_SCYTHE = voidScythe("void_acrite_scythe", 5, -2.8F, 4126);

    // --- Grimlin Weapons: Spears (Modifier: 5) ---
    public static final RegistryObject<Item> STONE_SPEAR = spear("stone_spear", Tiers.STONE, 5, -2.4F, 148);
    public static final RegistryObject<Item> IRON_SPEAR = spear("iron_spear", Tiers.IRON, 5, -2.4F, 335);
    public static final RegistryObject<Item> GOLD_SPEAR = spear("gold_spear", Tiers.GOLD, 5, -2.4F, 42);
    public static final RegistryObject<Item> DIAMOND_SPEAR = spear("diamond_spear", Tiers.DIAMOND, 5, -2.4F, 2301);
    public static final RegistryObject<Item> NETHERITE_SPEAR = spear("netherite_spear", Tiers.NETHERITE, 5, -2.4F, 3106);
    public static final RegistryObject<Item> SANGUINITE_SPEAR = sanguiniteSpear("sanguinite_spear", 5, -2.4F, 500);
    public static final RegistryObject<Item> VOID_ACRITE_SPEAR = voidSpear("void_acrite_spear", 5, -2.6F, 4106);

    // --- Grimlin Weapons: Halberds (Modifier: 5) ---
    public static final RegistryObject<Item> STONE_HALBERD = halberd("stone_halberd", Tiers.STONE, 5, -2.8F, 148);
    public static final RegistryObject<Item> IRON_HALBERD = halberd("iron_halberd", Tiers.IRON, 5, -2.8F, 335);
    public static final RegistryObject<Item> GOLD_HALBERD = halberd("gold_halberd", Tiers.GOLD, 5, -2.8F, 42);
    public static final RegistryObject<Item> DIAMOND_HALBERD = halberd("diamond_halberd", Tiers.DIAMOND, 5, -2.8F, 2301);
    public static final RegistryObject<Item> NETHERITE_HALBERD = halberd("netherite_halberd", Tiers.NETHERITE, 5, -2.8F, 3106);
    public static final RegistryObject<Item> SANGUINITE_HALBERD = sanguiniteHalberd("sanguinite_halberd", 5, -2.8F, 500);
    public static final RegistryObject<Item> VOID_ACRITE_HALBERD = voidHalberd("void_acrite_halberd", 5, -2.8F, 4106);

    // --- Grimlin Weapons: Swords (Modifier: 4) ---
    public static final RegistryObject<Item> STONE_SWORD = sword("stone_sword", Tiers.STONE, 4, -2.6F, 131);
    public static final RegistryObject<Item> IRON_SWORD = sword("iron_sword", Tiers.IRON, 4, -2.6F, 250);
    public static final RegistryObject<Item> GOLD_SWORD = sword("gold_sword", Tiers.GOLD, 4, -2.6F, 32);
    public static final RegistryObject<Item> DIAMOND_SWORD = sword("diamond_sword", Tiers.DIAMOND, 4, -2.6F, 1561);
    public static final RegistryObject<Item> NETHERITE_SWORD = sword("netherite_sword", Tiers.NETHERITE, 4, -2.6F, 2031);
    public static final RegistryObject<Item> SANGUINITE_SWORD = sanguiniteSword("sanguinite_sword", 4, -2.6F, 500);
    public static final RegistryObject<Item> VOID_ACRITE_SWORD = voidSword("void_acrite_sword", 4, -2.8F, 3031);

    // --- Grimlin Weapons: Maces (Modifier: 6) ---
    public static final RegistryObject<Item> STONE_MACE = mace("stone_mace", Tiers.STONE, 6, -3.2F, 141);
    public static final RegistryObject<Item> IRON_MACE = mace("iron_mace", Tiers.IRON, 6, -3.2F, 260);
    public static final RegistryObject<Item> GOLD_MACE = mace("gold_mace", Tiers.GOLD, 6, -3.2F, 42);
    public static final RegistryObject<Item> DIAMOND_MACE = mace("diamond_mace", Tiers.DIAMOND, 6, -3.2F, 1571);
    public static final RegistryObject<Item> NETHERITE_MACE = mace("netherite_mace", Tiers.NETHERITE, 6, -3.2F, 2041);
    public static final RegistryObject<Item> SANGUINITE_MACE = sanguiniteMace("sanguinite_mace", 6, -3.2F, 500);
    public static final RegistryObject<Item> VOID_ACRITE_MACE = voidMace("void_acrite_mace", 6, -3.4F, 3041);

    // --- Grimlin Weapons: Katanas (Modifier: 4) ---
    public static final RegistryObject<Item> STONE_KATANA = katana("stone_katana", Tiers.STONE, 4, -2.2F, 81);
    public static final RegistryObject<Item> IRON_KATANA = katana("iron_katana", Tiers.IRON, 4, -2.2F, 200);
    public static final RegistryObject<Item> GOLD_KATANA = katana("gold_katana", Tiers.GOLD, 4, -2.2F, 32);
    public static final RegistryObject<Item> DIAMOND_KATANA = katana("diamond_katana", Tiers.DIAMOND, 4, -2.2F, 1511);
    public static final RegistryObject<Item> NETHERITE_KATANA = katana("netherite_katana", Tiers.NETHERITE, 4, -2.2F, 1981);
    public static final RegistryObject<Item> SANGUINITE_KATANA = sanguiniteKatana("sanguinite_katana", 4, -2.2F, 500);
    public static final RegistryObject<Item> VOID_ACRITE_KATANA = voidKatana("void_acrite_katana", 4, -2.4F, 3031);

    // --- Grimlin Weapons: Wakizashi (Modifier: 3) ---
    public static final RegistryObject<Item> STONE_WAKIZASHI = wakizasi("stone_wakizashi", Tiers.STONE, 3, -1.8F, 60);
    public static final RegistryObject<Item> IRON_WAKIZASHI = wakizasi("iron_wakizashi", Tiers.IRON, 3, -1.8F, 150);
    public static final RegistryObject<Item> GOLD_WAKIZASHI = wakizasi("gold_wakizashi", Tiers.GOLD, 3, -1.8F, 24);
    public static final RegistryObject<Item> DIAMOND_WAKIZASHI = wakizasi("diamond_wakizashi", Tiers.DIAMOND, 3, -1.8F, 1133);
    public static final RegistryObject<Item> NETHERITE_WAKIZASHI = wakizasi("netherite_wakizashi", Tiers.NETHERITE, 3, -1.8F, 1485);
    public static final RegistryObject<Item> SANGUINITE_WAKIZASHI = sanguiniteWakizashi("sanguinite_wakizashi", 3, -1.8F, 375);
    public static final RegistryObject<Item> VOID_ACRITE_WAKIZASHI = voidWakizashi("void_acrite_wakizashi", 3, -2.0F, 2273);

    // --- Grimlin Weapons: Bows ---
    public static final RegistryObject<Item> IRON_BOW = bow("iron_bow", Tiers.IRON, 1.0f, 1.0f);
    public static final RegistryObject<Item> SANGUINITE_BOW = sanguiniteBow("sanguinite_bow", 1.0f, 1.0f);
    public static final RegistryObject<Item> GOLD_BOW = bow("gold_bow", Tiers.GOLD, 0.5f, 1.2f);
    public static final RegistryObject<Item> DIAMOND_BOW = bow("diamond_bow", Tiers.DIAMOND, 2.0f, 1.0f);
    public static final RegistryObject<Item> NETHERITE_BOW = bow("netherite_bow", Tiers.NETHERITE, 2.5f, 1.0f);
    public static final RegistryObject<Item> VOID_ACRITE_BOW = voidBow("void_acrite_bow", 3.5f, 1.0f);

    // --- Grimlin Items & Accessories ---
    public static final RegistryObject<Item> HANDLE = ITEMS.register("handle",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> UMBRAL_SHEATH = sheath("umbral_sheath", Rarity.EPIC);
    public static final RegistryObject<Item> STONE_SHEATH = sheath("stone_sheath", Rarity.COMMON);
    public static final RegistryObject<Item> IRON_SHEATH = sheath("iron_sheath", Rarity.COMMON);
    public static final RegistryObject<Item> GOLD_SHEATH = sheath("gold_sheath", Rarity.COMMON);
    public static final RegistryObject<Item> DIAMOND_SHEATH = sheath("diamond_sheath", Rarity.UNCOMMON);
    public static final RegistryObject<Item> NETHERITE_SHEATH = sheath("netherite_sheath", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SANGUINITE_SHEATH = sheath("sanguinite_sheath", Rarity.EPIC);
    public static final RegistryObject<Item> VOID_ACRITE_SHEATH = sheath("void_acrite_sheath", Rarity.RARE);

    public static void init() {}

    // ==========================================
    //            INTERNAL HELPERS
    // ==========================================

    private static RegistryObject<Item> sword(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new SwordItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidSword(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new SwordItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteSword(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new SwordItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Claymore Helpers ---
    private static RegistryObject<Item> claymore(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new ClaymoreItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidClaymore(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new ClaymoreItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteClaymore(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new ClaymoreItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Katana Helpers ---
    private static RegistryObject<Item> katana(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new KatanaItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidKatana(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new KatanaItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteKatana(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new KatanaItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Mace Helpers ---
    private static RegistryObject<Item> mace(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new MaceItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidMace(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new MaceItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteMace(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new MaceItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Scythe Helpers ---
    private static RegistryObject<Item> scythe(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new ScytheItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidScythe(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new ScytheItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteScythe(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new ScytheItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Spear Helpers ---
    private static RegistryObject<Item> spear(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new SpearItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidSpear(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new SpearItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteSpear(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new SpearItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Halberd Helpers ---
    private static RegistryObject<Item> halberd(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new HalberdItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidHalberd(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new HalberdItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteHalberd(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new HalberdItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Wakizashi Helpers ---
    private static RegistryObject<Item> wakizasi(String name, Tier tier, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new WakizashiItem(tier, damage, speed, new Item.Properties().defaultDurability(dur)));
    }

    private static RegistryObject<Item> voidWakizashi(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new WakizashiItem(GWTiers.VOID_ACRITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteWakizashi(String name, int damage, float speed, int dur) {
        return ITEMS.register(name, () -> new WakizashiItem(GWTiers.SANGUINITE, damage, speed, new Item.Properties().defaultDurability(dur).rarity(Rarity.EPIC)));
    }

    // --- Bow Helpers ---
    private static RegistryObject<Item> bow(String name, Tier tier, float damageMod, float speedMod) {
        return ITEMS.register(name, () -> new TieredBowItem(tier, damageMod, speedMod, new Item.Properties()));
    }

    private static RegistryObject<Item> voidBow(String name, float damageMod, float speedMod) {
        return ITEMS.register(name, () -> new TieredBowItem(GWTiers.VOID_ACRITE, damageMod, speedMod, new Item.Properties().rarity(Rarity.RARE)));
    }

    private static RegistryObject<Item> sanguiniteBow(String name, float damageMod, float speedMod) {
        return ITEMS.register(name, () -> new TieredBowItem(GWTiers.SANGUINITE, damageMod, speedMod, new Item.Properties().rarity(Rarity.EPIC)));
    }

    private static RegistryObject<Item> sheath(String name, Rarity rarity) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1).rarity(rarity)));
    }
}