package grim_zarall.grimlin_weaponry.registry.core.api;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ForgeTags {
    public static final TagKey<Item> TOOLS_KNIVES = forgeItemTag("tools/knives");
    public static final TagKey<Item> RODS = forgeItemTag("rods/wooden");
    public static final TagKey<Item> LEATHER = forgeItemTag("leather");

    private static TagKey<Block> forgeBlockTag(String path) {
        ResourceLocation location = ResourceLocation.tryBuild("forge", path);
        assert location != null;
        return TagKey.create(Registries.BLOCK, location);
    }

    private static TagKey<Item> forgeItemTag(String path) {
        ResourceLocation location = ResourceLocation.tryBuild("forge", path);
        assert location != null;
        return TagKey.create(Registries.ITEM, location);
    }
}