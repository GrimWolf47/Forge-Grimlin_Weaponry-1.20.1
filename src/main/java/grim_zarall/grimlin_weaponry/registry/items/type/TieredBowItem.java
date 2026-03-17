package grim_zarall.grimlin_weaponry.registry.items.type;

import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class TieredBowItem extends BowItem {
    private final Tier tier;
    private final float arrowDamageModifier;
    private final float arrowSpeedModifier;

    public TieredBowItem(Tier tier, float arrowDamageModifier, float arrowSpeedModifier, Properties properties) {
        super(properties.defaultDurability(getBowDurability(tier)));
        this.tier = tier;
        this.arrowDamageModifier = arrowDamageModifier;
        this.arrowSpeedModifier = arrowSpeedModifier;
    }

    @Override
    public @NotNull AbstractArrow customArrow(AbstractArrow arrow) {
        arrow.setBaseDamage(arrow.getBaseDamage() + this.arrowDamageModifier);

        if (this.tier != null && this.tier.getLevel() >= 3 && this.tier != GWTiers.SANGUINITE) {
            arrow.setPierceLevel((byte) 1);
        }

        return arrow;
    }

    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        super.releaseUsing(stack, level, entity, timeLeft);

        // --- Void Acrite (Tier 7) Void Stealth ---
        // RNG ONLY happens on the Server now to prevent desync!
        if (!level.isClientSide() && this.tier == GWTiers.VOID_ACRITE) {

            if (level.getRandom().nextFloat() < 0.15f) {
                // Vanilla syncs this effect to the Client automatically
                entity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false));

                // We still apply the NBT tag for the smoke particle trail in VoidAcriteEvents
                entity.getPersistentData().putInt("gw_void_stealth", 60);

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                            entity.getX(), entity.getY() + 1.0, entity.getZ(),
                            12, 0.2, 0.4, 0.2, 0.02);

                    serverLevel.sendParticles(ParticleTypes.WITCH,
                            entity.getX(), entity.getY() + 1.0, entity.getZ(),
                            8, 0.3, 0.5, 0.3, 0.01);

                    level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                            SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 0.5f);
                }
            }
        }
    }

    private static int getBowDurability(Tier tier) {
        if (tier == null) return 384;

        if (tier == GWTiers.SANGUINITE) return 250;
        if (tier == GWTiers.VOID_ACRITE) return 800;

        return switch (tier.getLevel()) {
            case 0 -> 59;
            case 1 -> 131;
            case 2 -> 250;
            case 3 -> 1561;
            case 4 -> 2031;
            default -> tier.getUses();
        };
    }

    public Tier getTier() {
        return this.tier;
    }
}