package grim_zarall.grimlin_weaponry.registry.core.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction; // Correct package for 1.20.1
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class AbyssalCauldronBlock extends AbstractCauldronBlock {

    public AbyssalCauldronBlock(BlockBehaviour.Properties properties, Map<Item, CauldronInteraction> interactions) {
        super(properties, interactions);
    }

    @Override
    public boolean isFull(@NotNull BlockState state) {
        return true;
    }

    @Override
    public void entityInside(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity) {
        // Check if the entity is actually in the fluid (more reliable detection)
        if (entity instanceof LivingEntity livingEntity) {
            if (this.isEntityInsideContent(state, pos, entity) || 
                (entity.getBoundingBox().minY < pos.getY() + 0.875 && entity.isInFluidType())) {
                
                // Give 10 seconds (200 ticks) of Abyssal Necrosis - increased duration
                livingEntity.addEffect(new MobEffectInstance(GWEffects.ABYSSAL_NECROSIS.get(), 200, 0, false, false, true));

                // Slow them down (Lava-like drag)
                entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5D, 0.8D, 0.5D));
            }
        }
    }

    @Override
    protected boolean canReceiveStalactiteDrip(net.minecraft.world.level.material.@NotNull Fluid fluid) {
        // Allow Dripstone to fill cauldron with Abyssal Ichor, but prevent stalactite formation
        return !fluid.equals(net.minecraft.world.level.material.Fluids.WATER) && !fluid.equals(net.minecraft.world.level.material.Fluids.LAVA);
    }

    @Override
    public int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        return 3; // Redstone comparator output
    }
}
