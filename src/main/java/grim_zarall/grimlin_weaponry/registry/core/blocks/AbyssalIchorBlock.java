package grim_zarall.grimlin_weaponry.registry.core.blocks;

import grim_zarall.grimlin_weaponry.registry.core.particles.GCParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class AbyssalIchorBlock extends LiquidBlock {
    public AbyssalIchorBlock(Supplier<? extends FlowingFluid> fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        // Natural ambient "popping" and Spark spawning
        if (random.nextInt(100) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.0D;
            double z = pos.getZ() + random.nextDouble();

            level.playLocalSound(x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS,
                    0.2F + random.nextFloat() * 0.2F, 0.75F + random.nextFloat() * 0.25F, false);

            level.addParticle(GCParticles.ABYSSAL_SPARK.get(), x, y, z,
                    (random.nextDouble() - 0.5D) * 0.2D,
                    random.nextDouble() * 0.3D + 0.2D,
                    (random.nextDouble() - 0.5D) * 0.2D);

            level.addParticle(ParticleTypes.MYCELIUM, x, y, z, 0.0D, 0.1D, 0.0D);
        }

        // Ambient bubbling sound (increased frequency slightly for better atmosphere)
        if (random.nextInt(180) == 0) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(),
                    SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS,
                    0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
        }
    }

    @Override
    public void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState oldState, boolean isMoving) {
        if (!this.checkForInteractions(level, pos)) {
            super.onPlace(state, level, pos, oldState, isMoving);
        }
    }

    @Override
    public void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Block neighborBlock, @NotNull BlockPos neighborPos, boolean isMoving) {
        if (!this.checkForInteractions(level, pos)) {
            super.neighborChanged(state, level, pos, neighborBlock, neighborPos, isMoving);
        }
    }

    /**
     * Checks all 6 directions for Water or Lava.
     * Returns true if an interaction occurred (block was transformed).
     */
    private boolean checkForInteractions(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);

            // Interaction with Water -> Crying Obsidian
            if (level.getFluidState(neighborPos).is(FluidTags.WATER)) {
                level.setBlockAndUpdate(pos, Blocks.CRYING_OBSIDIAN.defaultBlockState());
                this.fizz(level, pos);
                return true;
            }
            // Interaction with Lava -> Regular Obsidian
            else if (level.getFluidState(neighborPos).is(FluidTags.LAVA)) {
                level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
                this.fizz(level, pos);
                return true;
            }
        }
        return false;
    }

    private void fizz(Level level, BlockPos pos) {
        // Play extinguish sound
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.0F + level.random.nextFloat() * 0.4F);

        // Server-side particle burst
        if (level instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 15; i++) { // Increased particle count for better visual impact
                double px = pos.getX() + level.random.nextDouble();
                double py = pos.getY() + 1.2D;
                double pz = pos.getZ() + level.random.nextDouble();

                serverLevel.sendParticles(GCParticles.ABYSSAL_SPARK.get(),
                        px, py, pz, 1,
                        (level.random.nextDouble() - 0.5D) * 0.3D,
                        0.3D + level.random.nextDouble() * 0.3D,
                        (level.random.nextDouble() - 0.5D) * 0.3D,
                        0.1D);

                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        px, py, pz, 1, 0.0D, 0.1D, 0.0D, 0.02D);
            }
        }
    }
}
