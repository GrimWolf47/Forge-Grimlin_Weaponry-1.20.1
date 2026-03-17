package grim_zarall.grimlin_weaponry.registry.core.fluids;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.blocks.GCBlocks;
import grim_zarall.grimlin_weaponry.registry.core.fluids.types.GCFluidTypes;
import grim_zarall.grimlin_weaponry.registry.core.items.GCItems;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class GCFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, GW.MOD_ID);

    public static final RegistryObject<ForgeFlowingFluid.Source> SOURCE_ABYSSAL_ICHOR =
            FLUIDS.register("abyssal_ichor",
                    () -> new ForgeFlowingFluid.Source(makeProperties()));

    public static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_ABYSSAL_ICHOR =
            FLUIDS.register("flowing_abyssal_ichor",
                    () -> new ForgeFlowingFluid.Flowing(makeProperties()));

    private static ForgeFlowingFluid.Properties makeProperties() {
        return new ForgeFlowingFluid.Properties(
                GCFluidTypes.ABYSSAL_ICHOR_TYPE,
                SOURCE_ABYSSAL_ICHOR,
                FLOWING_ABYSSAL_ICHOR)
                .slopeFindDistance(3) // How many blocks it searches for a hole
                .levelDecreasePerBlock(1) // 1 = Water speed/distance, 2 = Lava speed
                .block(GCBlocks.ABYSSAL_ICHOR_BLOCK)
                .bucket(GCItems.ABYSSAL_ICHOR_BUCKET);
    }
}
