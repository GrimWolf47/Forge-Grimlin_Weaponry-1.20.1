package grim_zarall.grimlin_weaponry.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class GWMetadataProvider implements DataProvider {
    private final PackOutput output;

    public GWMetadataProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        // Path for Still Metadata
        CompletableFuture<?> stillFile = DataProvider.saveStable(cache, createStillMetadata(),
                output.getOutputFolder().resolve("assets/grimlin_weaponry/textures/block/abyssal_ichor_still.png.mcmeta"));

        // Path for Flow Metadata
        CompletableFuture<?> flowFile = DataProvider.saveStable(cache, createFlowMetadata(),
                output.getOutputFolder().resolve("assets/grimlin_weaponry/textures/block/abyssal_ichor_flow.png.mcmeta"));

        return CompletableFuture.allOf(stillFile, flowFile);
    }

    private JsonObject createStillMetadata() {
        JsonObject root = new JsonObject();
        JsonObject animation = new JsonObject();

        animation.addProperty("interpolate", true);
        animation.addProperty("frametime", 2);

        JsonArray frames = new JsonArray();
        for (int i = 0; i <= 19; i++) {
            frames.add(i);
        }
        for (int i = 18; i >= 1; i--) {
            frames.add(i);
        }

        animation.add("frames", frames);
        root.add("animation", animation);
        return root;
    }

    private JsonObject createFlowMetadata() {
        JsonObject root = new JsonObject();
        JsonObject animation = new JsonObject();

        animation.addProperty("frametime", 3);

        root.add("animation", animation);
        return root;
    }

    @Override
    public @NotNull String getName() {
        return "Grimlin Weaponry Animation Metadata";
    }
}