package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.particles.GCParticles;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ParticleDescriptionProvider;

public class GWParticleDescriptionProvider extends ParticleDescriptionProvider {

    protected GWParticleDescriptionProvider(PackOutput output, ExistingFileHelper fileHelper) {
        super(output, fileHelper);
    }

    @Override
    protected void addDescriptions() {
        this.sprite(GCParticles.ABYSSAL_SPARK.get(),
                ResourceLocation.fromNamespaceAndPath(GW.MOD_ID, "abyssal_spark"));
    }
}