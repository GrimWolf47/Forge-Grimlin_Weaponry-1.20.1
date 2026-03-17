package grim_zarall.grimlin_weaponry.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class GWItemSkinProvider implements DataProvider {
    private final PackOutput output;

    public GWItemSkinProvider(PackOutput output) {
        this.output = output;
    }

    private record TierColor(int r, int g, int b) {}
    private record WeaponProfile(int lifetime, int interpolations, double[] beginPos, double[] endPos) {}

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        String defaultTrail = "epicfight:textures/particle/swing_trail.png";

        // ==========================================
        // 1. UNIQUE WEAPONS
        // ==========================================
        futures.add(createSkin(cache, "storm_cutlass",    null, null, 0, 6, 172, 8, 16, new double[]{0.0, 0.0, -0.15}, new double[]{0.0, 0.2, -1.6}, "wom:textures/particle/moonless/weapon_trail/basic.png"));
        futures.add(createSkin(cache, "tempest_cutlass",  null, null, 0, 156, 225, 8, 16, new double[]{0.0, 0.0, -0.15}, new double[]{0.0, 0.2, -1.6}, "wom:textures/particle/moonless/weapon_trail/basic.png"));
        futures.add(createSkin(cache, "umbral_katana",    "grimlin_weaponry:umbral_katana", null, 146, 13, 13, 6, 24, new double[]{0.0, 0.0, -0.15}, new double[]{0.0, 0.2, -1.6}, "wom:textures/particle/satsujin/weapon_trail/basic.png"));
        futures.add(createSkin(cache, "dawn_claymore",    null, null, 119, 9, 9, 6, 12, new double[]{0.0, 0.0, -0.4}, new double[]{0.0, 0.0, -2.6}, "wom:textures/particle/solar/weapon_trail/basic.png"));
        futures.add(createSkin(cache, "precursors_spear", null, null, 25, 25, 225, 4, 36, new double[]{0.0, -0.1, -1.2}, new double[]{0.0, -0.1, -2.2}, "wom:textures/particle/agony/weapon_trail/basic.png"));
        futures.add(createSkin(cache, "plague_mace",      null, null, 0, 50, 13, 6, 24, new double[]{0.0, 0.0, -0.4}, new double[]{0.0, 0.0, -2.6}, "wom:textures/particle/torment/weapon_trail/basic.png"));

        // ==========================================
        // 2. GRIMLIN WEAPONRY (TIERED BULK GENERATION)
        // ==========================================

        Map<String, TierColor> tiers = Map.of(
                "stone",       new TierColor(99, 97, 95),
                "iron",        new TierColor(216, 216, 216),
                "sanguinite",  new TierColor(200, 87, 93),
                "gold",        new TierColor(253, 255, 118),
                "diamond",     new TierColor(51, 235, 203),
                "netherite",   new TierColor(73, 41, 64),
                "void_acrite", new TierColor(15, 15, 15)
        );

        // Updated weaponTypes map with Halberd
        Map<String, WeaponProfile> weaponTypes = Map.of(
                "claymore",  new WeaponProfile(6, 4, new double[]{0.0, 0.0, -0.2}, new double[]{0.0, -0.24, -2.1}),
                "spear",     new WeaponProfile(6, 4, new double[]{0.0, 0.0, -0.8}, new double[]{0.0, -0.05, -2.2}),
                "halberd",   new WeaponProfile(6, 4, new double[]{0.0, 0.0, -0.5}, new double[]{0.0, -0.05, -2.3}), // HALBERD ADDED
                "sword",     new WeaponProfile(4, 4, new double[]{0.0, 0.0, -0.2}, new double[]{0.0, 0.2, -1.5}),
                "katana",    new WeaponProfile(4, 4, new double[]{0.0, 0.0, -0.15}, new double[]{0.0, 0.2, -1.6}),
                "mace",      new WeaponProfile(4, 5, new double[]{0.0, -0.15, -0.35}, new double[]{0.0, -0.15, -0.7}),
                "knife",     new WeaponProfile(3, 3, new double[]{0.0, 0.0, -0.2}, new double[]{0.0, 0.1, -0.7}),
                "wakizashi", new WeaponProfile(4, 4, new double[]{0.0, 0.0, -0.2}, new double[]{0.0, 0.2, -1.5})
        );

        for (Map.Entry<String, WeaponProfile> weapon : weaponTypes.entrySet()) {
            for (Map.Entry<String, TierColor> tier : tiers.entrySet()) {
                String type = weapon.getKey();
                String weaponName = tier.getKey() + "_" + type;
                WeaponProfile p = weapon.getValue();
                TierColor c = tier.getValue();

                String rendererName = null;
                if (type.equals("katana")) {
                    rendererName = "grimlin_weaponry:" + weaponName;
                }

                futures.add(createSkin(cache, weaponName, rendererName, null,
                        c.r(), c.g(), c.b(), p.lifetime(), p.interpolations(),
                        p.beginPos(), p.endPos(), defaultTrail));
            }
        }

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private CompletableFuture<?> createSkin(CachedOutput cache, String name, String renderer, String sheath,
                                            int r, int g, int b, int lifetime, int interpolations,
                                            double[] beginPos, double[] endPos, String texture) {
        JsonObject json = new JsonObject();

        if (renderer != null) json.addProperty("renderer", renderer);
        if (sheath != null) json.addProperty("lefthand_model", sheath);

        JsonObject trail = new JsonObject();
        trail.add("color", createJsonArray(r, g, b));
        trail.add("begin_pos", createJsonArray(beginPos[0], beginPos[1], beginPos[2]));
        trail.add("end_pos", createJsonArray(endPos[0], endPos[1], endPos[2]));
        trail.addProperty("lifetime", lifetime);
        trail.addProperty("interpolations", interpolations);
        trail.addProperty("texture_path", texture);
        trail.addProperty("particle_type", "epicfight:swing_trail");

        json.add("trail", trail);

        Path path = output.getOutputFolder().resolve("assets/grimlin_weaponry/item_skins/" + name + ".json");
        return DataProvider.saveStable(cache, json, path);
    }

    private JsonArray createJsonArray(Number... values) {
        JsonArray array = new JsonArray();
        for (Number value : values) {
            array.add(value);
        }
        return array;
    }

    @Override
    public @NotNull String getName() { return "Epic Fight Item Skins"; }
}