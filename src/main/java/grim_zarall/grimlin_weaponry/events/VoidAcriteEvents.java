package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.items.type.TieredBowItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Random;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class VoidAcriteEvents {

    private static final Random RANDOM = new Random();

    // ============================================================================================
    // BOW SUPPORT: STAMPING THE ARROW
    // ============================================================================================

    @SubscribeEvent
    public static void onArrowSpawn(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof Player player) {
            ItemStack bow = player.getUseItem();

            if (bow.getItem() instanceof TieredBowItem tieredBow) {
                if (tieredBow.getTier() == GWTiers.VOID_ACRITE) {
                    // Stamping the arrow as a Void projectile
                    arrow.getPersistentData().putBoolean("gw_is_void", true);
                }
            }
        }
    }

    // ============================================================================================
    // ON HIT: VOID ABILITIES (Melee + Ranged)
    // ============================================================================================

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        LivingEntity attacker = null;
        boolean isVoidHit = false;

        // --- 1. Identify the Source ---
        if (event.getSource().getEntity() instanceof LivingEntity source) {
            attacker = source;

            // Check Melee
            if (attacker.getMainHandItem().getItem() instanceof TieredItem tieredItem && tieredItem.getTier() == GWTiers.VOID_ACRITE) {
                isVoidHit = true;
            }
            // Check Ranged
            else if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
                if (arrow.getPersistentData().getBoolean("gw_is_void")) {
                    isVoidHit = true;
                }
            }
        }

        if (isVoidHit && attacker != null) {
            float damage = event.getAmount();
            boolean abilityTriggered = false;

            // --- 2. ABYSSAL EXECUTION ---
            if (target.getHealth() <= target.getMaxHealth() * 0.20f) {
                if (target.hasEffect(MobEffects.DARKNESS) || target.hasEffect(MobEffects.WEAKNESS)) {
                    event.setAmount(damage * 3.0f);
                    abilityTriggered = true;

                    if (attacker.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, target.getX(), target.getY() + 1, target.getZ(), 1, 0, 0, 0, 0);
                        serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0f, 1.5f);
                    }
                }
            }

            // --- 3. VOID TETHER ---
            if (RANDOM.nextFloat() < 0.30f) {
                Vec3 pullDirection = attacker.position().subtract(target.position()).normalize().scale(0.6);
                target.setDeltaMovement(target.getDeltaMovement().add(pullDirection.x, 0.2, pullDirection.z));
                target.hurtMarked = true;
                abilityTriggered = true;
            }

            // --- 4. SENSORY DEPRIVATION ---
            if (RANDOM.nextFloat() < 0.05f) {
                List<MobEffectInstance> beneficialEffects = target.getActiveEffects().stream()
                        .filter(instance -> instance.getEffect().getCategory() == MobEffectCategory.BENEFICIAL)
                        .toList();

                if (!beneficialEffects.isEmpty()) {
                    target.removeEffect(beneficialEffects.get(0).getEffect());
                    abilityTriggered = true;
                    if (attacker.level() instanceof ServerLevel serverLevel) {
                        serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 0.5f, 2.0f);
                    }
                }
            }

            // --- 5. ABYSSAL CORRUPTION ---
            if (RANDOM.nextFloat() < 0.25f) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, false));
                target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
                abilityTriggered = true;
            }

            // --- 6. VOID RESONANCE (Visuals) ---
            if (abilityTriggered && attacker.level() instanceof ServerLevel serverLevel) {
                spawnVoidParticles(serverLevel, target, damage);
            }
        }
    }

    // ============================================================================================
    // TICK: VOID STEALTH COUNTDOWN
    // ============================================================================================

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        int stealthTicks = entity.getPersistentData().getInt("gw_void_stealth");

        if (stealthTicks > 0) {
            entity.getPersistentData().putInt("gw_void_stealth", stealthTicks - 1);

            // Optional: Leave a faint trail of void smoke while moving invisibly
            if (stealthTicks % 5 == 0 && entity.level().isClientSide() && entity.getDeltaMovement().length() > 0.05) {
                entity.level().addParticle(ParticleTypes.SMOKE,
                        entity.getX(), entity.getY() + 0.1, entity.getZ(),
                        0, 0.05, 0);
            }
        }
    }

    private static void spawnVoidParticles(ServerLevel level, LivingEntity entity, float damage) {
        int particleCount = Math.min(5 + (int)(damage / 3), 15);
        for (int i = 0; i < particleCount; i++) {
            double x = entity.getX() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth() * 1.5;
            double y = entity.getY() + RANDOM.nextDouble() * entity.getBbHeight();
            double z = entity.getZ() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth() * 1.5;
            level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0, 0.1, 0, 0.05);
        }
        for (int i = 0; i < 3; i++) {
            double x = entity.getX() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth() * 2;
            double y = entity.getY() + entity.getBbHeight() * 0.5 + RANDOM.nextDouble() * 0.5;
            double z = entity.getZ() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth() * 2;
            level.sendParticles(ParticleTypes.WITCH, x, y, z, 1, 0, 0, 0, 0.01);
        }
    }
}