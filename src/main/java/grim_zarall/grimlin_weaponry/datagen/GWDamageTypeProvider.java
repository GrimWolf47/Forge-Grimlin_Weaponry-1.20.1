package grim_zarall.grimlin_weaponry.datagen;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.events.DawnBreakerHandler;
import grim_zarall.grimlin_weaponry.events.GWEventHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class GWDamageTypeProvider {

    // ResourceKeys define the LOCATION of the damage type in the registry
    public static final ResourceKey<DamageType> ABYSSAL_TYPE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(GW.MOD_ID, "abyssal_ichor"));

    public static void bootstrap(BootstapContext<DamageType> context) {

        // Dash Rejection: For when players fail a mobility move
        context.register(GWEventHandler.DASH_REJECTION_TYPE,
                new DamageType("dash_rejection", DamageScaling.ALWAYS, 0.1F));

        // Abyssal Ichor: Void-based damage that ignores some resistances
        context.register(ABYSSAL_TYPE,
                new DamageType("abyssal_ichor", DamageScaling.ALWAYS, 0.2F));

        // Solar Fire: High-intensity heat damage
        context.register(DawnBreakerHandler.SOLAR_FIRE,
                new DamageType("solar_fire", DamageScaling.ALWAYS, 0.1F, DamageEffects.BURNING));
    }

    // ==========================================
    //            SOURCE HELPERS
    // ==========================================

    /**
     * Creates a DamageSource for Abyssal Ichor.
     * Use this in your onHurt events for Void Acrite weapons!
     */
    public static DamageSource abyssalSource(Level level, @Nullable Entity attacker) {
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(ABYSSAL_TYPE),
                attacker);
    }

    /**
     * Creates a DamageSource for Solar Fire.
     * This will trigger the "BURNING" effects defined in bootstrap.
     */
    public static DamageSource solarSource(Level level, @Nullable Entity attacker) {
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DawnBreakerHandler.SOLAR_FIRE),
                attacker);
    }
}