package grim_zarall.grimlin_weaponry.registry.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.phys.Vec3;

public class TemporalStasisEffect extends MobEffect {
    public TemporalStasisEffect() {
        // A light blue/cyan color to represent time/crystals
        super(MobEffectCategory.HARMFUL, 0x42f5e9);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // Physically freeze the entity's position to simulate time stopping
        entity.setDeltaMovement(Vec3.ZERO);
        entity.hurtMarked = true;

        // Prevent rotation/looking around if it's a mob
        entity.yHeadRot = entity.yHeadRotO;
        entity.yBodyRot = entity.yBodyRotO;
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        // Run every tick to keep them frozen
        return true;
    }
}