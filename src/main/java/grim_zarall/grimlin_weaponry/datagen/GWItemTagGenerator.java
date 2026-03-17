package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.api.ForgeTags;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class GWItemTagGenerator extends ItemTagsProvider {

    public GWItemTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                              CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper helper) {
        super(output, lookup, blockTags, GW.MOD_ID, helper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider pProvider) {
        // --- 1. MATERIALS & INGOTS ---
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/sanguinite"))).add(GCItems.SANGUINITE_INGOT.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/void_acrite"))).add(GCItems.VOID_ACRITE_INGOT.get());

        // --- 2. KNIVES (Forge Tag) ---
        bulkAdd(ForgeTags.TOOLS_KNIVES, "KNIFE");

        // --- 3. BULK WEAPON REGISTRATION ---
        registerTieredGroup(ItemTags.SWORDS, "swords", "katanas",   "KATANA");
        registerTieredGroup(ItemTags.SWORDS, "swords", "wakizashis","WAKIZASHI");
        registerTieredGroup(ItemTags.SWORDS, "swords", "scythes",   "SCYTHE");
        registerTieredGroup(ItemTags.SWORDS, "swords", "spears",    "SPEAR");
        registerTieredGroup(ItemTags.SWORDS, "swords", "claymores", "CLAYMORE");
        registerTieredGroup(ItemTags.SWORDS, "swords", null,        "SWORD");

        // Halberds: Count as Axes for shield disabling mods and Polearms for reach mods
        registerTieredGroup(ItemTags.AXES,   "axes",   "halberds",  "HALBERD");
        registerTieredGroup(ItemTags.AXES,   "axes",   "maces",     "MACE");

        // --- 4. PIGLIN INTERACTIONS (The "Distraction" Tags) ---
        tag(ItemTags.PIGLIN_LOVED).add(
                GWItems.GOLD_CLAYMORE.get(),
                GWItems.GOLD_SCYTHE.get(),
                GWItems.GOLD_SPEAR.get(),
                GWItems.GOLD_HALBERD.get(), // HALBERD ADDED
                GWItems.GOLD_MACE.get(),
                GWItems.GOLD_SWORD.get(),
                GWItems.GOLD_KATANA.get(),
                GWItems.GOLD_WAKIZASHI.get(),
                GWItems.GOLD_BOW.get()
        );
    }

    private void registerTieredGroup(TagKey<Item> vanilla, String forgeCategory, @Nullable String subTag, String suffix) {
        TagKey<Item> forgeMain = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "tools/" + forgeCategory));
        TagKey<Item> forgeSub = subTag != null ? ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "tools/" + subTag)) : null;

        String[] materials = {"STONE", "IRON", "SANGUINITE", "GOLD", "DIAMOND", "NETHERITE", "VOID_ACRITE"};

        for (String mat : materials) {
            Item item = getItemByReflection(mat + "_" + suffix);
            if (item != Items.AIR) {
                tag(vanilla).add(item);
                tag(forgeMain).add(item);
                if (forgeSub != null) tag(forgeSub).add(item);

                // Extra polearm classification for Halberds specifically
                if (suffix.equals("HALBERD")) {
                    tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "tools/polearms"))).add(item);
                }
            }
        }
    }

    private void bulkAdd(TagKey<Item> tag, String suffix) {
        String[] materials = {"STONE", "IRON", "SANGUINITE", "GOLD", "DIAMOND", "NETHERITE", "VOID_ACRITE"};
        for (String mat : materials) {
            Item item = getItemByReflection(mat + "_" + suffix);
            if (item != Items.AIR) tag(tag).add(item);
        }
    }

    private Item getItemByReflection(String name) {
        try {
            for (Class<?> clazz : new Class<?>[]{GWItems.class, GCItems.class}) {
                try {
                    java.lang.reflect.Field field = clazz.getField(name);
                    Object obj = field.get(null);
                    if (obj instanceof RegistryObject<?> ro) return (Item) ro.get();
                } catch (NoSuchFieldException ignored) {}
            }
        } catch (Exception e) {
            // Quiet fail
        }
        return Items.AIR;
    }
}