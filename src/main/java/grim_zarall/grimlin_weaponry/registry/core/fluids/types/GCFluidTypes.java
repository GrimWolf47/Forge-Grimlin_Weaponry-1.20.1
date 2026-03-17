package grim_zarall.grimlin_weaponry.registry.core.fluids.types;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.function.Consumer;

public class GCFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, GW.MOD_ID);

    public static final RegistryObject<FluidType> ABYSSAL_ICHOR_TYPE = FLUID_TYPES.register("abyssal_ichor",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid.grimlin_weaponry.abyssal_ichor")
                    .canPushEntity(true)
                    .canSwim(false)
                    .canDrown(true)
                    .density(1500)
                    .viscosity(6000)
                    .temperature(1300)
                    .lightLevel(5)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                    .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)) {

                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        private static final ResourceLocation STILL = new ResourceLocation(GW.MOD_ID, "block/abyssal_ichor_still");
                        private static final ResourceLocation FLOW = new ResourceLocation(GW.MOD_ID, "block/abyssal_ichor_flow");

                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL;
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return FLOW;
                        }

                        @Override
                        public @NotNull Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                                                int renderDistance, float darkness, Vector3f currentRGB) {
                            // Translated from Hex #06003e (RGB: 6, 0, 62)
                            return new Vector3f(0.023F, 0.0F, 0.243F);
                        }

                        @Override
                        public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance,
                                                    float partialTick, float nearDistance, float farDistance, FogShape shape) {
                            // Mimics Lava density: Extremely thick visibility
                            RenderSystem.setShaderFogStart(0.25F);
                            RenderSystem.setShaderFogEnd(1.0F);
                        }
                    });
                }
            });

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
    }
}
