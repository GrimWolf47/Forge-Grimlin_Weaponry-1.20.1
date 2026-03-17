package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.events.GWEventHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class GWDamageTypeTagProvider extends DamageTypeTagsProvider {

    public GWDamageTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, GW.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {

        // --- Abyssal Concoction Tags ---
        this.tag(DamageTypeTags.BYPASSES_ARMOR).addOptional(GWDamageTypeProvider.ABYSSAL_TYPE.location());
        this.tag(DamageTypeTags.AVOIDS_GUARDIAN_THORNS).addOptional(GWDamageTypeProvider.ABYSSAL_TYPE.location());

        // --- Dash Rejection Tags ---
        // Changed to addOptional to prevent "Missing Reference" error during runData
        this.tag(DamageTypeTags.BYPASSES_ARMOR).addOptional(GWEventHandler.DASH_REJECTION_TYPE.location());
        this.tag(DamageTypeTags.BYPASSES_ENCHANTMENTS).addOptional(GWEventHandler.DASH_REJECTION_TYPE.location());
        this.tag(DamageTypeTags.BYPASSES_RESISTANCE).addOptional(GWEventHandler.DASH_REJECTION_TYPE.location());
        this.tag(DamageTypeTags.BYPASSES_INVULNERABILITY).addOptional(GWEventHandler.DASH_REJECTION_TYPE.location());

        // --- SOLAR FIRE TAGS ---
        // Changed to addOptional so the validator doesn't crash before the DamageType is registered
        this.tag(DamageTypeTags.BYPASSES_ARMOR).addOptional(GWEventHandler.SOLAR_FIRE.location());
        this.tag(DamageTypeTags.BYPASSES_ENCHANTMENTS).addOptional(GWEventHandler.SOLAR_FIRE.location());
        this.tag(DamageTypeTags.BYPASSES_RESISTANCE).addOptional(GWEventHandler.SOLAR_FIRE.location());
    }
}