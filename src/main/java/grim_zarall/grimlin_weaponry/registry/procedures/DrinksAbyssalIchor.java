package grim_zarall.grimlin_weaponry.registry.procedures;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.registries.Registries;

import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;

public class DrinksAbyssalIchor {
    public static void execute(LevelAccessor world, Entity entity) {
        if (entity == null)
            return;
        double R1;
        double R2;
        if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
            _entity.addEffect(new MobEffectInstance(GWEffects.ABYSSAL_NECROSIS.get(), 460, 1, false, true));
        R1 = Math.random();
        R2 = Math.random();
        if (R1 > 0.8) {
            entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(0.25, 0.05, 0.25));
            if (R2 > 0.4) {
                entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)), 2);
            }
        }
    }
}
