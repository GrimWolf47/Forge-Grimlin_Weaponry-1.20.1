package grim_zarall.grimlin_weaponry.registry.effects;


import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SolarEmbraceEffect extends MobEffect {
    public SolarEmbraceEffect() {
        super(MobEffectCategory.HARMFUL, 0xFFD700);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // Only deal damage if it is daytime in the entity's dimension
        if (entity.level().isDay()) {
            entity.hurt(entity.level().damageSources().onFire(), 2.0F);
            // Keep the visual fire active during the day
            entity.setRemainingFireTicks(40);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        // Tick every 20 ticks (1 second)
        return duration % 20 == 0;
    }
}