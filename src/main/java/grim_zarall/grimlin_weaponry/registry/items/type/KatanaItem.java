package grim_zarall.grimlin_weaponry.registry.items.type;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class KatanaItem extends SwordItem {

    // NBT Keys for tracking the combo
    private static final String CUT_COUNT_TAG = "gw_katana_cuts";
    private static final String LAST_HIT_TAG = "gw_katana_last_hit";

    public KatanaItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        Level level = attacker.level();

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {

            // ==========================================
            // MECHANIC 1: FLUIDITY (Speed Combo)
            // ==========================================
            MobEffectInstance currentSpeed = attacker.getEffect(MobEffects.MOVEMENT_SPEED);

            if (currentSpeed == null) {
                // First hit: Grant Speed I for 2.5 seconds (50 ticks)
                attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 0, false, false, true));
            } else {
                // Consecutive hits: Upgrade to Speed II (Amplifier 1) for 2.5 seconds
                attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 50, 1, false, false, true));
            }

            // ==========================================
            // MECHANIC 2: HEMORRHAGE (The Thousand Cuts)
            // ==========================================
            CompoundTag targetData = target.getPersistentData();
            long currentTime = level.getGameTime();

            // Check if it's been more than 3 seconds (60 ticks) since the last hit. If so, reset the combo.
            if (targetData.contains(LAST_HIT_TAG) && (currentTime - targetData.getLong(LAST_HIT_TAG)) > 60) {
                targetData.putInt(CUT_COUNT_TAG, 0);
            }

            // Increment the cut count
            int currentCuts = targetData.getInt(CUT_COUNT_TAG) + 1;
            targetData.putLong(LAST_HIT_TAG, currentTime);

            if (currentCuts >= 4) {
                // THE BURST: 4th hit triggers the Hemorrhage!

                // Reset the combo counter
                targetData.putInt(CUT_COUNT_TAG, 0);

                // Calculate massive burst damage (100% of base weapon damage as armor-piercing magic)
                float burstDamage = this.getDamage();
                DamageSource bleedSource = attacker.damageSources().magic();

                // --- THE MAGIC FIX ---
                // This clears the target's invincibility frames from the initial sword swing
                // so the Hemorrhage burst damage instantly connects!
                target.invulnerableTime = 0;

                target.hurt(bleedSource, burstDamage);

                // Visceral Audio & Visual Feedback
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.2f, 0.8f);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1.0f, 0.5f);

                serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 15, 0.3, 0.3, 0.3, 0.2);
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 2, 0.1, 0.1, 0.1, 0.0);
            } else {
                // Normal hit: Just save the incremented cut count and maybe play a tiny sound
                targetData.putInt(CUT_COUNT_TAG, currentCuts);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.5f, 1.5f);
            }
        }

        return super.hurtEnemy(stack, target, attacker);
    }
}