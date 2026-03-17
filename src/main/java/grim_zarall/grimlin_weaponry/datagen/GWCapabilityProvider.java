package grim_zarall.grimlin_weaponry.datagen;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class GWCapabilityProvider implements DataProvider {
    private final PackOutput output;

    public GWCapabilityProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        // 1. Uniques (Manual entries for custom stats)
        futures.add(createWeapon(cache, "storm_cutlass",    "wom:nova",        4.6,  20.0, 3.0));
        futures.add(createWeapon(cache, "tempest_cutlass",  "wom:nova",        4.6,  20.0, 3.0));
        futures.add(createWeapon(cache, "umbral_katana",    "wom:satsujin",    4.6,  20.0, 3.0));
        futures.add(createWeapon(cache, "umbral_wakizashi", "epicfight:tachi", 3.2,  15.0, 2.0));
        futures.add(createWeapon(cache, "dawn_claymore",    "wom:solar",       4.9,  20.0, 3.0));
        futures.add(createWeapon(cache, "precursors_spear", "wom:agony",       4.75, 20.0, 3.0));
        futures.add(createWeapon(cache, "plague_mace",      "wom:torment",     1.3,  20.0, 4.0));
        futures.add(createWeapon(cache, "violet_dagger",    "epicfight:dagger", 2.9,  20.0, 0.0));

        // 2. Tiered Weapon Sets
        // Material Order Index: Stone (0), Iron (1), Sanguinite (2), Gold (3), Diamond (4), Netherite (5), Void Acrite (6)

        // --- Scythes, Spears & Halberds ---
        // Halberds use the spear moveset for better control/thrusting animations
        double[] impactBase = {1.9, 2.3, 2.3, 1.5, 2.6, 2.9, 3.4};
        double[] armorNegBase = {0.0, 0.0, 5.0, 0.0, 12.0, 22.0, 27.5};
        addWeaponSet(futures, cache, "scythe", "epicfight:spear", impactBase, armorNegBase, 3.0);
        addWeaponSet(futures, cache, "spear",  "epicfight:trident", impactBase, armorNegBase, 3.0);
        addWeaponSet(futures, cache, "halberd", "epicfight:spear", impactBase, armorNegBase, 3.0);

        // --- Claymores ---
        double[] clayImpact = {3.2, 3.6, 3.6, 2.8, 4.0, 4.4, 5.4};
        double[] clayNegation = {0.0, 0.0, 5.0, 0.0, 10.0, 20.0, 22.5};
        addWeaponSet(futures, cache, "claymore", "epicfight:greatsword", clayImpact, clayNegation, 4.0);

        // --- Swords & Katanas ---
        double[] swordImpact = {0.7, 0.9, 0.9, 0.5, 1.1, 2.9, 3.4};
        double[] swordNegation = {0.0, 0.0, 4.0, 0.0, 8.0, 16.0, 18.5};
        addWeaponSet(futures, cache, "sword",  "epicfight:sword", swordImpact, swordNegation, 1.0);
        addWeaponSet(futures, cache, "katana", "epicfight:uchigatana", swordImpact, swordNegation, 1.0);

        // --- Maces ---
        double[] maceImpact = {0.7, 0.9, 1.0, 0.5, 1.1, 2.9, 3.4};
        double[] maceNegation = {10.0, 10.0, 15.0, 10.0, 14.0, 28.0, 32.5};
        addWeaponSet(futures, cache, "mace", "epicfight:axe", maceImpact, maceNegation, 1.0);

        // --- Knives & Wakizashis ---
        addWeaponSet(futures, cache, "knife", "epicfight:dagger", new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0}, new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0}, 1.0);
        addWeaponSet(futures, cache, "wakizashi", "epicfight:dagger", new double[]{0.5, 0.7, 0.7, 0.3, 0.9, 1.2, 1.5}, new double[]{0.0, 0.0, 3.0, 0.0, 5.0, 10.0, 12.5}, 1.0);

        // --- Bows ---
        // Note: Epic Fight bows don't typically use Impact or Armor Negation in the same way, but we register them to enable the combat stance.
        addBowSet(futures, cache);

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void addWeaponSet(List<CompletableFuture<?>> futures, CachedOutput cache, String suffix, String type,
                              double[] impact, double[] negation, double strikes) {
        String[] materials = {"stone", "iron", "sanguinite", "gold", "diamond", "netherite", "void_acrite"};
        for (int i = 0; i < materials.length; i++) {
            futures.add(createWeapon(cache, materials[i] + "_" + suffix, type, impact[i], negation[i], strikes));
        }
    }

    private void addBowSet(List<CompletableFuture<?>> futures, CachedOutput cache) {
        String[] materials = {"iron", "sanguinite", "gold", "diamond", "netherite", "void_acrite"};
        for (String material : materials) {
            futures.add(createWeapon(cache, material + "_bow", "epicfight:bow", 0.0, 0.0, 1.0));
        }
    }

    private CompletableFuture<?> createWeapon(CachedOutput cache, String name, String type,
                                              double impact, double armorNegation, double maxStrikes) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);

        JsonObject attributes = new JsonObject();
        JsonObject common = new JsonObject();
        if (impact > 0) common.addProperty("impact", impact);
        if (armorNegation > 0) common.addProperty("armor_negation", armorNegation);
        common.addProperty("max_strikes", maxStrikes);

        attributes.add("common", common);
        json.add("attributes", attributes);

        Path path = output.getOutputFolder().resolve("data/grimlin_weaponry/capabilities/weapons/" + name + ".json");
        return DataProvider.saveStable(cache, json, path);
    }

    @Override
    public @NotNull String getName() { return "Epic Fight Weapon Capabilities"; }
}