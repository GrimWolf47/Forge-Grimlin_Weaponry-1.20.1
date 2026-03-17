package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class GWItemModelProvider extends ItemModelProvider {
    public GWItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, GW.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // --- Unique Weapons ---
        customWeapon("storm_cutlass", "custom/storm_sword", "0", "storms_edge");
        customWeapon("tempest_cutlass", "custom/storm_sword", "0", "storm_bringer");
        customWeapon("umbral_katana", "custom/zarall_katana", "0", "umbral_katana");
        customWeapon("dawn_claymore", "custom/dawn_breaker", "0", "dawn_breaker");
        customWeapon("precursors_spear", "custom/precursors_sorrow", "3", "precursors_sorrow");
        customWeapon("plague_mace", "custom/plague_bringer", "1", "plague_bringer");
        customWeapon("violet_dagger", "custom/zarall_wakizashi", "0", "violet_reaver");
        customWeapon("umbral_sheath", "custom/zarall_sheath", "0", "umbral_sheath");
        customWeapon("handle", "custom/handle", "0", "handle");

        // --- Grimlin Weapons (Tiered Sets) ---
        weaponSet("claymore", "custom/claymore", "0", "claymore");
        weaponSet("scythe", "custom/scythe", "0", "scythe");
        weaponSet("spear", "custom/spear", "0", "spear");
        weaponSet("halberd", "custom/halberd", "0", "halberd");
        weaponSet("sword", "custom/longsword", "0", "longsword");
        weaponSet("katana", "custom/katana", "0", "katana");
        weaponSet("mace", "custom/mace", "2", "mace");
        weaponSet("knife", "custom/knife", "0", "knife");
        weaponSet("wakizashi", "custom/wakizashi", "0", "wakizashi");

        weaponSet("sheath", "custom/sheath", "2", "sheath");

        // --- Grimlin Ranged Weapons (Tiered Sets) ---
        String[] bowMaterials = {
                "iron", "sanguinite", "gold", "diamond", "netherite", "void_acrite"
        };
        for (String material : bowMaterials) {
            customBow(material);
        }

        // --- Simple Items ---
        simpleItem(GCItems.CRUSHED_NETHERITE_SCRAP);
        simpleItem(GCItems.RAW_VOID_ACRITE);
        simpleItem(GCItems.VOID_ACRITE_INGOT);
        simpleItem(GCItems.VOID_ACRITE_PLATE);
        simpleItem(GCItems.HEATED_VOID_ACRITE_PLATE);
        simpleItem(GCItems.HEATED_VOID_ACRITE_INGOT);
        simpleItem(GCItems.RAW_SANGUINITE);
        simpleItem(GCItems.SANGUINITE_INGOT);
        simpleItem(GCItems.LEATHER_STRIPS);
        simpleItem(GCItems.DIAMOND_NUGGET);
        simpleItem(GCItems.DARK_MATTER);
        simpleItem(GCItems.ABYSS_STAR);
        simpleItem(GCItems.ABYSSAL_ICHOR_BOTTLE);
        simpleItem(GCItems.ABYSSAL_ICHOR_BUCKET);
        simpleItem(GCItems.ABYSSAL_SMITHING_TEMPLATE);
        simpleItem(GCItems.SANGUINITE_SMITHING_TEMPLATE);
    }

    /**
     * Helper to generate a Bow with its 3 pulling states.
     */
    private void customBow(String material) {
        // e.g., turns "iron" into "iron_bow"
        String name = material + "_bow";

        // 1. MAIN BOW: Generates "iron_bow.json" using the material-less "custom/bow" parent
        withExistingParent(name, modLoc("custom/bow"))
                // Applies "iron_bow.png" texture to layer0
                .texture("0", modLoc("item/" + name))

                .override()
                .predicate(mcLoc("pulling"), 1.0F)
                // 2. PULLING 0: Generates "iron_bow_pulling_0.json" using "custom/bow_pulling_0" parent
                .model(withExistingParent(name + "_pulling_0", modLoc("custom/bow_pulling_0"))
                        // Applies "iron_bow_pulling_0.png" texture to layer1
                        .texture("1", modLoc("item/" + name + "_pulling_0")))
                .end()

                .override()
                .predicate(mcLoc("pulling"), 1.0F)
                .predicate(mcLoc("pull"), 0.65F)
                // 3. PULLING 1: Generates "iron_bow_pulling_1.json" using "custom/bow_pulling_1" parent
                .model(withExistingParent(name + "_pulling_1", modLoc("custom/bow_pulling_1"))
                        // Applies "iron_bow_pulling_1.png" texture to layer2
                        .texture("2", modLoc("item/" + name + "_pulling_1")))
                .end()

                .override()
                .predicate(mcLoc("pulling"), 1.0F)
                .predicate(mcLoc("pull"), 0.9F)
                // 4. PULLING 2: Generates "iron_bow_pulling_2.json" using "custom/bow_pulling_2" parent
                .model(withExistingParent(name + "_pulling_2", modLoc("custom/bow_pulling_2"))
                        // Applies "iron_bow_pulling_2.png" texture to layer3
                        .texture("3", modLoc("item/" + name + "_pulling_2")))
                .end();
    }

    private void weaponSet(String registrySuffix, String parentModel, String textureKey, String textureSuffix) {
        String[] materials = {"stone", "iron", "gold", "sanguinite", "diamond", "netherite", "void_acrite"};

        for (String material : materials) {
            String registryName = material + "_" + registrySuffix;
            String textureName = material + "_" + textureSuffix;

            withExistingParent(registryName, modLoc(parentModel))
                    .texture(textureKey, modLoc("item/" + textureName));
        }
    }

    private void customWeapon(String registryName, String parentModel, String textureKey, String textureName) {
        withExistingParent(registryName, modLoc(parentModel))
                .texture(textureKey, modLoc("item/" + textureName));
    }

    private void simpleItem(RegistryObject<Item> item) {
        withExistingParent(item.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", modLoc("item/" + item.getId().getPath()));
    }
}