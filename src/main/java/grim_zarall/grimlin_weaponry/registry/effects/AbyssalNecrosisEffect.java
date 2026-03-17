package grim_zarall.grimlin_weaponry.registry.effects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;
import grim_zarall.grimlin_weaponry.registry.procedures.AbyssalNecrosis;
import org.jetbrains.annotations.NotNull;

public class AbyssalNecrosisEffect extends MobEffect {
    public AbyssalNecrosisEffect() {
        super(MobEffectCategory.HARMFUL, 0x330066);
    }

    @Override
    public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        // entity.level() is already a Level, so we just check isClientSide
        if (!entity.level().isClientSide()) {
            AbyssalNecrosis.execute(entity.level(), entity);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        // Ticks every 20 ticks (1s) at Level 1, 10 ticks at Level 2, etc.
        int k = 20 >> amplifier;
        if (k > 0) {
            return duration % k == 0;
        }
        return true; // Tick every tick if amplifier is extremely high
    }
}