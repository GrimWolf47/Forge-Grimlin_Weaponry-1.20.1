package grim_zarall.grimlin_weaponry.registry.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AbyssalSparkParticle extends TextureSheetParticle {

    protected AbyssalSparkParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);

        this.quadSize *= 1.5F;
        this.lifetime = (int)(16.0D / (Math.random() * 0.8D + 0.2D));
        this.gravity = 1.0F;

        // Keep at 1.0 since you are using a custom texture
        this.rCol = 1.0F;
        this.gCol = 1.0F;
        this.bCol = 1.0F;

        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public int getLightColor(float partialTick) {
        // Full bright constant (matches lava sparks)
        return 15728880;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.age % 2 == 0 && !this.removed) {
            // Changed to MYCELIUM for the purple-smoke effect
            this.level.addParticle(ParticleTypes.SMOKE,
                    this.x, this.y, this.z,
                    0.0D, 0.01D, 0.0D);
        }

        // Friction for all axes makes the arc look more natural
        this.xd *= 0.98D;
        this.yd *= 0.98D;
        this.zd *= 0.98D;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Nullable
        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            AbyssalSparkParticle particle = new AbyssalSparkParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}