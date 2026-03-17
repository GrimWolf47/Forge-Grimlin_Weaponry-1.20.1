package grim_zarall.grimlin_weaponry.registry.procedures;

import grim_zarall.grimlin_weaponry.datagen.GWDamageTypeProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;

public class AbyssalNecrosis {
    public static void execute(Level level, Entity entity) {
        if (entity instanceof LivingEntity living && !level.isClientSide()) {

            // 1. Apply the Weakness debuff
            // Amplifier 2 = -8 attack damage. Duration 40 = 2 seconds (refreshes every tick)
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 2, false, false));

            // 2. Deal custom Abyssal Damage
            // This uses the source helper we made in the GWDamageTypeProvider
            // 1.0f = half a heart of "True Damage" (ignores armor via tags)
            living.hurt(GWDamageTypeProvider.abyssalSource(level, null), 1.0f);
        }
    }
}