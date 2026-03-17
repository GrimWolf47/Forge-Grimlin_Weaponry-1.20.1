package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GW.MOD_ID)
public class GWFluidTickHandler {

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            event.getServer().getAllLevels().forEach(level -> {
                level.getEntities().getAll().forEach(entity -> {
                    if (entity instanceof LivingEntity livingEntity) {
                        if (livingEntity.isInFluidType(GCFluids.SOURCE_ABYSSAL_ICHOR.get().getFluidType())) {
                            livingEntity.addEffect(new MobEffectInstance(GWEffects.ABYSSAL_NECROSIS.get(), 40, 0, false, false, true));
                        } else {
                            MobEffectInstance activeEffect = livingEntity.getEffect(GWEffects.ABYSSAL_NECROSIS.get());
                            if (activeEffect != null && activeEffect.getDuration() <= 40) {
                                livingEntity.removeEffect(GWEffects.ABYSSAL_NECROSIS.get());
                            }
                        }
                    }
                });
            });
        }
    }
}
