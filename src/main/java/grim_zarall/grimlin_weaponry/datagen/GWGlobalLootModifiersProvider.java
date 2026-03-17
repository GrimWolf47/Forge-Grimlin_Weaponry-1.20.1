package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.loot.AddDamagedWeaponModifier;
import grim_zarall.grimlin_weaponry.loot.AddItemModifier;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;
import net.minecraftforge.registries.RegistryObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class GWGlobalLootModifiersProvider extends GlobalLootModifierProvider {
    public GWGlobalLootModifiersProvider(PackOutput output) {
        super(output, GW.MOD_ID);
    }

    @Override
    protected void start() {
        // --- Smithing Templates ---
        // Using the single-string constructor is safer for 1.20.1 DataGen
        add("abyssal_template_end_city_loot", new AddItemModifier(new LootItemCondition[]{
                LootTableIdCondition.builder(new ResourceLocation("minecraft:chests/end_city_treasure")).build(),
                LootItemRandomChanceCondition.randomChance(0.25f).build()
        }, GCItems.ABYSSAL_SMITHING_TEMPLATE.get(), 1));

        add("abyssal_template_general_end_loot", new AddItemModifier(new LootItemCondition[]{
                LocationCheck.checkLocation(LocationPredicate.Builder.location().setDimension(Level.END)).build(),
                InvertedLootItemCondition.invert(LootTableIdCondition.builder(new ResourceLocation("minecraft:chests/end_city_treasure"))).build(),
                LootItemRandomChanceCondition.randomChance(0.10f).build()
        }, GCItems.ABYSSAL_SMITHING_TEMPLATE.get(), 1));

        add("sanguinite_template_dungeon_loot", new AddItemModifier(new LootItemCondition[]{
                AnyOfCondition.anyOf(
                        LootTableIdCondition.builder(new ResourceLocation("minecraft:chests/simple_dungeon")),
                        LootTableIdCondition.builder(new ResourceLocation("minecraft:chests/abandoned_mineshaft"))
                ).build(),
                LootItemRandomChanceCondition.randomChance(0.15f).build()
        }, GCItems.SANGUINITE_SMITHING_TEMPLATE.get(), 1));

        // --- Tiered Weapon Loot ---
        String[] earlyDungeons = {"simple_dungeon", "abandoned_mineshaft"};
        String[] midDungeons = {"simple_dungeon", "abandoned_mineshaft", "stronghold_corridor"};
        String[] netherDungeons = {"bastion_treasure", "bastion_other", "ruined_portal", "fortress"};
        String[] highTierDungeons = {"ancient_city", "stronghold_crossing", "desert_pyramid", "jungle_temple", "betterdungeons:chests/catacombs", "betterstrongholds:chests/treasure"};

        addWeaponSetLoot("STONE", 0.15f, earlyDungeons);
        addWeaponSetLoot("IRON", 0.08f, midDungeons);
        addWeaponSetLoot("SANGUINITE", 0.05f, midDungeons);
        addWeaponSetLoot("GOLD", 0.12f, netherDungeons);
        addWeaponSetLoot("DIAMOND", 0.03f, highTierDungeons);
    }

    private void addWeaponSetLoot(String material, float totalChance, String... tables) {
        String[] weaponTypes = {"KATANA", "CLAYMORE", "SCYTHE", "SPEAR", "SWORD", "MACE", "WAKIZASHI", "KNIFE"};
        float splitChance = totalChance / weaponTypes.length;

        for (String type : weaponTypes) {
            Item weapon = getItemByReflection(material + "_" + type);
            // If the weapon is found, it will be registered.
            if (weapon != Items.AIR) {
                addTieredLoot(material.toLowerCase() + "_" + type.toLowerCase() + "_loot", weapon, splitChance, tables);
            }
        }
    }

    private void addTieredLoot(String name, Item item, float chance, String... tables) {
        List<LootItemCondition.Builder> builders = new ArrayList<>();
        for (String table : tables) {
            // Correct logic for 1.20.1: handle both modded and vanilla strings
            if (table.contains(":")) {
                builders.add(LootTableIdCondition.builder(new ResourceLocation(table)));
            } else {
                builders.add(LootTableIdCondition.builder(new ResourceLocation("minecraft", "chests/" + table)));
                builders.add(LootTableIdCondition.builder(new ResourceLocation("betterdungeons", "chests/" + table)));
                builders.add(LootTableIdCondition.builder(new ResourceLocation("bettermineshafts", "chests/" + table)));
                builders.add(LootTableIdCondition.builder(new ResourceLocation("betterstrongholds", "chests/" + table)));
            }
        }

        add(name, new AddDamagedWeaponModifier(new LootItemCondition[]{
                AnyOfCondition.anyOf(builders.toArray(new LootItemCondition.Builder[0])).build(),
                LootItemRandomChanceCondition.randomChance(chance).build()
        }, item));
    }

    private Item getItemByReflection(String name) {
        // More aggressive reflection for DataGen environments
        Class<?>[] classes = {GWItems.class, GCItems.class};
        for (Class<?> clazz : classes) {
            try {
                Field field = clazz.getDeclaredField(name);
                field.setAccessible(true); // Forces access even if private/protected
                Object obj = field.get(null);
                if (obj instanceof RegistryObject<?> ro) {
                    return (Item) ro.get();
                }
            } catch (Exception ignored) {
                // Squelch and move to next class
            }
        }
        return Items.AIR;
    }
}