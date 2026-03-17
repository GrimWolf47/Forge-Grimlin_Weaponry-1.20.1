package grim_zarall.grimlin_weaponry.compat.epicfight;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;

public class PatchedRendererRegisterEvents {

    public static void registerRenderer(PatchedRenderersEvent.RegisterItemRenderer event) {
        // --- 1. Unique Weapons ---
        register(event, "umbral_katana");

        // --- 2. Tiered Sets (Katanas & Wakizashis) ---
        String[] materials = {"stone", "iron", "gold", "diamond", "netherite", "sanguinite", "void_acrite"};
        String[] types = {"katana", "wakizashi"};

        for (String material : materials) {
            for (String type : types) {
                register(event, material + "_" + type);
            }
        }
    }

    private static void register(PatchedRenderersEvent.RegisterItemRenderer event, String itemName) {
        ResourceLocation loc = ResourceLocation.tryParse(GW.MOD_ID + ":" + itemName);
        if (loc != null) {
            // Both Katanas and Wakizashis will now use your custom sheath renderer
            event.addItemRenderer(loc, RenderKatana::new);
        }
    }
}