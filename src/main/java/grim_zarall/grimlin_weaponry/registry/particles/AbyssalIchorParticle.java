package grim_zarall.grimlin_weaponry.registry.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.joml.Vector3f;

public class AbyssalIchorParticle extends TextureSheetParticle {

    protected AbyssalIchorParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);

        this.quadSize *= 0.8F;
        this.lifetime = (int)(20.0D / (Math.random() * 0.8D + 0.2D));

        // Abyssal Ichor color: Exact match to texture darkest/lightest pixels
        // Darkest: #04003d = RGB(4, 0, 61) - deep purple-blue
        // Lightest: #33068d = RGB(51, 6, 141) - bright purple-magenta
        this.rCol = 0.016F;  // Darkest red (4/255)
        this.gCol = 0.0F;     // Darkest green (0/255)  
        this.bCol = 0.239F;  // Darkest blue (61/255)

        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880; // Full brightness
    }

    @Override
    public void tick() {
        super.tick();

        // Fade out effect
        this.alpha -= 0.02F;

        // Gentle upward drift
        this.yd += 0.01D;

        // Slight horizontal spread
        this.xd *= 0.98D;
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
            AbyssalIchorParticle particle = new AbyssalIchorParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
