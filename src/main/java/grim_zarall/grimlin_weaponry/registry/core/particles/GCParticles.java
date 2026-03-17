package grim_zarall.grimlin_weaponry.registry.core.particles;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class GCParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, GW.MOD_ID);

    public static final RegistryObject<SimpleParticleType> ABYSSAL_SPARK =
            PARTICLES.register("abyssal_spark", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> ABYSSAL_ICHOR_PARTICLE =
            PARTICLES.register("abyssal_ichor_particle", () -> new SimpleParticleType(false));

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}
