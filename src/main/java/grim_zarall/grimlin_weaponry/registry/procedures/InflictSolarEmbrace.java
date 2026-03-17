package grim_zarall.grimlin_weaponry.registry.procedures;

import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
public class InflictSolarEmbrace {
    public static void execute(Entity entity) {
        if (entity == null)
            return;
        if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
            _entity.addEffect(new MobEffectInstance(GWEffects.SOLAR_EMBRACE.get(), 480, 1));
    }
}

