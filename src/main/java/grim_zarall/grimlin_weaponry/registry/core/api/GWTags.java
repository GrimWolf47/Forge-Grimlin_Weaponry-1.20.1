package grim_zarall.grimlin_weaponry.registry.core.api;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class GWTags {
    public static class Blocks {
        public static final TagKey<Block> NEEDS_VOID_TOOL = tag();

        private static TagKey<Block> tag() {
            // Use Registries.BLOCK and ResourceLocation.fromNamespaceAndPath
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(GW.MOD_ID, "needs_void_tool"));
        }
    }

}