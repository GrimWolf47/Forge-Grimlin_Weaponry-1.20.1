package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
// <-- Added Import
import grim_zarall.grimlin_weaponry.registry.core.particles.GCParticles;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import grim_zarall.grimlin_weaponry.registry.particles.AbyssalSparkParticle;
import grim_zarall.grimlin_weaponry.registry.procedures.UmbralStep;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties; // <-- Added Import
import net.minecraft.resources.ResourceLocation; // <-- Added Import
import net.minecraft.world.item.Item; // <-- Added Import
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class GWClientEvents {

    @Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                // Existing fluid renders
                ItemBlockRenderTypes.setRenderLayer(GCFluids.SOURCE_ABYSSAL_ICHOR.get(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(GCFluids.FLOWING_ABYSSAL_ICHOR.get(), RenderType.translucent());

                // --- NEW: Register Bow Pulling Animations ---
                registerBowProperties(GWItems.IRON_BOW.get());
                registerBowProperties(GWItems.SANGUINITE_BOW.get());
                registerBowProperties(GWItems.GOLD_BOW.get());
                registerBowProperties(GWItems.DIAMOND_BOW.get());
                registerBowProperties(GWItems.NETHERITE_BOW.get());
                registerBowProperties(GWItems.VOID_ACRITE_BOW.get());
            });
        }

        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(GCParticles.ABYSSAL_SPARK.get(), AbyssalSparkParticle.Provider::new);
        }

        /**
         * Helper method to attach the pulling properties to our custom bows.
         * Must be called inside FMLClientSetupEvent.enqueueWork()
         */
        private static void registerBowProperties(Item bow) {
            ItemProperties.register(bow, new ResourceLocation("pull"), (stack, level, entity, seed) -> {
                if (entity == null) {
                    return 0.0F;
                } else {
                    return entity.getUseItem() != stack ? 0.0F : (float)(stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                }
            });

            ItemProperties.register(bow, new ResourceLocation("pulling"), (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        }
    }

    @Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ForgeBusEvents {
        @SubscribeEvent
        public static void onRenderHand(RenderHandEvent event) {
            var player = Minecraft.getInstance().player;
            if (player != null && UmbralStep.clientVisuals.contains(player.getUUID())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
            var player = event.getEntity();
            if (UmbralStep.clientVisuals.contains(player.getUUID())) {
                event.setCanceled(true);
            }
        }
    }
}